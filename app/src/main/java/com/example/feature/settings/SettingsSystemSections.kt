package com.example.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraNavigationRow
import com.example.core.design.AstraPillButton
import com.example.core.design.AstraSectionHeader
import com.example.core.design.AstraStatusBadge
import com.example.core.design.AstraToggleRow
import com.example.feature.AstraUiState
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraSpacing
import com.example.ui.theme.AstraSuccess
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet
import java.util.Locale

@Composable
internal fun SoundsHapticsSettingsPane(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
) {
    val prefs = state.preferences
    val audio = state.audioSystemInfo
    val haptics = LocalHapticFeedback.current

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(
            title = "Audio & Tactile",
            trailing = { AstraStatusBadge(label = audio.ringerModeLabel, color = AstraThemeTokens.glass.info) },
        )
        AstraGlassCard {
            SettingSliderRow(
                label = "Media Volume",
                valueText = "${(summary.mediaVolumeFraction * 100).toInt()}%",
                value = summary.mediaVolumeFraction,
                valueRange = 0f..1f,
                onValueChange = actions.onMusicVolumeChange,
                testTag = "slider_media_volume",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Haptic Feedback",
                subtitle = "Subtle tactile confirmation across controls & tabs",
                leadingIcon = Icons.Rounded.Vibration,
                iconTint = MaterialTheme.colorScheme.primary,
                checked = prefs.hapticsEnabled,
                onCheckedChange = actions.onToggleHaptics,
                testTag = "toggle_haptics",
            )
            Spacer(modifier = Modifier.height(8.dp))
            AstraPillButton(
                text = "Test Haptic Pulse",
                leadingIcon = Icons.Rounded.Vibration,
                isPrimary = false,
                enabled = prefs.hapticsEnabled,
                onClick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                testTag = "btn_test_haptics",
                modifier = Modifier.fillMaxWidth(),
            )
        }

        AstraSectionHeader(title = "Android Sound Panels")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Sound & Vibration",
                subtitle = "Ringtone, notification tones & alarm volumes",
                leadingIcon = Icons.Rounded.VolumeUp,
                iconTint = AstraCoral,
                onClick = actions.onOpenSoundSettings,
                testTag = "settings_system_sound",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "Do Not Disturb",
                subtitle = if (audio.isDndActive) "Active right now" else "Inactive",
                leadingIcon = Icons.Rounded.Bedtime,
                iconTint = AstraViolet,
                onClick = actions.onOpenDndSettings,
                testTag = "settings_system_dnd",
            )
        }
    }
}

