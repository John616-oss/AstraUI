package com.example.core.platform

import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent

data class ControlCenterStatus(
    val wifiConnected: Boolean,
    val cellularConnected: Boolean,
    val airplaneModeOn: Boolean,
    val autoRotateOn: Boolean,
    val dndActive: Boolean,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val musicVolumeFraction: Float,
    val maxMusicVolume: Int,
    val currentMusicVolume: Int,
    val isMusicActive: Boolean,
)

/**
 * Provides real Android system status readouts, direct supported controls (media volume,
 * media key dispatch), and safe system Settings shortcuts where Android restricts direct toggles.
 * Zero dangerous runtime permissions required.
 */
class ControlCenterController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    fun readStatus(): ControlCenterStatus {
        val activeNetwork = connectivityManager?.activeNetwork
        val caps = activeNetwork?.let { connectivityManager?.getNetworkCapabilities(it) }
        val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val cellularConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val airplaneOn = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
        } catch (_: Exception) {
            false
        }

        val autoRotate = try {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
        } catch (_: Exception) {
            true
        }

        val dndActive = try {
            val filter = notificationManager?.currentInterruptionFilter
            filter != null &&
                filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
                filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
        } catch (_: Exception) {
            false
        }

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) (level * 100f / scale).toInt() else 100
        val bStatus = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = bStatus == BatteryManager.BATTERY_STATUS_CHARGING ||
            bStatus == BatteryManager.BATTERY_STATUS_FULL

        val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val musicActive = audioManager?.isMusicActive == true

        return ControlCenterStatus(
            wifiConnected = wifiConnected,
            cellularConnected = cellularConnected,
            airplaneModeOn = airplaneOn,
            autoRotateOn = autoRotate,
            dndActive = dndActive,
            batteryPercent = batteryPct.coerceIn(0, 100),
            isCharging = isCharging,
            musicVolumeFraction = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f),
            maxMusicVolume = maxVol,
            currentMusicVolume = curVol,
            isMusicActive = musicActive,
        )
    }

    fun setMusicVolumeFraction(fraction: Float): Result<Int> {
        val manager = audioManager ?: return Result.failure(IllegalStateException("Audio service unavailable"))
        val maxVol = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * maxVol).toInt().coerceIn(0, maxVol)
        return try {
            manager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            Result.success(target)
        } catch (e: SecurityException) {
            Result.failure(e)
        }
    }

    fun dispatchMediaKey(keyCode: Int): Boolean {
        val manager = audioManager ?: return false
        return try {
            val now = SystemClock.uptimeMillis()
            manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openInternetPanel(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            launchSafe(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)) ||
                launchSafe(Intent(Settings.ACTION_WIFI_SETTINGS))
        } else {
            launchSafe(Intent(Settings.ACTION_WIFI_SETTINGS))
        }
    }

    fun openBluetoothSettings(): Boolean = launchSafe(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))

    fun openAirplaneModeSettings(): Boolean = launchSafe(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))

    fun openSoundSettings(): Boolean = launchSafe(Intent(Settings.ACTION_SOUND_SETTINGS))

    fun openDndSettings(): Boolean =
        launchSafe(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) ||
            launchSafe(Intent(Settings.ACTION_SOUND_SETTINGS))

    fun openDisplaySettings(): Boolean = launchSafe(Intent(Settings.ACTION_DISPLAY_SETTINGS))

    fun openBatterySettings(): Boolean = launchSafe(Intent(Intent.ACTION_POWER_USAGE_SUMMARY)) ||
        launchSafe(Intent(Settings.ACTION_SETTINGS))

    fun openCamera(): Boolean = launchSafe(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

    fun openSystemSettings(): Boolean = launchSafe(Intent(Settings.ACTION_SETTINGS))

    private fun launchSafe(intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
