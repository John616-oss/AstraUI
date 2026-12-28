package com.example.feature.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.datastore.IconShapeStyle
import com.example.core.datastore.LauncherGridPreset
import com.example.core.datastore.LockClockStyle
import com.example.core.datastore.LockClockTint
import com.example.core.datastore.LockWidgetSlot
import com.example.core.datastore.NavBarStyle
import com.example.core.datastore.NavTransitionStyle
import com.example.core.datastore.ThemeMode
import com.example.core.datastore.WallpaperPreset
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraNavigationRow
import com.example.core.design.AstraPillButton
import com.example.core.design.AstraSectionHeader
import com.example.core.design.AstraSegmentedControl
import com.example.core.design.AstraStatusBadge
import com.example.core.design.AstraToggleRow
import com.example.feature.AstraUiState
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraSpacing
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet

@Composable
internal fun DisplayBrightnessSettingsPane(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
) {
    val prefs = state.preferences
    val diag = state.diagnostics
    val glass = AstraThemeTokens.glass

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(title = "Appearance")
        AstraGlassCard {
            SettingLabel("Theme Mode")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = ThemeMode.entries,
                selectedOption = prefs.themeMode,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectThemeMode,
                testTagPrefix = "settings_theme_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.md))
            SettingSliderRow(
                label = "Glass Surface Opacity",
                valueText = "${(prefs.glassOpacity * 100).toInt()}%",
                value = prefs.glassOpacity,
                valueRange = 0.52f..0.95f,
                onValueChange = actions.onGlassOpacityChange,
                testTag = "slider_glass_opacity",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.sm))
            SettingSliderRow(
                label = "In-App Window Brightness",
                valueText = "${(summary.windowBrightness * 100).toInt()}%",
                value = summary.windowBrightness,
                valueRange = 0.08f..1f,
                onValueChange = actions.onApplyWindowBrightness,
                testTag = "slider_window_brightness",
            )
            if (diag.supportsDynamicColor) {
                AstraGlassDivider()
                AstraToggleRow(
                    title = "Material You Dynamic Color",
                    subtitle = "Adopt wallpaper accent palette on Android 12+",
                    leadingIcon = Icons.Rounded.Palette,
                    iconTint = AstraViolet,
                    checked = prefs.useDynamicColor,
                    onCheckedChange = actions.onToggleDynamicColor,
                    testTag = "toggle_dynamic_color",
                )
            }
            AstraGlassDivider()
            AstraToggleRow(
                title = "Reduce Motion",
                subtitle = "Switch springs to crisp instant transitions",
                leadingIcon = Icons.Rounded.AccessibilityNew,
                iconTint = MaterialTheme.colorScheme.tertiary,
                checked = prefs.reduceMotion,
                onCheckedChange = actions.onToggleReduceMotion,
                testTag = "toggle_reduce_motion",
            )
        }

        AstraSectionHeader(title = "Status & Navigation (In-App)")
        AstraGlassCard {
            SettingLabel("Navigation Bar Style")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = NavBarStyle.entries,
                selectedOption = prefs.navBarStyle,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectNavBarStyle,
                testTagPrefix = "settings_navbar_style_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.md))
            SettingLabel("Transition Animation")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = NavTransitionStyle.entries,
                selectedOption = prefs.navTransitionStyle,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectNavTransitionStyle,
                testTagPrefix = "settings_nav_trans_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.xs))
            AstraGlassDivider()
            AstraToggleRow(
                title = "Dynamic Status Capsule",
                subtitle = "Show live capsule on Overview (OS bar stays system-managed)",
                checked = prefs.showInAppStatusBar,
                onCheckedChange = actions.onToggleInAppStatusBar,
                testTag = "toggle_in_app_status_bar",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Gesture Home Indicator",
                subtitle = "Show subtle pill cue beneath floating navigation",
                checked = prefs.showGestureIndicator,
                onCheckedChange = actions.onToggleGestureIndicator,
                testTag = "toggle_gesture_indicator",
            )
        }

        AstraSectionHeader(title = "Display Panel")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Android Display & Brightness",
                subtitle = "Screen resolution: ${state.displaySummary}",
                leadingIcon = Icons.Rounded.Brightness6,
                iconTint = glass.caution,
                onClick = actions.onOpenDisplaySettings,
                testTag = "settings_display_system",
            )
        }
    }
}

