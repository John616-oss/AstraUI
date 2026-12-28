package com.example.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.datastore.IconShapeStyle
import com.example.core.datastore.LauncherGridPreset
import com.example.core.datastore.LockClockStyle
import com.example.core.datastore.LockClockTint
import com.example.core.datastore.LockWidgetSlot
import com.example.core.datastore.NavBarStyle
import com.example.core.datastore.NavTransitionStyle
import com.example.core.datastore.ThemeMode
import com.example.core.datastore.WallpaperPreset
import com.example.core.platform.LockScreenSecurityInfo
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraLightPrimary
import com.example.ui.theme.AstraLightTertiary
import com.example.ui.theme.AstraSuccess
import com.example.ui.theme.AstraViolet
import com.example.ui.theme.AstraWarning

enum class SettingsGroup(val title: String) {
    APPEARANCE("Appearance & Experience"),
    SYSTEM_EXPERIENCE("Controls & Alerts"),
    DEVICE("Device & Apps"),
    PROTECTION("Privacy & System Info"),
}

enum class SettingsCategory(
    val title: String,
    val subtitle: String,
    val group: SettingsGroup,
    val icon: ImageVector,
    val accent: Color,
    val searchKeywords: String,
) {
    DISPLAY_BRIGHTNESS(
        title = "Display & Brightness",
        subtitle = "Theme, glass opacity, motion & navigation",
        group = SettingsGroup.APPEARANCE,
        icon = Icons.Rounded.Brightness6,
        accent = AstraLightPrimary,
        searchKeywords = "display brightness theme dark light dynamic color opacity blur motion status bar navigation gesture transition",
    ),
    WALLPAPER(
        title = "Wallpaper",
        subtitle = "Home and lock screen backdrop presets",
        group = SettingsGroup.APPEARANCE,
        icon = Icons.Rounded.Wallpaper,
        accent = AstraViolet,
        searchKeywords = "wallpaper backdrop pearl obsidian adaptive lock home picker",
    ),
    HOME_SCREEN(
        title = "Home Screen",
        subtitle = "Grid density, icons, dock & default Home",
        group = SettingsGroup.APPEARANCE,
        icon = Icons.Rounded.Home,
        accent = AstraAzure,
        searchKeywords = "home screen launcher grid squircle circle dock labels default role reset layout",
    ),
    LOCK_SCREEN(
        title = "Lock Screen",
        subtitle = "Clock styles, tints, widgets & date",
        group = SettingsGroup.APPEARANCE,
        icon = Icons.Rounded.Lock,
        accent = AstraWarning,
        searchKeywords = "lock screen clock bold airy stacked wide tint widget alarm battery 24 hour date",
    ),
    CONTROL_CENTER(
        title = "Control Center",
        subtitle = "Modules, quick tiles & connectivity",
        group = SettingsGroup.SYSTEM_EXPERIENCE,
        icon = Icons.Rounded.ToggleOn,
        accent = AstraLightTertiary,
        searchKeywords = "control center quick toggles media module sliders connectivity wifi bluetooth flashlight",
    ),
    NOTIFICATIONS(
        title = "Notifications",
        subtitle = "Access, grouping, previews & history",
        group = SettingsGroup.SYSTEM_EXPERIENCE,
        icon = Icons.Rounded.NotificationsActive,
        accent = AstraCoral,
        searchKeywords = "notifications alerts listener access grouping previews history clear room",
    ),
    SOUNDS_HAPTICS(
        title = "Sounds & Haptics",
        subtitle = "Media volume, vibration & Do Not Disturb",
        group = SettingsGroup.SYSTEM_EXPERIENCE,
        icon = Icons.Rounded.VolumeUp,
        accent = AstraCoral,
        searchKeywords = "sounds audio volume haptics vibration ringer silent dnd do not disturb",
    ),
    BATTERY(
        title = "Battery",
        subtitle = "Charge health, temperature & optimization",
        group = SettingsGroup.DEVICE,
        icon = Icons.Rounded.BatteryChargingFull,
        accent = AstraSuccess,
        searchKeywords = "battery charge health voltage temperature power saver optimization",
    ),
    APPS(
        title = "Apps",
        subtitle = "Installed library, pinned & hidden apps",
        group = SettingsGroup.DEVICE,
        icon = Icons.Rounded.Apps,
        accent = AstraAzure,
        searchKeywords = "apps library installed pinned hidden unhide defaults manage info",
    ),
    PRIVACY(
        title = "Privacy",
        subtitle = "Permissions audit & data controls",
        group = SettingsGroup.PROTECTION,
        icon = Icons.Rounded.PrivacyTip,
        accent = AstraLightPrimary,
        searchKeywords = "privacy permissions query all packages previews history clear audit",
    ),
    SECURITY(
        title = "Security",
        subtitle = "Device lock integrity & Android safeguards",
        group = SettingsGroup.PROTECTION,
        icon = Icons.Rounded.Security,
        accent = AstraSuccess,
        searchKeywords = "security keyguard lock screen biometrics pin pattern root safety",
    ),
    ABOUT(
        title = "About AstraUI",
        subtitle = "Version, device specs & preferences reset",
        group = SettingsGroup.PROTECTION,
        icon = Icons.Rounded.Info,
        accent = AstraViolet,
        searchKeywords = "about version build galaxy a15 sm-a156e ram android diagnostics reset defaults",
    ),
}