@Composable
internal fun BatterySettingsPane(
    state: AstraUiState,
    actions: SettingsActions,
) {
    val bat = state.batteryDiagnostics
    val glass = AstraThemeTokens.glass
    val tempLabel = bat.temperatureCelsius?.let { String.format(Locale.US, "%.1f °C", it) } ?: "N/A"
    val voltageLabel = if (bat.voltageMv > 0) "${bat.voltageMv} mV" else "N/A"

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(
            title = "Live Battery Telemetry",
            trailing = {
                AstraStatusBadge(
                    label = if (bat.isCharging) bat.chargeSource else "On Battery",
                    color = if (bat.isCharging) glass.positive else glass.info,
                )
            },
        )
        AstraGlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    imageVector = if (bat.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = if (bat.isCharging) glass.positive else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
                Column {
                    Text(
                        text = "${bat.percent}%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${bat.chargeSource} • Health: ${bat.healthLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(AstraSpacing.sm))
            AstraGlassDivider()
            KeyValueLine("Temperature", tempLabel)
            KeyValueLine("Voltage", voltageLabel)
            KeyValueLine("Power Saver", if (bat.isPowerSaveMode) "Active" else "Off")
            KeyValueLine(
                "Optimization Exemption",
                if (bat.isIgnoringBatteryOptimizations) "Unrestricted" else "Standard (Recommended)",
            )
        }

        AstraSectionHeader(title = "Power Controls")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Android Battery Usage",
                subtitle = "Inspect detailed system battery stats",
                leadingIcon = Icons.Rounded.BatteryChargingFull,
                iconTint = AstraSuccess,
                onClick = actions.onOpenBatterySettings,
                testTag = "settings_system_battery",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "Battery Optimization",
                subtitle = "Manage background limits for AstraUI",
                leadingIcon = Icons.Rounded.BatterySaver,
                iconTint = glass.caution,
                onClick = actions.onOpenBatteryOptimizationSettings,
                testTag = "settings_battery_opt",
            )
        }

        AstraPillButton(
            text = "Refresh Telemetry",
            leadingIcon = Icons.Rounded.Refresh,
            isPrimary = false,
            onClick = actions.onRefreshDiagnostics,
            testTag = "btn_refresh_battery",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun AppsSettingsPane(
    summary: SettingsLiveSummary,
    actions: SettingsActions,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(title = "AstraUI Library Summary")
        AstraGlassCard {
            KeyValueLine("Discovered Launchable Apps", "${summary.installedAppsCount}")
            KeyValueLine("Pinned to Home & Dock", "${summary.pinnedAppsCount}")
            KeyValueLine("Hidden in App Library", "${summary.hiddenAppsCount}")
            if (summary.hiddenAppsCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                AstraPillButton(
                    text = "Unhide All Apps (${summary.hiddenAppsCount})",
                    leadingIcon = Icons.Rounded.Visibility,
                    isPrimary = false,
                    onClick = actions.onUnhideAllApps,
                    testTag = "btn_unhide_all_apps",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        AstraSectionHeader(title = "Android App Management")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "All Installed Apps",
                subtitle = "Open Android Apps settings",
                leadingIcon = Icons.Rounded.Apps,
                iconTint = AstraAzure,
                onClick = actions.onOpenManageAppsSettings,
                testTag = "settings_manage_apps",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "Default Apps",
                subtitle = "Browser, Phone, Messages & Home role",
                leadingIcon = Icons.Rounded.Settings,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = actions.onOpenDefaultAppsSettings,
                testTag = "settings_default_apps",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "AstraUI App Info",
                subtitle = "Storage, permissions & force stop",
                leadingIcon = Icons.Rounded.Info,
                iconTint = AstraViolet,
                onClick = actions.onOpenOwnAppDetailsSettings,
                testTag = "settings_own_app_info",
            )
        }
    }
}

@Composable
internal fun PrivacySettingsPane(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
    onRequestClearHistory: () -> Unit,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(
            title = "Permission Footprint",
            trailing = { AstraStatusBadge(label = "0 Dangerous", color = glass.positive) },
        )
        AstraGlassCard {
            KeyValueLine("Dangerous Runtime Permissions", "None (0)")
            KeyValueLine("QUERY_ALL_PACKAGES", "Not Declared")
            KeyValueLine("Normal Install Permissions", "Network & Wi-Fi State")
            KeyValueLine(
                "Notification Listener (Opt-in)",
                if (summary.isNotificationAccessGranted) "Enabled" else "Off",
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "AstraUI discovers launchable apps via explicit <queries> intents. Notification history never leaves your device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AstraSectionHeader(title = "Local Data Privacy")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraToggleRow(
                title = "Hide Notification Previews",
                subtitle = "Mask titles and bodies in Lock Studio & Center",
                checked = prefs.notifHidePreviews,
                onCheckedChange = actions.onToggleNotifHidePreviews,
                testTag = "privacy_toggle_hide_previews",
            )
            AstraGlassDivider()
            AstraToggleRow(
                title = "Save Local History",
                subtitle = "Toggle Room storage of incoming notifications",
                checked = prefs.notifSaveHistory,
                onCheckedChange = actions.onToggleNotifSaveHistory,
                testTag = "privacy_toggle_save_history",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "Android Privacy Settings",
                subtitle = "System permission manager & privacy dashboard",
                leadingIcon = Icons.Rounded.PrivacyTip,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = actions.onOpenPrivacySettings,
                testTag = "settings_system_privacy",
            )
        }

        AstraPillButton(
            text = "Clear Stored History (${summary.notificationHistoryCount})",
            leadingIcon = Icons.Rounded.DeleteSweep,
            isPrimary = false,
            enabled = summary.notificationHistoryCount > 0,
            onClick = onRequestClearHistory,
            testTag = "privacy_btn_clear_history",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun SecuritySettingsPane(
    summary: SettingsLiveSummary,
    actions: SettingsActions,
) {
    val glass = AstraThemeTokens.glass
    val lockInfo = summary.lockSecurityInfo

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraSectionHeader(
            title = "Android Lock Integrity",
            trailing = {
                AstraStatusBadge(
                    label = if (lockInfo.isKeyguardSecure) "Protected" else "Unsecured",
                    color = if (lockInfo.isKeyguardSecure) glass.positive else glass.caution,
                )
            },
        )
        AstraGlassCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = if (lockInfo.isKeyguardSecure) glass.positive else glass.caution,
                )
                Text(
                    text = if (lockInfo.isKeyguardSecure) {
                        "System Keyguard Active"
                    } else {
                        "No Secure Screen Lock Set"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "AstraUI never replaces Android's lock screen, never captures credentials, and never modifies firmware or SELinux policies.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (lockInfo.nextAlarmLabel != null) {
                Spacer(modifier = Modifier.height(6.dp))
                AstraGlassDivider()
                KeyValueLine("Next Scheduled Alarm", lockInfo.nextAlarmLabel)
            }
        }

        AstraSectionHeader(title = "System Security")
        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "Android Security & Lock",
                subtitle = "Manage PIN, biometrics, Play Protect & updates",
                leadingIcon = Icons.Rounded.Security,
                iconTint = AstraSuccess,
                onClick = actions.onOpenSecuritySettings,
                testTag = "settings_system_security",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "Android System Settings",
                subtitle = "Open full device settings",
                leadingIcon = Icons.Rounded.Settings,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = actions.onOpenSystemSettings,
                testTag = "settings_system_all",
            )
        }
    }
}

