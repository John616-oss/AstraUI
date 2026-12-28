package com.example.feature.lockscreen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.core.datastore.LockClockStyle
import com.example.core.datastore.LockClockTint
import com.example.core.datastore.LockWidgetSlot
import com.example.core.datastore.WallpaperPreset
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraPillButton
import com.example.core.design.AstraSectionHeader
import com.example.core.design.AstraSegmentedControl
import com.example.core.design.AstraStatusBadge
import com.example.core.design.AstraToggleRow
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraDarkTertiary
import com.example.ui.theme.AstraSpacing
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet
import com.example.ui.theme.PlusJakartaSansFamily

@Composable
fun LockScreenStudioScreen(
    state: LockScreenUiState,
    viewModel: LockScreenViewModel,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass
    var showFullPreview by remember { mutableStateOf(false) }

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
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AstraStatusBadge(
                            label = stringResource(R.string.phase_three_badge),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Lock Screen Studio",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.lock_security_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { showFullPreview = true },
                        modifier = Modifier
                            .testTag("lock_fullscreen_preview_btn")
                            .clip(CircleShape)
                            .background(glass.glassSurfaceStrong)
                            .border(1.dp, glass.glassBorder, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInFull,
                            contentDescription = "Open full-screen ambient preview",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            item(key = "canvas_preview") {
                LockScreenCanvas(
                    state = state,
                    isFullScreen = false,
                    onToggleFlashlight = viewModel::toggleFlashlight,
                    onOpenCamera = viewModel::openCamera,
                    onOpenNotifications = onOpenNotifications,
                    onRequestClose = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(430.dp)
                        .testTag("lock_canvas_card"),
                )
            }

            item(key = "customize_clock") {
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(title = "Clock & Typography")
                    AstraGlassCard {
                        Text(
                            text = "Clock Style",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AstraSegmentedControl(
                            options = LockClockStyle.entries,
                            selectedOption = prefs.lockClockStyle,
                            labelProvider = { it.label },
                            onOptionSelected = viewModel::setClockStyle,
                            testTagPrefix = "lock_style_seg",
                        )

                        Spacer(modifier = Modifier.height(AstraSpacing.md))

                        Text(
                            text = "Clock Tint",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AstraSegmentedControl(
                            options = LockClockTint.entries,
                            selectedOption = prefs.lockClockTint,
                            labelProvider = { it.label },
                            onOptionSelected = viewModel::setClockTint,
                            testTagPrefix = "lock_tint_seg",
                        )

                        Spacer(modifier = Modifier.height(AstraSpacing.md))

                        Text(
                            text = "Inline Widget",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AstraSegmentedControl(
                            options = LockWidgetSlot.entries,
                            selectedOption = prefs.lockWidgetSlot,
                            labelProvider = { it.label },
                            onOptionSelected = viewModel::setWidgetSlot,
                            testTagPrefix = "lock_widget_seg",
                        )

                        Spacer(modifier = Modifier.height(AstraSpacing.md))

                        Text(
                            text = "Lock Backdrop",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AstraSegmentedControl(
                            options = WallpaperPreset.entries,
                            selectedOption = prefs.lockWallpaperPreset,
                            labelProvider = { it.label },
                            onOptionSelected = viewModel::setWallpaperPreset,
                            testTagPrefix = "lock_wallpaper_seg",
                        )

                        Spacer(modifier = Modifier.height(AstraSpacing.sm))
                        AstraGlassDivider()

                        AstraToggleRow(
                            title = "24-Hour Clock Format",
                            checked = prefs.lock24HourFormat,
                            onCheckedChange = viewModel::set24HourFormat,
                            testTag = "lock_toggle_24h",
                        )
                        AstraGlassDivider()
                        AstraToggleRow(
                            title = "Show Date Header",
                            checked = prefs.lockShowDate,
                            onCheckedChange = viewModel::setShowDate,
                            testTag = "lock_toggle_date",
                        )
                        AstraGlassDivider()
                        AstraToggleRow(
                            title = "Show Notification Preview Slot",
                            subtitle = "Displays real alerts once Phase 5 opt-in access is granted",
                            checked = prefs.lockShowNotificationSlot,
                            onCheckedChange = viewModel::setShowNotificationSlot,
                            testTag = "lock_toggle_notif",
                        )
                    }
                }
            }

            item(key = "security_card") {
                val isSecure = state.securityInfo.isKeyguardSecure
                val alarmLabel = state.securityInfo.nextAlarmLabel
                Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                    AstraSectionHeader(
                        title = "Android Lock Security",
                        trailing = {
                            AstraStatusBadge(
                                label = if (isSecure) "Protected" else "Unset",
                                color = if (isSecure) glass.positive else glass.caution,
                            )
                        },
                    )
                    AstraGlassCard(testTag = "lock_security_card") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (isSecure) Icons.Rounded.Security else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = if (isSecure) glass.positive else glass.caution,
                            )
                            Text(
                                text = if (isSecure) {
                                    "Native Android screen lock is active"
                                } else {
                                    "No secure screen lock detected"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (alarmLabel != null) {
                                "Next system alarm: $alarmLabel. AstraUI never creates a fake PIN screen or bypasses authentication."
                            } else {
                                "No upcoming system alarm scheduled. AstraUI never creates a fake PIN screen or bypasses authentication."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(AstraSpacing.md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AstraPillButton(
                                text = "Ambient Preview",
                                leadingIcon = Icons.Rounded.OpenInFull,
                                isPrimary = true,
                                onClick = { showFullPreview = true },
                                testTag = "btn_lock_ambient_preview",
                                modifier = Modifier.weight(1f),
                            )
                            AstraPillButton(
                                text = "Lock Settings",
                                leadingIcon = Icons.Rounded.Lock,
                                isPrimary = false,
                                onClick = viewModel::openSystemSecuritySettings,
                                testTag = "btn_lock_system_settings",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFullPreview) {
        Dialog(
            onDismissRequest = { showFullPreview = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            BackHandler { showFullPreview = false }
            LockScreenCanvas(
                state = state,
                isFullScreen = true,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onOpenCamera = viewModel::openCamera,
                onOpenNotifications = {
                    showFullPreview = false
                    onOpenNotifications()
                },
                onRequestClose = { showFullPreview = false },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun LockScreenCanvas(
    state: LockScreenUiState,
    isFullScreen: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenNotifications: () -> Unit,
    onRequestClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass
    val isDarkBackdrop = when (prefs.lockWallpaperPreset) {
        WallpaperPreset.OBSIDIAN_DARK -> true
        WallpaperPreset.AURORA_LIGHT -> false
        WallpaperPreset.AUTO -> glass.isDark
    }
    val backdropRes = if (isDarkBackdrop) {
        R.drawable.img_wallpaper_dark_1798457668637
    } else {
        R.drawable.img_wallpaper_light_1798457667704
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(backdropRes) else null

    val baseInk = if (isDarkBackdrop) Color.White else Color(0xFF0F172A)
    val subInk = if (isDarkBackdrop) Color.White.copy(alpha = 0.76f) else Color(0xFF334155)
    val pillBg = if (isDarkBackdrop) Color(0x66121A2B) else Color(0xB8FFFFFF)
    val pillBorder = if (isDarkBackdrop) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.85f)

    val clockColor = when (prefs.lockClockTint) {
        LockClockTint.AUTO -> baseInk
        LockClockTint.AZURE -> if (isDarkBackdrop) Color(0xFF7DD3FC) else AstraAzure
        LockClockTint.VIOLET -> if (isDarkBackdrop) Color(0xFFC4B5FD) else AstraViolet
        LockClockTint.EMERALD -> if (isDarkBackdrop) AstraDarkTertiary else Color(0xFF0F766E)
    }

    val shape = if (isFullScreen) RoundedCornerShape(0.dp) else RoundedCornerShape(34.dp)

    Box(
        modifier = modifier
            .then(
                if (!isFullScreen) {
                    Modifier
                        .shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = 0.22f))
                        .clip(shape)
                        .border(1.5.dp, glass.glassBorder, shape)
                } else {
                    Modifier
                }
            )
    ) {
        AsyncImage(
            model = backdropRes,
            contentDescription = stringResource(R.string.cd_wallpaper_preview),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDarkBackdrop) {
                            listOf(Color(0x5505080F), Color(0x8A05080F))
                        } else {
                            listOf(Color(0x40F8FAFC), Color(0x75E2E8F0))
                        }
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isFullScreen) {
                        Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: subtle ambient badge or lock icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBg)
                        .border(1.dp, pillBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = if (state.securityInfo.isKeyguardSecure) {
                            Icons.Rounded.Lock
                        } else {
                            Icons.Rounded.LockOpen
                        },
                        contentDescription = null,
                        tint = baseInk,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (isFullScreen) "Ambient Preview" else "Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = baseInk,
                    )
                }

                if (onRequestClose != null) {
                    IconButton(
                        onClick = onRequestClose,
                        modifier = Modifier
                            .testTag("lock_preview_close_btn")
                            .clip(CircleShape)
                            .background(pillBg)
                            .border(1.dp, pillBorder, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close ambient preview",
                            tint = baseInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    Text(
                        text = "${state.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = baseInk,
                    )
                }
            }

            // Center hero clock + date + inline widget slot
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AnimatedVisibility(
                    visible = prefs.lockShowDate,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Text(
                        text = state.dateText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        color = subInk,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))

                LockClockDisplay(
                    hours = state.timeHours,
                    minutes = state.timeMinutes,
                    amPm = state.amPmLabel,
                    style = prefs.lockClockStyle,
                    color = clockColor,
                )

                if (prefs.lockWidgetSlot != LockWidgetSlot.NONE) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LockInlineWidgetPill(
                        slot = prefs.lockWidgetSlot,
                        batteryPercent = state.batteryPercent,
                        isCharging = state.isCharging,
                        nextAlarmLabel = state.securityInfo.nextAlarmLabel,
                        dayProgress = state.dayProgress,
                        bgColor = pillBg,
                        borderColor = pillBorder,
                        inkColor = baseInk,
                    )
                }
            }

            // Bottom section: optional notification preview slot + quick actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = prefs.lockShowNotificationSlot,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillBg)
                            .border(1.dp, pillBorder, RoundedCornerShape(22.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = onOpenNotifications,
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = subInk,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            val titleText = when {
                                !state.isNotificationAccessGranted -> "Notification Previews"
                                state.activeNotificationCount == 0 -> "No Active Notifications"
                                else -> "${state.activeNotificationCount} Active Notification" +
                                    if (state.activeNotificationCount == 1) "" else "s"
                            }
                            val subtitleText = when {
                                !state.isNotificationAccessGranted -> "Tap to enable opt-in Notification Access."
                                state.latestNotificationTitle != null -> state.latestNotificationTitle
                                else -> "Tap to open Notification Center."
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.labelLarge,
                                color = baseInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = subInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LockQuickActionButton(
                        icon = if (state.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = if (state.isTorchOn) "Turn off flashlight" else "Turn on flashlight",
                        isActive = state.isTorchOn,
                        bgColor = pillBg,
                        borderColor = pillBorder,
                        inkColor = baseInk,
                        onClick = onToggleFlashlight,
                        testTag = "lock_btn_flashlight",
                    )

                    if (isFullScreen && onRequestClose != null) {
                        Text(
                            text = "Ambient preview • System lock untouched",
                            style = MaterialTheme.typography.labelSmall,
                            color = subInk,
                        )
                    }

                    LockQuickActionButton(
                        icon = Icons.Rounded.CameraAlt,
                        contentDescription = "Open Camera",
                        isActive = false,
                        bgColor = pillBg,
                        borderColor = pillBorder,
                        inkColor = baseInk,
                        onClick = onOpenCamera,
                        testTag = "lock_btn_camera",
                    )
                }
            }
        }
    }
}

@Composable
private fun LockClockDisplay(
    hours: String,
    minutes: String,
    amPm: String,
    style: LockClockStyle,
    color: Color,
) {
    when (style) {
        LockClockStyle.STACKED -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = hours,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 68.sp,
                    lineHeight = 64.sp,
                    letterSpacing = (-2).sp,
                    color = color,
                )
                Text(
                    text = minutes,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 68.sp,
                    lineHeight = 64.sp,
                    letterSpacing = (-2).sp,
                    color = color.copy(alpha = 0.88f),
                )
            }
        }
        LockClockStyle.LIGHT -> {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$hours:$minutes",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 72.sp,
                    lineHeight = 76.sp,
                    letterSpacing = (-2).sp,
                    color = color,
                )
                if (amPm.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = amPm,
                        style = MaterialTheme.typography.titleMedium,
                        color = color.copy(alpha = 0.78f),
                        modifier = Modifier.padding(bottom = 14.dp),
                    )
                }
            }
        }
        LockClockStyle.EDITORIAL -> {
            Text(
                text = "$hours : $minutes",
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 56.sp,
                lineHeight = 62.sp,
                letterSpacing = 2.sp,
                color = color,
            )
        }
        LockClockStyle.CLASSIC -> {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$hours:$minutes",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 74.sp,
                    lineHeight = 78.sp,
                    letterSpacing = (-3).sp,
                    color = color,
                )
                if (amPm.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = amPm,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = color.copy(alpha = 0.82f),
                        modifier = Modifier.padding(bottom = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LockInlineWidgetPill(
    slot: LockWidgetSlot,
    batteryPercent: Int,
    isCharging: Boolean,
    nextAlarmLabel: String?,
    dayProgress: Float,
    bgColor: Color,
    borderColor: Color,
    inkColor: Color,
) {
    val (icon, text) = when (slot) {
        LockWidgetSlot.BATTERY -> (
            if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd
            ) to ("$batteryPercent%" + if (isCharging) " • Charging" else " • Battery")
        LockWidgetSlot.ALARM -> Icons.Rounded.Alarm to (nextAlarmLabel?.let { "Alarm $it" } ?: "No alarm set")
        LockWidgetSlot.PROGRESS -> Icons.Rounded.Schedule to "${(dayProgress * 100).toInt()}% of day elapsed"
        LockWidgetSlot.NONE -> return
    }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = inkColor,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = inkColor,
        )
    }
}

@Composable
private fun LockQuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isActive: Boolean,
    bgColor: Color,
    borderColor: Color,
    inkColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = AstraThemeTokens.hapticsEnabled
    val containerColor by animateColorAsState(
        targetValue = if (isActive) Color.White else bgColor,
        label = "lock_quick_bg",
    )
    val tintColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFF0F172A) else inkColor,
        label = "lock_quick_tint",
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier
            .size(54.dp)
            .testTag(testTag)
            .clip(CircleShape)
            .border(1.dp, if (isActive) Color.White else borderColor, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tintColor,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