@Composable
internal fun WallpaperSettingsPane(
    state: AstraUiState,
    actions: SettingsActions,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(title = "Home & Hub Backdrop")
        AstraGlassCard {
            WallpaperThumbnailGrid(
                selected = prefs.wallpaperPreset,
                isDark = glass.isDark,
                onSelect = actions.onSelectHomeWallpaper,
                testTagPrefix = "wp_home",
            )
            Spacer(modifier = Modifier.height(10.dp))
            AstraSegmentedControl(
                options = WallpaperPreset.entries,
                selectedOption = prefs.wallpaperPreset,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectHomeWallpaper,
                testTagPrefix = "settings_wallpaper_seg",
            )
        }

        AstraSectionHeader(title = "Lock Screen Studio Backdrop")
        AstraGlassCard {
            WallpaperThumbnailGrid(
                selected = prefs.lockWallpaperPreset,
                isDark = glass.isDark,
                onSelect = actions.onSelectLockWallpaper,
                testTagPrefix = "wp_lock",
            )
            Spacer(modifier = Modifier.height(10.dp))
            AstraSegmentedControl(
                options = WallpaperPreset.entries,
                selectedOption = prefs.lockWallpaperPreset,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectLockWallpaper,
                testTagPrefix = "settings_lock_wp_seg",
            )
        }

        AstraSectionHeader(title = "System Wallpaper")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Set Android System Wallpaper",
                subtitle = "Opens your device wallpaper picker (no storage permission needed)",
                leadingIcon = Icons.Rounded.Wallpaper,
                iconTint = AstraViolet,
                onClick = actions.onOpenWallpaperChooser,
                testTag = "settings_open_wallpaper_chooser",
            )
        }
    }
}

