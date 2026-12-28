package com.example.core.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AstraThemeTokens

/**
 * Interactive in-app status presentation bar inspired by minimalist capsule UI.
 * Clearly scoped as an in-app component — does NOT replace Android's OS status bar.
 */
@Composable
fun AstraDynamicStatusPill(
    timeText: String,
    batteryPercent: Int,
    isCharging: Boolean,
    wifiConnected: Boolean,
    cellularConnected: Boolean,
    airplaneModeOn: Boolean,
    isTorchOn: Boolean,
    isMusicActive: Boolean,
    notificationCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val reduceMotion = AstraThemeTokens.reduceMotion
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = AstraThemeTokens.hapticsEnabled
    var isExpanded by remember { mutableStateOf(false) }

    val capsuleBg = if (glass.isDark) Color(0xD905080F) else Color(0xE60F172A)
    val networkIcon = when {
        airplaneModeOn -> Icons.Rounded.AirplanemodeActive
        wifiConnected -> Icons.Rounded.Wifi
        cellularConnected -> Icons.Rounded.SignalCellularAlt
        else -> Icons.Rounded.WifiOff
    }
    val networkLabel = when {
        airplaneModeOn -> "Airplane"
        wifiConnected -> "Wi-Fi"
        cellularConnected -> "Mobile"
        else -> "Offline"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = if (reduceMotion) spring(stiffness = Spring.StiffnessHigh) else spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow,
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(glass.glassSurfaceStrong)
                .border(1.dp, glass.glassBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left zone: Time + Notification dot -> opens Notification Center
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenNotifications()
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .semantics { contentDescription = "Open Notification Center" }
                    .testTag("status_pill_left_notifs"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (notificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }

            // Center capsule: tap to expand Astra live activity hub
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(capsuleBg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = Color.White),
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isExpanded = !isExpanded
                        },
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .testTag("status_pill_capsule"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when {
                    isTorchOn -> {
                        Icon(
                            imageVector = Icons.Rounded.FlashlightOn,
                            contentDescription = "Flashlight on",
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Torch",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                    isMusicActive -> {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Audio playing",
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Audio",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isCharging) Color(0xFF4ADE80) else Color(0xFF60A5FA))
                        )
                        Text(
                            text = if (isCharging) "$batteryPercent%" else "Astra",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }

            // Right zone: Network + Battery -> opens Control Center
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenControlCenter()
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .semantics { contentDescription = "Open Control Center" }
                    .testTag("status_pill_right_controls"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = networkIcon,
                    contentDescription = networkLabel,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp),
                )
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery $batteryPercent%",
                    tint = if (isCharging) glass.positive else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "$batteryPercent%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isCharging) glass.positive else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Expandable live capsule sheet
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(capsuleBg)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$networkLabel • $batteryPercent%" + if (isCharging) " charging" else "",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (notificationCount > 0) "$notificationCount active notifications" else "No unread alerts",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                isExpanded = false
                                onOpenNotifications()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Alerts", tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Alerts", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                isExpanded = false
                                onOpenControlCenter()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.ToggleOn, contentDescription = "Controls", tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Controls", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AstraGestureHomePill(
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(116.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(
                    if (glass.isDark) Color.White.copy(alpha = 0.36f)
                    else Color(0xFF0F172A).copy(alpha = 0.24f)
                )
        )
    }
}
