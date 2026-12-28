package com.example.feature.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.datastore.ThemeMode
import com.example.core.design.AstraDynamicStatusPill
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraIconBadge
import com.example.core.design.AstraNavigationRow
import com.example.core.design.AstraSectionHeader
import com.example.core.design.AstraSegmentedControl
import com.example.core.design.AstraStatusBadge
import com.example.core.navigation.AstraDestination
import com.example.feature.AstraUiState
import com.example.feature.controlcenter.ControlCenterUiState
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraSpacing
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet
import java.util.Locale

@Composable
fun OverviewScreen(
    state: AstraUiState,
    controlCenterState: ControlCenterUiState,
    notificationCount: Int,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onNavigate: (AstraDestination) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenNotifications: () -> Unit,
    integrationReadinessLabel: String = "Ready",
    onOpenSystemIntegration: () -> Unit = {},
    onOpenAospResearch: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val diag = state.diagnostics
    val iconPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_astra_icon_1798457651107)
    } else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = AstraSpacing.screenHorizontal,
                end = AstraSpacing.screenHorizontal,
                top = AstraSpacing.sm,
                bottom = AstraSpacing.bottomBarClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(AstraSpacing.md),
        ) {
            if (state.preferences.showInAppStatusBar) {
                item(key = "status_preview") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AstraDynamicStatusPill(
                            timeText = state.currentTimeText,
                            batteryPercent = controlCenterState.status.batteryPercent,
                            isCharging = controlCenterState.status.isCharging,
                            wifiConnected = controlCenterState.status.wifiConnected,
                            cellularConnected = controlCenterState.status.cellularConnected,
                            airplaneModeOn = controlCenterState.status.airplaneModeOn,
                            isTorchOn = controlCenterState.isTorchOn,
                            isMusicActive = controlCenterState.status.isMusicActive,
                            notificationCount = notificationCount,
                            onOpenNotifications = onOpenNotifications,
                            onOpenControlCenter = onOpenControlCenter,
                        )
                        Text(
                            text = stringResource(R.string.preview_status_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )
                    }
                }
            }

            item(key = "hero") {
                AstraGlassCard(
                    strongSurface = true,
                    contentPadding = PaddingValues(AstraSpacing.lg),
                    testTag = "hero_card",
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AstraSpacing.md),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_astra_icon_1798457651107,
                            contentDescription = stringResource(R.string.cd_astra_logo),
                            placeholder = iconPreview,
                            error = iconPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, glass.glassBorder, RoundedCornerShape(18.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            AstraStatusBadge(
                                label = stringResource(R.string.phase_ten_badge),
                                color = glass.positive,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(AstraSpacing.lg))

                    AstraSegmentedControl(
                        options = ThemeMode.entries,
                        selectedOption = state.preferences.themeMode,
                        labelProvider = { it.label },
                        onOptionSelected = onSelectThemeMode,
                        testTagPrefix = "overview_theme_seg",
                    )
                }
            }

            item(key = "workspace_shortcuts") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(title = "Active Workspace")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AstraSpacing.sm),
                    ) {
                        QuickModuleCard(
                            title = "Astra Launcher",
                            subtitle = "${state.preferences.launcherGrid.label} • ${state.preferences.iconShapeStyle.label}",
                            icon = Icons.Rounded.GridView,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigate(AstraDestination.LAUNCHER) },
                            testTag = "card_launcher_prep",
                            modifier = Modifier.weight(1f),
                        )
                        QuickModuleCard(
                            title = "Lock Studio",
                            subtitle = "${state.preferences.lockClockStyle.label} • ${state.preferences.lockWidgetSlot.label}",
                            icon = Icons.Rounded.Style,
                            tint = AstraViolet,
                            onClick = { onNavigate(AstraDestination.LOCKSCREEN) },
                            testTag = "card_lock_studio",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    AstraGlassCard(
                        onClick = onOpenControlCenter,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        testTag = "card_open_control_center",
                    ) {
                        AstraNavigationRow(
                            title = "Open Control Center",
                            subtitle = "Brightness, volume, torch, media & system panels",
                            leadingIcon = Icons.Rounded.ToggleOn,
                            iconTint = MaterialTheme.colorScheme.primary,
                            onClick = onOpenControlCenter,
                        )
                        AstraGlassDivider()
                        AstraNavigationRow(
                            title = "Open Notification Center",
                            subtitle = "Opt-in grouped alerts, Room history & privacy",
                            leadingIcon = Icons.Rounded.NotificationsActive,
                            iconTint = AstraViolet,
                            onClick = onOpenNotifications,
                            testTag = "overview_open_notifications",
                        )
                        AstraGlassDivider()
                        AstraNavigationRow(
                            title = "System Integration Hub",
                            subtitle = "Roles, accessibility, wallpaper, battery & audit",
                            leadingIcon = Icons.Rounded.Security,
                            iconTint = glass.positive,
                            valueText = integrationReadinessLabel,
                            onClick = onOpenSystemIntegration,
                            testTag = "overview_open_system_integration",
                        )
                        AstraGlassDivider()
                        AstraNavigationRow(
                            title = "AOSP Research Track (SM-A156E)",
                            subtitle = "Kernel, device tree, Knox & SystemUI study (/aosp/)",
                            leadingIcon = Icons.Rounded.Layers,
                            iconTint = glass.caution,
                            valueText = "Read-only",
                            onClick = onOpenAospResearch,
                            testTag = "overview_open_aosp_research",
                        )
                    }
                }
            }

            item(key = "device_compat") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(
                        title = "Device Verification",
                        trailing = {
                            AstraStatusBadge(
                                label = if (diag.isTargetGalaxyA15) "SM-A156 Matched" else "Host Device",
                                color = if (diag.isTargetGalaxyA15) glass.positive else glass.caution,
                            )
                        },
                    )
                    AstraGlassCard(testTag = "device_diagnostics_card") {
                        DeviceInfoRow(
                            icon = Icons.Rounded.PhoneAndroid,
                            tint = AstraAzure,
                            label = "Detected Model",
                            value = "${diag.manufacturer} ${diag.model}",
                        )
                        AstraGlassDivider(modifier = Modifier.padding(vertical = 8.dp))
                        DeviceInfoRow(
                            icon = Icons.Rounded.Memory,
                            tint = MaterialTheme.colorScheme.secondary,
                            label = "Runtime & Memory",
                            value = "API ${diag.sdkInt} • ${String.format(Locale.US, "%.1f", diag.totalRamGb)} GB RAM",
                        )
                        AstraGlassDivider(modifier = Modifier.padding(vertical = 8.dp))
                        DeviceInfoRow(
                            icon = Icons.Rounded.Layers,
                            tint = MaterialTheme.colorScheme.tertiary,
                            label = "Active Home App",
                            value = diag.currentDefaultLauncher,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.target_device_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "roadmap") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(title = "Architecture & Phase Boundaries")
                    AstraGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                        PhaseRow(
                            title = "Phase 1 — Foundation & Theme",
                            subtitle = "Compose shell, tokens, DataStore & DI",
                            status = "Done",
                            color = glass.positive,
                            icon = Icons.Rounded.CheckCircle,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 2 — Custom Launcher",
                            subtitle = "CATEGORY_HOME, Room layout, app drawer & shortcuts",
                            status = "Active",
                            color = glass.positive,
                            icon = Icons.Rounded.GridView,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 3 — Lock Screen Studio",
                            subtitle = "Clock styles, torch, camera & ambient preview",
                            status = "Active",
                            color = glass.positive,
                            icon = Icons.Rounded.NotificationsActive,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 4 — Control Center",
                            subtitle = "Translucent overlay, sliders, torch & media keys",
                            status = "Active",
                            color = glass.positive,
                            icon = Icons.Rounded.ToggleOn,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 5 — Notification Center",
                            subtitle = "Opt-in NotificationListenerService alerts & history",
                            status = "Active",
                            color = glass.positive,
                            icon = Icons.Rounded.NotificationsActive,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 6 — Status & Navigation",
                            subtitle = "In-app capsule bar, 3 nav styles & transitions",
                            status = "Active",
                            color = glass.positive,
                            icon = Icons.Rounded.Layers,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 7 — Settings Suite",
                            subtitle = "12-section adaptive Settings with live telemetry",
                            status = "Active",
                            color = glass.positive,
                            icon = Icons.Rounded.Settings,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 8 — System Integration",
                            subtitle = "Roles, lifecycle, wallpaper, battery & audit",
                            status = "Active",
                            color = glass.positive,
                            icon = Icons.Rounded.Security,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 9 — AOSP Research Track",
                            subtitle = "SM-A156E kernel, Knox, SELinux & SystemUI docs",
                            status = "Docs",
                            color = glass.positive,
                            icon = Icons.Rounded.Layers,
                        )
                        AstraGlassDivider()
                        PhaseRow(
                            title = "Phase 10 — Testing & Release",
                            subtitle = "Unit/Robolectric tests, CI, signing & rollback docs",
                            status = "Done",
                            color = glass.positive,
                            icon = Icons.Rounded.CheckCircle,
                        )
                        AstraGlassDivider()
                        AstraNavigationRow(
                            title = "Configure AstraUI Preferences",
                            subtitle = "Appearance, glass opacity, motion & haptics",
                            leadingIcon = Icons.Rounded.Settings,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = { onNavigate(AstraDestination.SETTINGS) },
                            testTag = "overview_open_settings",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    AstraGlassCard(
        modifier = modifier,
        onClick = onClick,
        testTag = testTag,
    ) {
        AstraIconBadge(icon = icon, tint = tint, size = 40.dp, iconSize = 21.dp, cornerRadius = 13.dp)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DeviceInfoRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AstraIconBadge(icon = icon, tint = tint, size = 34.dp, iconSize = 18.dp, cornerRadius = 10.dp)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PhaseRow(
    title: String,
    subtitle: String,
    status: String,
    color: Color,
    icon: ImageVector,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AstraStatusBadge(label = status, color = color)
    }
}