@Composable
internal fun AboutAstraSettingsPane(
    state: AstraUiState,
    actions: SettingsActions,
    onRequestResetAll: () -> Unit,
) {
    val diag = state.diagnostics
    val glass = AstraThemeTokens.glass
    val ramText = String.format(Locale.US, "%.1f GB", diag.totalRamGb)

    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.md)) {
        AstraGlassCard(strongSurface = true) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AsyncImage(
                    model = R.drawable.img_astra_icon_1798457651107,
                    contentDescription = "AstraUI emblem",
                    error = painterResource(R.drawable.ic_launcher_foreground),
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
                Column {
                    Text(
                        text = "AstraUI",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) • Phase 10 Release",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            AstraStatusBadge(
                label = if (diag.isTargetGalaxyA15) "SM-A156E Verified" else "Running on ${diag.model}",
                color = if (diag.isTargetGalaxyA15) glass.positive else glass.info,
            )
        }

        AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
            AstraNavigationRow(
                title = "System Integration Hub",
                subtitle = "Default Home role, accessibility, wallpaper, battery & lifecycle",
                leadingIcon = Icons.Rounded.Security,
                iconTint = glass.positive,
                onClick = actions.onOpenSystemIntegration,
                testTag = "settings_about_sysint",
            )
            AstraGlassDivider()
            AstraNavigationRow(
                title = "AOSP Research Track (SM-A156E)",
                subtitle = "Isolated study: kernel, device tree, Knox & SystemUI",
                leadingIcon = Icons.Rounded.Info,
                iconTint = glass.caution,
                onClick = actions.onOpenAospResearch,
                testTag = "settings_about_aosp",
            )
        }

        AstraSectionHeader(title = "Device Diagnostics")
        AstraGlassCard {
            KeyValueLine("Manufacturer", diag.manufacturer)
            KeyValueLine("Model", diag.model)
            KeyValueLine("Device Code", diag.deviceCode)
            KeyValueLine("Android Version", "${diag.androidVersion} (API ${diag.sdkInt})")
            KeyValueLine("Display Bounds", state.displaySummary)
            KeyValueLine("Total RAM", ramText)
            KeyValueLine("Default Home", diag.currentDefaultLauncher)
            KeyValueLine("Package ID", BuildConfig.APPLICATION_ID)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AstraPillButton(
                text = "Refresh Info",
                leadingIcon = Icons.Rounded.Refresh,
                isPrimary = false,
                onClick = actions.onRefreshDiagnostics,
                testTag = "btn_refresh_diagnostics",
                modifier = Modifier.weight(1f),
            )
            AstraPillButton(
                text = "Reset All",
                leadingIcon = Icons.Rounded.RestartAlt,
                isPrimary = false,
                onClick = onRequestResetAll,
                testTag = "btn_reset_defaults",
                modifier = Modifier.weight(1f),
            )
        }

        AstraGlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Smartphone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Target: Samsung Galaxy A15 5G (SM-A156E). Privileged SystemUI/AOSP modifications stay isolated in the Phase 9 research track.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun KeyValueLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
