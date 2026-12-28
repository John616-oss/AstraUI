package com.example.core.platform

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.provider.MediaStore
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.WindowManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DeviceDiagnostics(
    val manufacturer: String,
    val model: String,
    val deviceCode: String,
    val androidVersion: String,
    val sdkInt: Int,
    val totalRamGb: Double,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val currentDefaultLauncher: String,
    val isAstraDefaultLauncher: Boolean,
    val isTargetGalaxyA15: Boolean,
    val supportsDynamicColor: Boolean,
    val supportsWindowBlur: Boolean,
)

data class BatteryDiagnostics(
    val percent: Int = 100,
    val isCharging: Boolean = false,
    val chargeSource: String = "Discharging",
    val healthLabel: String = "Unknown",
    val temperatureCelsius: Float? = null,
    val voltageMv: Int = 0,
    val isPowerSaveMode: Boolean = false,
    val isIgnoringBatteryOptimizations: Boolean = false,
)

data class AudioSystemInfo(
    val ringerModeLabel: String = "Normal",
    val isDndActive: Boolean = false,
    val currentMusicVolume: Int = 0,
    val maxMusicVolume: Int = 15,
)

data class LockScreenSecurityInfo(
    val isKeyguardSecure: Boolean,
    val nextAlarmLabel: String?,
)

class SystemInfoProvider(private val context: Context) {

    fun readDiagnostics(): DeviceDiagnostics {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) (level * 100f / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val memInfo = ActivityManager.MemoryInfo()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        activityManager?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)

        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        val launcherLabel = resolveInfo?.loadLabel(context.packageManager)?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: "System Default"

