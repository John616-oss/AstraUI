package com.example.feature.integration

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraNavigationRow
import com.example.core.design.AstraPillButton
import com.example.core.design.AstraSectionHeader
import com.example.core.design.AstraStatusBadge
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraSuccess
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemIntegrationSheet(
    state: SystemIntegrationUiState,
    viewModel: SystemIntegrationViewModel,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glass = AstraThemeTokens.glass
    val snap = state.snapshot
    val lifecycle = state.lifecycle

    var pendingWallpaperDark by remember { mutableStateOf<Boolean?>(null) }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refresh()
    }

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = glass.glassSurfaceStrong,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "System Integration",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Least-privilege Android roles, access & lifecycle",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = viewModel::refresh,
                        modifier = Modifier.testTag("sysint_refresh_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh integration status",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("sysint_close_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close System Integration",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Readiness Summary Card
            val readinessFraction = (snap.readinessCount.toFloat() / snap.readinessTotal.toFloat()).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(glass.glassSurface)
                    .border(1.dp, glass.glassBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Integration Readiness",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AstraStatusBadge(
                        label = "${snap.readinessCount}/${snap.readinessTotal} Ready",
                        color = if (snap.readinessCount == snap.readinessTotal) glass.positive else glass.info,
                    )
                }
                LinearProgressIndicator(
                    progress = { readinessFraction },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp)),
                )
                Text(
                    text = "Everything stays user-initiated. Returning from Android Settings refreshes these checks automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Roles & Special Access
            AstraSectionHeader(title = "Roles & Special Access")
            AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                AstraNavigationRow(
                    title = "Default Home Role (ROLE_HOME)",
                    subtitle = if (snap.isHomeRoleHeld) {
                        "AstraUI is your default Home app"
                    } else {
                        "Current: ${snap.currentDefaultLauncher}"
                    },
                    leadingIcon = Icons.Rounded.Home,
                    iconTint = AstraAzure,
                    valueText = if (snap.isHomeRoleHeld) "Active" else "Request",
                    onClick = {
                        val intent = viewModel.createDefaultHomeRoleIntent()
                        if (intent != null) {
                            roleLauncher.launch(intent)
                        } else {
                            viewModel.openDefaultAppsSettings()
                        }
                    },
                    testTag = "sysint_role_home",
                )
                AstraGlassDivider()
                AstraNavigationRow(
                    title = "Notification Listener Access",
                    subtitle = if (snap.isNotificationAccessGranted) {
                        "Enabled for live alerts & local Room history"
                    } else {
                        "Opt-in only — tap to grant in Android Settings"
                    },
                    leadingIcon = Icons.Rounded.NotificationsActive,
                    iconTint = AstraCoral,
                    valueText = if (snap.isNotificationAccessGranted) "Granted" else "Off",
                    onClick = viewModel::openNotificationAccessSettings,
                    testTag = "sysint_notif_access",
                )
                AstraGlassDivider()
                AstraNavigationRow(
                    title = "Accessibility & TalkBack",
                    subtitle = "Services: ${if (snap.isAccessibilityEnabled) "On" else "Off"} • TalkBack: ${if (snap.isTalkBackActive) "On" else "Off"} • Font ${(snap.fontScale * 100).toInt()}%",
                    leadingIcon = Icons.Rounded.AccessibilityNew,
                    iconTint = AstraViolet,
                    onClick = viewModel::openAccessibilitySettings,
                    testTag = "sysint_accessibility",
                )
            }

            // Wallpaper Management
            AstraSectionHeader(
                title = "Wallpaper Management",
                trailing = {
                    AstraStatusBadge(
                        label = if (snap.isWallpaperSupported && snap.isSetWallpaperAllowed) "Allowed" else "Restricted",
                        color = if (snap.isWallpaperSupported && snap.isSetWallpaperAllowed) glass.positive else glass.caution,
                    )
                },
            )
            AstraGlassCard {
                Text(
                    text = "Apply AstraUI's bundled glass backdrops directly to your device Home screen, or open the official system picker.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AstraPillButton(
                        text = if (state.isApplyingWallpaper) "Applying…" else "Apply Pearl",
                        leadingIcon = Icons.Rounded.Wallpaper,
                        isPrimary = false,
                        enabled = snap.isWallpaperSupported && snap.isSetWallpaperAllowed && !state.isApplyingWallpaper,
                        onClick = { pendingWallpaperDark = false },
                        testTag = "sysint_apply_pearl",
                        modifier = Modifier.weight(1f),
                    )
                    AstraPillButton(
                        text = if (state.isApplyingWallpaper) "Applying…" else "Apply Obsidian",
                        leadingIcon = Icons.Rounded.Wallpaper,
                        isPrimary = false,
                        enabled = snap.isWallpaperSupported && snap.isSetWallpaperAllowed && !state.isApplyingWallpaper,
                        onClick = { pendingWallpaperDark = true },
                        testTag = "sysint_apply_obsidian",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                AstraPillButton(
                    text = "Open System Wallpaper Picker",
                    isPrimary = false,
                    onClick = viewModel::openWallpaperChooser,
                    testTag = "sysint_wallpaper_picker",
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Battery & Background Execution
            AstraSectionHeader(title = "Battery & Background Limits")
            AstraGlassCard {
                IntegrationMetricRow("Power Saver Mode", if (snap.isPowerSaveMode) "Active" else "Off")
                IntegrationMetricRow("Background Restricted", if (snap.isBackgroundRestricted) "Yes (Limited)" else "No")
                IntegrationMetricRow("App Standby Bucket", snap.standbyBucketLabel)
                IntegrationMetricRow(
                    "Battery Optimization",
                    if (snap.isIgnoringBatteryOptimizations) "Unrestricted" else "Optimized",
                )
                AstraGlassDivider(modifier = Modifier.padding(vertical = 4.dp))
                AstraNavigationRow(
                    title = "Manage Battery Optimization",
                    subtitle = "No restricted REQUEST_IGNORE_BATTERY_OPTIMIZATIONS declared",
                    leadingIcon = Icons.Rounded.BatterySaver,
                    iconTint = AstraSuccess,
                    onClick = viewModel::openBatteryOptimizationSettings,
                    testTag = "sysint_battery_opt",
                )
            }

            // Declared Permission Audit
            AstraSectionHeader(
                title = "Live Permission Audit",
                trailing = {
                    AstraStatusBadge(
                        label = "${snap.dangerousPermissionCount} Dangerous",
                        color = if (snap.dangerousPermissionCount == 0) glass.positive else glass.caution,
                    )
                },
            )
            AstraGlassCard {
                if (snap.declaredPermissions.isEmpty()) {
                    Text(
                        text = "No manifest permissions detected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    snap.declaredPermissions.forEachIndexed { idx, perm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = perm.shortName,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (perm.isDangerous) "Dangerous runtime permission" else "Normal install-time permission",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            AstraStatusBadge(
                                label = if (perm.isGranted) "Granted" else "Not Granted",
                                color = if (perm.isGranted) glass.positive else glass.caution,
                            )
                        }
                        if (idx < snap.declaredPermissions.lastIndex) {
                            AstraGlassDivider()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                AstraNavigationRow(
                    title = "AstraUI App Info & Permissions",
                    subtitle = "Inspect or revoke permissions in Android Settings",
                    leadingIcon = Icons.Rounded.Security,
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = viewModel::openAppDetailsSettings,
                    testTag = "sysint_app_details",
                )
            }

            // Lifecycle Telemetry
            AstraSectionHeader(title = "Android Lifecycle Monitor")
            AstraGlassCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Memory,
                        contentDescription = null,
                        tint = glass.info,
                    )
                    Text(
                        text = "Active Session Telemetry",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                IntegrationMetricRow("Foreground State", if (lifecycle.isInForeground) "Foreground" else "Background")
                IntegrationMetricRow("Active Activity", lifecycle.activeActivityName)
                IntegrationMetricRow("Resume Count", "${lifecycle.resumeCount}")
                IntegrationMetricRow("Last Resumed", lifecycle.lastResumedLabel)
                IntegrationMetricRow("Memory Health", lifecycle.lastTrimLevelLabel)
            }
        }
    }

    pendingWallpaperDark?.let { useDark ->
        AlertDialog(
            onDismissRequest = { pendingWallpaperDark = null },
            title = { Text("Apply System Wallpaper?") },
            text = {
                Text(
                    if (useDark) {
                        "Set AstraUI's Obsidian glass backdrop as your Android Home screen wallpaper."
                    } else {
                        "Set AstraUI's Pearl glass backdrop as your Android Home screen wallpaper."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingWallpaperDark = null
                        viewModel.applyBundledWallpaper(useDark)
                    },
                    modifier = Modifier.testTag("sysint_confirm_wallpaper"),
                ) {
                    Text("Apply", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingWallpaperDark = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun IntegrationMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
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
