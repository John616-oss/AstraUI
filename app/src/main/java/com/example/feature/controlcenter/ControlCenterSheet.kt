package com.example.feature.controlcenter

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.AstraStatusBadge
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraSuccess
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet
import com.example.ui.theme.AstraWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlCenterSheet(
    state: ControlCenterUiState,
    viewModel: ControlCenterViewModel,
    onApplyWindowBrightness: (Float) -> Unit,
    onShowInfo: (String) -> Unit,
    onDismiss: () -> Unit,
    showMediaModule: Boolean = true,
    showQuickActions: Boolean = true,
    showSystemRow: Boolean = true,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glass = AstraThemeTokens.glass
    val status = state.status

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
                Column {
                    Text(
                        text = "Control Center",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Direct controls + Android Settings panels",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = viewModel::refresh,
                        modifier = Modifier.testTag("cc_refresh_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh status",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cc_close_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Control Center",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Row 1: Connectivity 2x2 Glass Card + Dual Vertical Sliders
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Connectivity 2x2 module
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .background(glass.glassSurface)
                        .border(1.dp, glass.glassBorder, RoundedCornerShape(26.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ConnectivityCircleTile(
                            icon = if (status.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            label = "Wi-Fi",
                            isActive = status.wifiConnected,
                            activeColor = AstraAzure,
                            onClick = viewModel::openInternetPanel,
                            testTag = "cc_tile_wifi",
                        )
                        ConnectivityCircleTile(
                            icon = Icons.Rounded.SignalCellularAlt,
                            label = "Mobile",
                            isActive = status.cellularConnected,
                            activeColor = AstraSuccess,
                            onClick = viewModel::openInternetPanel,
                            testTag = "cc_tile_cellular",
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ConnectivityCircleTile(
                            icon = Icons.Rounded.Bluetooth,
                            label = "BT",
                            isActive = false,
                            activeColor = AstraAzure,
                            onClick = viewModel::openBluetoothSettings,
                            testTag = "cc_tile_bluetooth",
                        )
                        ConnectivityCircleTile(
                            icon = Icons.Rounded.AirplanemodeActive,
                            label = "Flight",
                            isActive = status.airplaneModeOn,
                            activeColor = AstraWarning,
                            onClick = viewModel::openAirplaneModeSettings,
                            testTag = "cc_tile_airplane",
                        )
                    }
                }

                // Vertical Brightness & Volume Sliders
                Row(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VerticalGlassSlider(
                        value = state.windowBrightness,
                        icon = Icons.Rounded.BrightnessHigh,
                        label = "App",
                        onValueChange = { value ->
                            viewModel.setWindowBrightness(value)
                            onApplyWindowBrightness(value)
                        },
                        testTag = "cc_slider_brightness",
                        modifier = Modifier.weight(1f),
                    )
                    VerticalGlassSlider(
                        value = status.musicVolumeFraction,
                        icon = Icons.Rounded.VolumeUp,
                        label = "Vol",
                        onValueChange = viewModel::setMusicVolume,
                        testTag = "cc_slider_volume",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Row 2: Media Controls Glass Card
            if (showMediaModule) {
                Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(glass.glassSurface)
                    .border(1.dp, glass.glassBorder, RoundedCornerShape(26.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AstraViolet.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = AstraViolet,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = if (status.isMusicActive) "Audio Playing" else "Media Controls",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Vol ${status.currentMusicVolume}/${status.maxMusicVolume}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = viewModel::mediaPrevious,
                        modifier = Modifier.testTag("cc_media_prev"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(
                        onClick = viewModel::mediaPlayPause,
                        modifier = Modifier
                            .testTag("cc_media_play_pause")
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play or pause media",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = viewModel::mediaNext,
                        modifier = Modifier.testTag("cc_media_next"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            }

            // Row 3: Quick Toggle Tiles (2 rows x 3 cols)
            if (showQuickActions) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    icon = if (state.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    title = "Torch",
                    subtitle = if (!state.isTorchAvailable) "No flash" else if (state.isTorchOn) "On" else "Off",
                    isActive = state.isTorchOn,
                    activeColor = Color(0xFFF59E0B),
                    onClick = viewModel::toggleFlashlight,
                    testTag = "cc_tile_torch",
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.ScreenRotation,
                    title = "Rotate",
                    subtitle = if (status.autoRotateOn) "Auto" else "Locked",
                    isActive = status.autoRotateOn,
                    activeColor = AstraAzure,
                    onClick = viewModel::openDisplaySettings,
                    testTag = "cc_tile_rotate",
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.Bedtime,
                    title = "DND",
                    subtitle = if (status.dndActive) "Active" else "Off",
                    isActive = status.dndActive,
                    activeColor = AstraViolet,
                    onClick = viewModel::openDndSettings,
                    testTag = "cc_tile_dnd",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    icon = if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    title = "Battery",
                    subtitle = "${status.batteryPercent}%",
                    isActive = status.isCharging,
                    activeColor = AstraSuccess,
                    onClick = viewModel::openBatterySettings,
                    testTag = "cc_tile_battery",
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.Videocam,
                    title = "Record",
                    subtitle = "System QS",
                    isActive = false,
                    activeColor = MaterialTheme.colorScheme.error,
                    onClick = {
                        onShowInfo("Screen recording is managed by Android Quick Settings (MediaProjection).")
                    },
                    testTag = "cc_tile_record",
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.CameraAlt,
                    title = "Camera",
                    subtitle = "Launch",
                    isActive = false,
                    activeColor = MaterialTheme.colorScheme.primary,
                    onClick = viewModel::openCamera,
                    testTag = "cc_tile_camera",
                    modifier = Modifier.weight(1f),
                )
            }
            }

            // Bottom utility row + transparency note
            if (showSystemRow) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(glass.glassSurface)
                    .border(1.dp, glass.glassBorder, RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = viewModel::openSystemSettings,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Android System Settings",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                AstraStatusBadge(label = "Direct", color = glass.positive)
            }
            }

            Text(
                text = "Torch, Media Volume, Media Keys, and App Brightness work directly. Wi-Fi, Bluetooth, Airplane Mode, DND, and Rotation open official Android Settings panels.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun ConnectivityCircleTile(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = AstraThemeTokens.hapticsEnabled
    val bg by animateColorAsState(
        targetValue = if (isActive) activeColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
        label = "cc_conn_bg",
    )
    val fg = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    icon: ImageVector,
    label: String,
    onValueChange: (Float) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val clamped = value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .testTag(testTag)
            .clip(RoundedCornerShape(26.dp))
            .background(glass.glassSurface)
            .border(1.dp, glass.glassBorder, RoundedCornerShape(26.dp))
            .pointerInput(clamped) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val fraction = 1f - (change.position.y / size.height.toFloat())
                    onValueChange(fraction.coerceIn(0.05f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .background(
                    if (glass.isDark) Color.White.copy(alpha = 0.88f)
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (clamped > 0.25f) {
                    if (glass.isDark) Color(0xFF0F172A) else Color.White
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (clamped > 0.14f) {
                    if (glass.isDark) Color(0xFF0F172A) else Color.White
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = AstraThemeTokens.hapticsEnabled
    val bgColor by animateColorAsState(
        targetValue = if (isActive) activeColor else glass.glassSurface,
        label = "cc_tile_bg",
    )
    val contentColor = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface
    val subColor = if (isActive) Color.White.copy(alpha = 0.84f) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .height(92.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .border(1.dp, if (isActive) activeColor else glass.glassBorder, RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = contentColor,
            modifier = Modifier.size(22.dp),
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
