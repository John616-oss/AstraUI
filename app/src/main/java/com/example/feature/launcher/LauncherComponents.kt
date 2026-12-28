package com.example.feature.launcher

import android.graphics.Bitmap
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.datastore.IconShapeStyle
import com.example.core.platform.DeviceDiagnostics
import com.example.core.platform.InstalledApp
import com.example.ui.theme.AstraThemeTokens
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherAppTile(
    item: LauncherDisplayItem,
    shapeStyle: IconShapeStyle,
    showLabel: Boolean,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 56.dp,
    testTag: String? = null,
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = AstraThemeTokens.hapticsEnabled
    val glass = AstraThemeTokens.glass
    var bitmap by remember(item.app.componentKey) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.app.componentKey) {
        bitmap = loadIcon(item.app)
    }

    val tileShape = when (shapeStyle) {
        IconShapeStyle.SQUIRCLE -> RoundedCornerShape(iconSize * 0.28f)
        IconShapeStyle.ROUNDED -> RoundedCornerShape(iconSize * 0.20f)
        IconShapeStyle.CIRCLE -> CircleShape
    }

    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Column(
        modifier = taggedModifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .shadow(
                    elevation = if (glass.isDark) 6.dp else 4.dp,
                    shape = tileShape,
                    ambientColor = Color.Black.copy(alpha = 0.24f),
                    spotColor = Color.Black.copy(alpha = 0.24f),
                )
                .clip(tileShape)
                .background(glass.glassSurfaceStrong)
                .border(0.75.dp, Color.White.copy(alpha = if (glass.isDark) 0.18f else 0.55f), tileShape),
            contentAlignment = Alignment.Center,
        ) {
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded.asImageBitmap(),
                    contentDescription = item.displayLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(iconSize),
                )
            } else {
                Text(
                    text = item.displayLabel.take(1).uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = item.displayLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    shadow = null,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun LauncherWidgetsRow(
    timeText: String,
    dateText: String,
    dayProgress: Float,
    diagnostics: DeviceDiagnostics?,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Clock & Day Progress Glass Widget
        Row(
            modifier = Modifier
                .weight(1.25f)
                .heightIn(min = 96.dp)
                .shadow(
                    elevation = if (glass.isDark) 6.dp else 10.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                )
                .clip(RoundedCornerShape(26.dp))
                .background(glass.glassSurface)
                .border(1.dp, glass.glassBorder, RoundedCornerShape(26.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateText.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
            CircularProgressIndicator(
                progress = { dayProgress },
                modifier = Modifier.size(34.dp),
                strokeWidth = 3.5.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
            )
        }

        // Real Battery & Device RAM Glass Widget
        val batteryPct = diagnostics?.batteryPercent ?: 100
        val isCharging = diagnostics?.isCharging == true
        val ramText = diagnostics?.let { String.format(Locale.US, "%.1f GB", it.totalRamGb) } ?: "--"

        Column(
            modifier = Modifier
                .weight(0.9f)
                .heightIn(min = 96.dp)
                .shadow(
                    elevation = if (glass.isDark) 6.dp else 10.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                )
                .clip(RoundedCornerShape(26.dp))
                .background(glass.glassSurface)
                .border(1.dp, glass.glassBorder, RoundedCornerShape(26.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = if (isCharging) glass.positive else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "$batteryPct%",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Memory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = ramText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun LauncherSearchPill(
    appCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("launcher_search_pill")
            .shadow(4.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f))
            .clip(CircleShape)
            .background(glass.glassSurfaceStrong)
            .border(1.dp, glass.glassBorder, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search apps",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Search $appCount apps",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun LauncherDockBar(
    dockItems: List<LauncherDisplayItem>,
    shapeStyle: IconShapeStyle,
    showLabels: Boolean,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressItem: (LauncherDisplayItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    Row(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .shadow(
                elevation = if (glass.isDark) 10.dp else 14.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = Color.Black.copy(alpha = 0.18f),
            )
            .clip(RoundedCornerShape(30.dp))
            .background(glass.glassSurfaceStrong)
            .border(1.dp, glass.glassBorder, RoundedCornerShape(30.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag("launcher_dock_bar"),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dockItems.isEmpty()) {
            Text(
                text = "Long-press an app to add it to your Dock",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 18.dp),
            )
        } else {
            dockItems.forEach { item ->
                LauncherAppTile(
                    item = item,
                    shapeStyle = shapeStyle,
                    showLabel = showLabels,
                    loadIcon = loadIcon,
                    onClick = { onLaunchApp(item.app) },
                    onLongClick = { onLongPressItem(item) },
                    iconSize = 54.dp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
