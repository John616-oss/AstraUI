package com.example.core.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.datastore.NavBarStyle
import com.example.core.design.AstraGestureHomePill
import com.example.ui.theme.AstraRadii
import com.example.ui.theme.AstraThemeTokens

enum class AstraDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    OVERVIEW(
        route = "overview",
        labelRes = R.string.nav_overview,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_overview",
    ),
    LAUNCHER(
        route = "launcher_prep",
        labelRes = R.string.nav_launcher,
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_launcher",
    ),
    LOCKSCREEN(
        route = "lock_screen",
        labelRes = R.string.nav_lockscreen,
        selectedIcon = Icons.Rounded.Lock,
        unselectedIcon = Icons.Outlined.Lock,
        testTag = "nav_lockscreen",
    ),
    COMPONENTS(
        route = "components_kit",
        labelRes = R.string.nav_components,
        selectedIcon = Icons.Rounded.Style,
        unselectedIcon = Icons.Outlined.Style,
        testTag = "nav_components",
    ),
    SETTINGS(
        route = "settings",
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
    ),
}

@Composable
fun AstraFloatingNavBar(
    currentDestination: AstraDestination,
    onNavigate: (AstraDestination) -> Unit,
    modifier: Modifier = Modifier,
    style: NavBarStyle = NavBarStyle.FLOATING_GLASS,
    showGestureIndicator: Boolean = true,
) {
    val glass = AstraThemeTokens.glass
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = AstraThemeTokens.hapticsEnabled
    val shadowColor = if (glass.isDark) Color.Black.copy(alpha = 0.45f) else Color(0xFF0F172A).copy(alpha = 0.14f)

    val isCompact = style == NavBarStyle.COMPACT_PILL
    val isEdge = style == NavBarStyle.CLASSIC_BAR
    val barShape = if (isEdge) {
        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    } else {
        RoundedCornerShape(AstraRadii.floatingBar)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isEdge) {
                    Modifier
                        .background(glass.glassSurfaceStrong)
                        .border(1.dp, glass.glassBorder, barShape)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                } else {
                    Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = if (isCompact) 36.dp else 16.dp, vertical = 8.dp)
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .then(
                    if (isEdge) Modifier.fillMaxWidth()
                    else Modifier
                        .widthIn(max = if (isCompact) 340.dp else 480.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 14.dp,
                            shape = barShape,
                            ambientColor = shadowColor,
                            spotColor = shadowColor,
                        )
                        .clip(barShape)
                        .background(glass.glassSurfaceStrong)
                        .border(1.dp, glass.glassBorder, barShape)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AstraDestination.entries.forEach { destination ->
                val isSelected = destination == currentDestination
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.14f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = spring(),
                    label = "nav_pill",
                )
                val tintColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = spring(),
                    label = "nav_tint",
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = if (isCompact) 48.dp else 54.dp)
                        .testTag(destination.testTag)
                        .clip(CircleShape)
                        .background(pillColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = {
                                if (!isSelected) {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onNavigate(destination)
                                }
                            },
                        )
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = stringResource(destination.labelRes),
                        tint = tintColor,
                        modifier = Modifier.size(if (isCompact) 24.dp else 22.dp),
                    )
                    if (!isCompact) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(destination.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tintColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (showGestureIndicator && !isEdge) {
            AstraGestureHomePill()
        }
    }
}

@Composable
fun AstraNavigationRail(
    currentDestination: AstraDestination,
    onNavigate: (AstraDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = AstraThemeTokens.hapticsEnabled

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(92.dp)
            .background(glass.glassSurfaceStrong)
            .border(width = 1.dp, color = glass.glassBorder, shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
            .padding(vertical = 24.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        AstraDestination.entries.forEach { destination ->
            val isSelected = destination == currentDestination
            val pillColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.14f)
                } else {
                    Color.Transparent
                },
                animationSpec = spring(),
                label = "rail_pill",
            )
            val tintColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = spring(),
                label = "rail_tint",
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("${destination.testTag}_rail")
                    .clip(RoundedCornerShape(18.dp))
                    .background(pillColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = {
                            if (!isSelected) {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNavigate(destination)
                            }
                        },
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                    contentDescription = stringResource(destination.labelRes),
                    tint = tintColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(destination.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = tintColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