data class SettingsLiveSummary(
    val installedAppsCount: Int = 0,
    val pinnedAppsCount: Int = 0,
    val hiddenAppsCount: Int = 0,
    val isNotificationAccessGranted: Boolean = false,
    val activeNotificationsCount: Int = 0,
    val notificationHistoryCount: Int = 0,
    val lockSecurityInfo: LockScreenSecurityInfo = LockScreenSecurityInfo(false, null),
    val windowBrightness: Float = 0.72f,
    val mediaVolumeFraction: Float = 0.5f,
    val wifiConnected: Boolean = false,
    val cellularConnected: Boolean = false,
    val airplaneModeOn: Boolean = false,
)

data class SettingsActions(
    // Display & Status/Nav
    val onSelectThemeMode: (ThemeMode) -> Unit,
    val onToggleDynamicColor: (Boolean) -> Unit,
    val onGlassOpacityChange: (Float) -> Unit,
    val onApplyWindowBrightness: (Float) -> Unit,
    val onToggleReduceMotion: (Boolean) -> Unit,
    val onSelectNavBarStyle: (NavBarStyle) -> Unit,
    val onSelectNavTransitionStyle: (NavTransitionStyle) -> Unit,
    val onToggleInAppStatusBar: (Boolean) -> Unit,
    val onToggleGestureIndicator: (Boolean) -> Unit,
    // Wallpaper
    val onSelectHomeWallpaper: (WallpaperPreset) -> Unit,
    val onSelectLockWallpaper: (WallpaperPreset) -> Unit,
    val onOpenWallpaperChooser: () -> Unit,
    // Home Screen
    val onSelectIconShape: (IconShapeStyle) -> Unit,
    val onSelectLauncherGrid: (LauncherGridPreset) -> Unit,
    val onToggleHomeLabels: (Boolean) -> Unit,
    val onToggleDockLabels: (Boolean) -> Unit,
    val onOpenDefaultHomeSettings: () -> Unit,
    val onResetLauncherLayout: () -> Unit,
    // Lock Screen
    val onSelectLockClockStyle: (LockClockStyle) -> Unit,
    val onSelectLockClockTint: (LockClockTint) -> Unit,
    val onSelectLockWidgetSlot: (LockWidgetSlot) -> Unit,
    val onToggleLockShowDate: (Boolean) -> Unit,
    val onToggleLock24Hour: (Boolean) -> Unit,
    val onToggleLockNotifSlot: (Boolean) -> Unit,
    // Control Center
    val onToggleCcMediaModule: (Boolean) -> Unit,
    val onToggleCcQuickActions: (Boolean) -> Unit,
    val onToggleCcSystemRow: (Boolean) -> Unit,
    val onOpenControlCenter: () -> Unit,
    // Notifications
    val onToggleNotifSaveHistory: (Boolean) -> Unit,
    val onToggleNotifHidePreviews: (Boolean) -> Unit,
    val onToggleNotifGroupByApp: (Boolean) -> Unit,
    val onOpenNotifications: () -> Unit,
    val onOpenNotificationAccessSettings: () -> Unit,
    val onOpenAppNotificationSettings: () -> Unit,
    val onClearNotificationHistory: () -> Unit,
    // Sounds & Haptics
    val onToggleHaptics: (Boolean) -> Unit,
    val onMusicVolumeChange: (Float) -> Unit,
    val onOpenSoundSettings: () -> Unit,
    val onOpenDndSettings: () -> Unit,
    // Battery & System
    val onOpenDisplaySettings: () -> Unit,
    val onOpenBatterySettings: () -> Unit,
    val onOpenBatteryOptimizationSettings: () -> Unit,
    // Apps
    val onUnhideAllApps: () -> Unit,
    val onOpenManageAppsSettings: () -> Unit,
    val onOpenDefaultAppsSettings: () -> Unit,
    val onOpenOwnAppDetailsSettings: () -> Unit,
    // Privacy & Security
    val onOpenPrivacySettings: () -> Unit,
    val onOpenSecuritySettings: () -> Unit,
    val onOpenSystemSettings: () -> Unit,
    val onOpenSystemIntegration: () -> Unit = {},
    val onOpenAospResearch: () -> Unit = {},
    // About
    val onRefreshDiagnostics: () -> Unit,
    val onResetAllDefaults: () -> Unit,
)
