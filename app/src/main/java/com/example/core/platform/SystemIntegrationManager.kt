package com.example.core.platform

import android.app.ActivityManager
import android.app.WallpaperManager
import android.app.role.RoleManager
import android.app.usage.UsageStatsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.repository.NotificationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DeclaredPermissionAudit(
    val permissionName: String,
    val shortName: String,
    val isDangerous: Boolean,
    val isGranted: Boolean,
)

data class SystemIntegrationSnapshot(
    val isHomeRoleAvailable: Boolean = false,
    val isHomeRoleHeld: Boolean = false,
    val currentDefaultLauncher: String = "System Default",
    val isNotificationAccessGranted: Boolean = false,
    val isAccessibilityEnabled: Boolean = false,
    val isTalkBackActive: Boolean = false,
    val fontScale: Float = 1f,
    val isWallpaperSupported: Boolean = false,
    val isSetWallpaperAllowed: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    val isIgnoringBatteryOptimizations: Boolean = false,
    val isBackgroundRestricted: Boolean = false,
    val standbyBucketLabel: String = "Standard",
    val declaredPermissions: List<DeclaredPermissionAudit> = emptyList(),
    val dangerousPermissionCount: Int = 0,
) {
    val readinessCount: Int
        get() {
            var count = 0
            if (isHomeRoleHeld) count++
            if (isNotificationAccessGranted) count++
            if (isWallpaperSupported && isSetWallpaperAllowed) count++
            if (!isBackgroundRestricted) count++
            if (dangerousPermissionCount == 0) count++
            return count
        }

    val readinessTotal: Int = 5
}

/**
 * Unified Phase 8 manager surfacing real Android role, accessibility, notification access,
 * wallpaper, battery/background restriction, and manifest permission status.
 */
class SystemIntegrationManager(
    private val context: Context,
    private val systemInfoProvider: SystemInfoProvider,
    private val notificationRepository: NotificationRepository,
) {

    fun readSnapshot(): SystemIntegrationSnapshot {
        val diag = systemInfoProvider.readDiagnostics()

        val (homeAvailable, homeHeld) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            val available = roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true
            val held = roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
            available to held
        } else {
            true to diag.isAstraDefaultLauncher
        }

        val notifGranted = notificationRepository.checkListenerEnabled()

        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        val a11yEnabled = am?.isEnabled == true
        val talkBackActive = am?.isTouchExplorationEnabled == true
        val fontScale = context.resources.configuration.fontScale

        val wm = WallpaperManager.getInstance(context)
        val wallpaperSupported = wm.isWallpaperSupported
        val setWallpaperAllowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            wm.isSetWallpaperAllowed
        } else {
            true
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = pm?.isPowerSaveMode == true
        val ignoringOpt = pm?.isIgnoringBatteryOptimizations(context.packageName) == true

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val bgRestricted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            activityManager?.isBackgroundRestricted == true
        } else {
            false
        }

        val standbyBucket = readStandbyBucketLabel()
        val audit = readDeclaredPermissionAudit()
        val dangerousCount = audit.count { it.isDangerous }

        return SystemIntegrationSnapshot(
            isHomeRoleAvailable = homeAvailable,
            isHomeRoleHeld = homeHeld,
            currentDefaultLauncher = diag.currentDefaultLauncher,
            isNotificationAccessGranted = notifGranted,
            isAccessibilityEnabled = a11yEnabled,
            isTalkBackActive = talkBackActive,
            fontScale = fontScale,
            isWallpaperSupported = wallpaperSupported,
            isSetWallpaperAllowed = setWallpaperAllowed,
            isPowerSaveMode = isPowerSave,
            isIgnoringBatteryOptimizations = ignoringOpt,
            isBackgroundRestricted = bgRestricted,
            standbyBucketLabel = standbyBucket,
            declaredPermissions = audit,
            dangerousPermissionCount = dangerousCount,
        )
    }

    private fun readStandbyBucketLabel(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return "Pre-API 28"
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            when (usm?.appStandbyBucket) {
                UsageStatsManager.STANDBY_BUCKET_ACTIVE -> "Active"
                UsageStatsManager.STANDBY_BUCKET_WORKING_SET -> "Working Set"
                UsageStatsManager.STANDBY_BUCKET_FREQUENT -> "Frequent"
                UsageStatsManager.STANDBY_BUCKET_RARE -> "Rare"
                UsageStatsManager.STANDBY_BUCKET_RESTRICTED -> "Restricted"
                else -> "Standard"
            }
        } catch (_: Exception) {
            "Standard"
        }
    }

    private fun readDeclaredPermissionAudit(): List<DeclaredPermissionAudit> {
        return try {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            }
            val requested = pkgInfo.requestedPermissions ?: return emptyList()
            requested.map { perm ->
                val isDangerous = try {
                    val info = context.packageManager.getPermissionInfo(perm, 0)
                    @Suppress("DEPRECATION")
                    val protection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        info.protection
                    } else {
                        info.protectionLevel and PermissionInfo.PROTECTION_MASK_BASE
                    }
                    protection == PermissionInfo.PROTECTION_DANGEROUS
                } catch (_: Exception) {
                    false
                }
                val granted = ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
                DeclaredPermissionAudit(
                    permissionName = perm,
                    shortName = perm.substringAfterLast('.'),
                    isDangerous = isDangerous,
                    isGranted = granted,
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun createDefaultHomeRoleIntent(): Intent? = systemInfoProvider.createDefaultHomeRoleIntent()

    suspend fun applyBundledWallpaper(useDark: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            val wm = WallpaperManager.getInstance(context)
            if (!wm.isWallpaperSupported) {
                return@withContext Result.failure(IllegalStateException("Wallpapers are not supported on this device."))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !wm.isSetWallpaperAllowed) {
                return@withContext Result.failure(IllegalStateException("Setting wallpaper is restricted by device policy."))
            }
            val resId = if (useDark) {
                R.drawable.img_wallpaper_dark_1798457668637
            } else {
                R.drawable.img_wallpaper_light_1798457667704
            }
            wm.setResource(resId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openAccessibilitySettings(): Boolean = launchSafe(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    fun openNotificationAccessSettings(): Boolean = notificationRepository.openNotificationAccessSettings()

    fun openWallpaperChooser(): Boolean = systemInfoProvider.launchWallpaperChooser()

    fun openBatteryOptimizationSettings(): Boolean = systemInfoProvider.launchBatteryOptimizationSettings()

    fun openAppDetailsSettings(): Boolean = systemInfoProvider.launchOwnAppDetailsSettings()

    fun openPrivacySettings(): Boolean = systemInfoProvider.launchPrivacySettings()

    fun openDefaultAppsSettings(): Boolean = systemInfoProvider.launchDefaultAppsSettings()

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