@Composable
private fun WallpaperThumbnailGrid(
    selected: WallpaperPreset,
    isDark: Boolean,
    onSelect: (WallpaperPreset) -> Unit,
    testTagPrefix: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        WallpaperPreset.entries.forEach { preset ->
            val resId = when (preset) {
                WallpaperPreset.AURORA_LIGHT -> R.drawable.img_wallpaper_light_1798457667704
                WallpaperPreset.OBSIDIAN_DARK -> R.drawable.img_wallpaper_dark_1798457668637
                WallpaperPreset.AUTO -> if (isDark) R.drawable.img_wallpaper_dark_1798457668637 else R.drawable.img_wallpaper_light_1798457667704
            }
            val isSelected = selected == preset
            val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else AstraThemeTokens.glass.glassBorder
            Column(
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_${preset.name.lowercase()}")
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(preset) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(if (isSelected) 2.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp)),
                ) {
                    AsyncImage(
                        model = resId,
                        contentDescription = "${preset.label} wallpaper preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(84.dp),
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .clip(CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
internal fun HomeScreenSettingsPane(
    state: AstraUiState,
    actions: SettingsActions,
    onRequestResetLayout: () -> Unit,
) {
    val prefs = state.preferences
    val diag = state.diagnostics

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(title = "Grid & Icons")
        AstraGlassCard {
            SettingLabel("Icon Geometry")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = IconShapeStyle.entries,
                selectedOption = prefs.iconShapeStyle,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectIconShape,
                testTagPrefix = "settings_icon_shape_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.md))
            SettingLabel("App Grid Density")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = LauncherGridPreset.entries,
                selectedOption = prefs.launcherGrid,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectLauncherGrid,
                testTagPrefix = "settings_grid_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.xs))
            AstraGlassDivider()
            AstraToggleRow(
                title = "Show Home Screen Labels",
                subtitle = "Display app titles beneath pinned icons",
                checked = prefs.showHomeLabels,
                onCheckedChange = actions.onToggleHomeLabels,
                testTag = "toggle_home_labels",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Show Dock Labels",
                subtitle = "Display titles beneath icons in the floating dock",
                checked = prefs.showDockLabels,
                onCheckedChange = actions.onToggleDockLabels,
                testTag = "toggle_dock_labels",
            )
        }

        AstraSectionHeader(title = "Default Home Role")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Default Home App",
                subtitle = if (diag.isAstraDefaultLauncher) "AstraUI is active" else "Current: ${diag.currentDefaultLauncher}",
                leadingIcon = Icons.Rounded.Home,
                iconTint = AstraAzure,
                valueText = if (diag.isAstraDefaultLauncher) "Active" else "Set",
                onClick = actions.onOpenDefaultHomeSettings,
                testTag = "settings_default_home",
            )
        }

        AstraPillButton(
            text = "Reset Home Layout",
            leadingIcon = Icons.Rounded.RestartAlt,
            isPrimary = false,
            onClick = onRequestResetLayout,
            testTag = "btn_reset_home_layout",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun LockScreenSettingsPane(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(title = "Clock Customization")
        AstraGlassCard {
            SettingLabel("Clock Style")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = LockClockStyle.entries,
                selectedOption = prefs.lockClockStyle,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectLockClockStyle,
                testTagPrefix = "settings_lock_style_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.md))
            SettingLabel("Clock Accent Tint")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = LockClockTint.entries,
                selectedOption = prefs.lockClockTint,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectLockClockTint,
                testTagPrefix = "settings_lock_tint_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.md))
            SettingLabel("Inline Widget Slot")
            Spacer(modifier = Modifier.height(8.dp))
            AstraSegmentedControl(
                options = LockWidgetSlot.entries,
                selectedOption = prefs.lockWidgetSlot,
                labelProvider = { it.label },
                onOptionSelected = actions.onSelectLockWidgetSlot,
                testTagPrefix = "settings_lock_widget_seg",
            )
            Spacer(modifier = Modifier.height(AstraSpacing.xs))
            AstraGlassDivider()
            AstraToggleRow(
                title = "Show Date Line",
                checked = prefs.lockShowDate,
                onCheckedChange = actions.onToggleLockShowDate,
                testTag = "toggle_lock_date",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "24-Hour Clock Format",
                checked = prefs.lock24HourFormat,
                onCheckedChange = actions.onToggleLock24Hour,
                testTag = "toggle_lock_24h",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Show Notification Summary Slot",
                checked = prefs.lockShowNotificationSlot,
                onCheckedChange = actions.onToggleLockNotifSlot,
                testTag = "toggle_lock_notif_slot",
            )
        }

        AstraSectionHeader(title = "System Security")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Device Lock Security",
                subtitle = if (summary.lockSecurityInfo.isKeyguardSecure) {
                    "PIN, pattern, password or biometrics active"
                } else {
                    "No secure Android screen lock detected"
                },
                leadingIcon = Icons.Rounded.Security,
                iconTint = if (summary.lockSecurityInfo.isKeyguardSecure) glass.positive else glass.caution,
                onClick = actions.onOpenSecuritySettings,
                testTag = "settings_lock_security",
            )
        }
        Text(
            text = "AstraUI only styles an ambient preview. Android's real secure lock screen and authentication stay completely untouched.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
internal fun ControlCenterSettingsPane(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass
    val netLabel = when {
        summary.airplaneModeOn -> "Airplane"
        summary.wifiConnected -> "Wi-Fi"
        summary.cellularConnected -> "Cellular"
        else -> "Offline"
    }

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(
            title = "Included Modules",
            trailing = { AstraStatusBadge(label = netLabel, color = glass.info) },
        )
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraToggleRow(
                title = "Media Playback Card",
                subtitle = "Show track controls and current media volume readout",
                checked = prefs.ccShowMediaModule,
                onCheckedChange = actions.onToggleCcMediaModule,
                testTag = "toggle_cc_media",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Quick Action Tiles",
                subtitle = "Show Torch, Rotation, DND, Battery, Record & Camera grid",
                checked = prefs.ccShowQuickActions,
                onCheckedChange = actions.onToggleCcQuickActions,
                testTag = "toggle_cc_quick",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "System Settings Footer",
                subtitle = "Show quick jump to Android System Settings inside sheet",
                checked = prefs.ccShowSystemRow,
                onCheckedChange = actions.onToggleCcSystemRow,
                testTag = "toggle_cc_system_row",
            )
        }

        AstraPillButton(
            text = "Open Control Center",
            leadingIcon = Icons.Rounded.ToggleOn,
            onClick = actions.onOpenControlCenter,
            testTag = "settings_btn_open_cc",
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Torch, media volume, media keys, and in-app brightness work directly. Restricted radios open official Android Settings panels.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
internal fun NotificationsSettingsPane(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
    onRequestClearHistory: () -> Unit,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(
            title = "Notification Listener",
            trailing = {
                AstraStatusBadge(
                    label = if (summary.isNotificationAccessGranted) "Granted" else "Not Granted",
                    color = if (summary.isNotificationAccessGranted) glass.positive else glass.caution,
                )
            },
        )
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Open Notification Center",
                subtitle = "${summary.activeNotificationsCount} active • ${summary.notificationHistoryCount} in history",
                leadingIcon = Icons.Rounded.NotificationsActive,
                iconTint = AstraViolet,
                onClick = actions.onOpenNotifications,
                testTag = "settings_open_notifications",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "Android Notification Access",
                subtitle = "Opt-in access for live alerts inside AstraUI",
                leadingIcon = Icons.Rounded.Security,
                iconTint = glass.info,
                onClick = actions.onOpenNotificationAccessSettings,
                testTag = "settings_notif_access",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "AstraUI App Notifications",
                subtitle = "System channels & alert behavior for this app",
                leadingIcon = Icons.Rounded.NotificationsActive,
                iconTint = AstraCoral,
                onClick = actions.onOpenAppNotificationSettings,
                testTag = "settings_app_notif_channels",
            )
        }

        AstraSectionHeader(title = "Display & Storage (DataStore / Room)")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraToggleRow(
                title = "Group by App",
                subtitle = "Collapse multiple notifications per app into stacks",
                checked = prefs.notifGroupByApp,
                onCheckedChange = actions.onToggleNotifGroupByApp,
                testTag = "toggle_notif_group",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Hide Content Previews",
                subtitle = "Show app names only until opened",
                checked = prefs.notifHidePreviews,
                onCheckedChange = actions.onToggleNotifHidePreviews,
                testTag = "toggle_notif_hide_previews",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Save Local History",
                subtitle = "Store up to 120 recent entries on-device in Room",
                checked = prefs.notifSaveHistory,
                onCheckedChange = actions.onToggleNotifSaveHistory,
                testTag = "toggle_notif_save_history",
            )
        }

        AstraPillButton(
            text = "Clear Local History (${summary.notificationHistoryCount})",
            leadingIcon = Icons.Rounded.DeleteSweep,
            isPrimary = false,
            enabled = summary.notificationHistoryCount > 0,
            onClick = onRequestClearHistory,
            testTag = "btn_clear_notif_history",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun SettingLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
internal fun SettingSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