        val isAstraDefault = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
        } else {
            resolveInfo?.activityInfo?.packageName == context.packageName
        }

        val normalizedModel = Build.MODEL.uppercase(Locale.US)
        val isTargetA15 = normalizedModel.contains("SM-A156")

        return DeviceDiagnostics(
            manufacturer = Build.MANUFACTURER.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
            },
            model = Build.MODEL,
            deviceCode = Build.DEVICE,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            sdkInt = Build.VERSION.SDK_INT,
            totalRamGb = totalRamGb,
            batteryPercent = batteryPct.coerceIn(0, 100),
            isCharging = isCharging,
            currentDefaultLauncher = launcherLabel,
            isAstraDefaultLauncher = isAstraDefault,
            isTargetGalaxyA15 = isTargetA15,
            supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            supportsWindowBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        )
    }

    fun readBatteryDiagnostics(): BatteryDiagnostics {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) (level * 100f / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val chargeSource = when {
            status == BatteryManager.BATTERY_STATUS_FULL -> "Full"
            plugged == BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            plugged == BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            isCharging -> "Charging"
            else -> "Discharging"
        }

        val health = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val healthLabel = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val tempC = if (rawTemp != Int.MIN_VALUE && rawTemp > 0) rawTemp / 10f else null
        val voltageMv = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0).coerceAtLeast(0)

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = powerManager?.isPowerSaveMode == true
        val isIgnoringOpt = powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true

        return BatteryDiagnostics(
            percent = batteryPct.coerceIn(0, 100),
            isCharging = isCharging,
            chargeSource = chargeSource,
            healthLabel = healthLabel,
            temperatureCelsius = tempC,
            voltageMv = voltageMv,
            isPowerSaveMode = isPowerSave,
            isIgnoringBatteryOptimizations = isIgnoringOpt,
        )
    }

    fun readAudioSystemInfo(): AudioSystemInfo {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

        val ringerLabel = when (audioManager?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            else -> "Normal"
        }
        val dndActive = try {
            val filter = notifManager?.currentInterruptionFilter
            filter != null &&
                filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
                filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
        } catch (_: Exception) {
            false
        }
        val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0

        return AudioSystemInfo(
            ringerModeLabel = ringerLabel,
            isDndActive = dndActive,
            currentMusicVolume = curVol,
            maxMusicVolume = maxVol,
        )
    }

    fun readDisplaySummary(): String {
        return try {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wm != null) {
                val bounds = wm.currentWindowMetrics.bounds
                "${bounds.width()} × ${bounds.height()} px"
            } else {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                wm?.defaultDisplay?.getRealMetrics(metrics)
                if (metrics.widthPixels > 0) "${metrics.widthPixels} × ${metrics.heightPixels} px" else "Adaptive"
            }
        } catch (_: Exception) {
            "Adaptive"
        }
    }

    fun createDefaultHomeRoleIntent(): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            } else {
                Intent(Settings.ACTION_HOME_SETTINGS)
            }
        } else {
            Intent(Settings.ACTION_HOME_SETTINGS)
        }
    }

    fun launchDialer(): Boolean = launchSafe(Intent(Intent.ACTION_DIAL))

    fun launchMessages(): Boolean = launchSafe(
        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
    )

    fun launchCamera(): Boolean = launchSafe(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

    fun launchSystemSettings(): Boolean = launchSafe(Intent(Settings.ACTION_SETTINGS))

    fun launchDefaultHomeSettings(): Boolean = launchSafe(Intent(Settings.ACTION_HOME_SETTINGS))

    fun readLockScreenSecurityInfo(): LockScreenSecurityInfo {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isSecure = keyguard?.isKeyguardSecure == true

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val nextAlarmTimeMs = alarmManager?.nextAlarmClock?.triggerTime
        val alarmLabel = nextAlarmTimeMs?.let { triggerMs ->
            val fmt = SimpleDateFormat("EEE HH:mm", Locale.getDefault())
            fmt.format(Date(triggerMs))
        }

        return LockScreenSecurityInfo(
            isKeyguardSecure = isSecure,
            nextAlarmLabel = alarmLabel,
        )
    }

    fun launchSecuritySettings(): Boolean {
        return launchSafe(Intent(Settings.ACTION_SECURITY_SETTINGS)) ||
            launchSafe(Intent(Settings.ACTION_SETTINGS))
    }

    fun launchDisplaySettings(): Boolean = launchSafe(Intent(Settings.ACTION_DISPLAY_SETTINGS))

    fun launchWallpaperChooser(): Boolean {
        val chooser = Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Set System Wallpaper")
        return launchSafe(chooser) || launchSafe(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }

    fun launchAppNotificationSettings(): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
        }
        return launchSafe(intent) || launchSafe(Intent(Settings.ACTION_SETTINGS))
    }

    fun launchSoundSettings(): Boolean = launchSafe(Intent(Settings.ACTION_SOUND_SETTINGS))

    fun launchDndSettings(): Boolean =
        launchSafe(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) ||
            launchSafe(Intent(Settings.ACTION_SOUND_SETTINGS))

    fun launchBatterySettings(): Boolean =
        launchSafe(Intent(Intent.ACTION_POWER_USAGE_SUMMARY)) ||
            launchSafe(Intent(Settings.ACTION_SETTINGS))

    fun launchBatteryOptimizationSettings(): Boolean =
        launchSafe(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) ||
            launchBatterySettings()

    fun launchManageAppsSettings(): Boolean =
        launchSafe(Intent(Settings.ACTION_APPLICATION_SETTINGS))

    fun launchDefaultAppsSettings(): Boolean =
        launchSafe(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) ||
            launchSafe(Intent(Settings.ACTION_APPLICATION_SETTINGS))

    fun launchOwnAppDetailsSettings(): Boolean = launchSafe(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
    )

    fun launchPrivacySettings(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            launchSafe(Intent(Settings.ACTION_PRIVACY_SETTINGS)) || launchSafe(Intent(Settings.ACTION_SETTINGS))
        } else {
            launchSafe(Intent(Settings.ACTION_SECURITY_SETTINGS)) || launchSafe(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun launchSafe(intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
