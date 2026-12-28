package com.example.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraIconBadge
import com.example.core.design.AstraSectionHeader
import com.example.feature.AstraUiState
import com.example.ui.theme.AstraSpacing
import com.example.ui.theme.AstraThemeTokens

@Composable
fun SettingsScreen(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmResetDefaults by remember { mutableStateOf(false) }
    var confirmResetLayout by remember { mutableStateOf(false) }
    var confirmClearHistory by remember { mutableStateOf(false) }

    val selectedCategory = selectedCategoryName?.let { name ->
        SettingsCategory.entries.firstOrNull { it.name == name }
    }

    val filteredCategories = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            SettingsCategory.entries
        } else {
            SettingsCategory.entries.filter { cat ->
                cat.title.lowercase().contains(q) ||
                    cat.subtitle.lowercase().contains(q) ||
                    cat.searchKeywords.contains(q)
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        if (isExpanded) {
            val activeDetail = selectedCategory ?: SettingsCategory.DISPLAY_BRIGHTNESS
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = AstraSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(AstraSpacing.md),
            ) {
                SettingsIndexList(
                    state = state,
                    summary = summary,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    categories = filteredCategories,
                    highlightedCategory = activeDetail,
                    onSelectCategory = { selectedCategoryName = it.name },
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                )
                SettingsDetailScaffold(
                    category = activeDetail,
                    state = state,
                    summary = summary,
                    actions = actions,
                    showBackButton = false,
                    onBack = {},
                    onRequestResetAll = { confirmResetDefaults = true },
                    onRequestResetLayout = { confirmResetLayout = true },
                    onRequestClearHistory = { confirmClearHistory = true },
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                )
            }
        } else {
            BackHandler(enabled = selectedCategory != null) {
                selectedCategoryName = null
            }

            AnimatedContent(
                targetState = selectedCategory,
                transitionSpec = {
                    if (state.preferences.reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else if (targetState != null) {
                        (slideInHorizontally(tween(220)) { it / 4 } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(tween(180)) { -it / 6 } + fadeOut(tween(120)))
                    } else {
                        (slideInHorizontally(tween(220)) { -it / 6 } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(tween(180)) { it / 4 } + fadeOut(tween(120)))
                    }
                },
                label = "settings_detail_transition",
            ) { category ->
                if (category == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        SettingsIndexList(
                            state = state,
                            summary = summary,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            categories = filteredCategories,
                            highlightedCategory = null,
                            onSelectCategory = { selectedCategoryName = it.name },
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                                .padding(horizontal = AstraSpacing.screenHorizontal),
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        SettingsDetailScaffold(
                            category = category,
                            state = state,
                            summary = summary,
                            actions = actions,
                            showBackButton = true,
                            onBack = { selectedCategoryName = null },
                            onRequestResetAll = { confirmResetDefaults = true },
                            onRequestResetLayout = { confirmResetLayout = true },
                            onRequestClearHistory = { confirmClearHistory = true },
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                                .padding(horizontal = AstraSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }

    if (confirmResetDefaults) {
        ConfirmActionDialog(
            title = "Reset All Preferences?",
            body = "Restores theme, wallpaper, Home grid, Lock Clock, Control Center, Notification, and Navigation settings back to AstraUI defaults.",
            confirmLabel = "Reset",
            onConfirm = {
                confirmResetDefaults = false
                actions.onResetAllDefaults()
            },
            onDismiss = { confirmResetDefaults = false },
        )
    }

    if (confirmResetLayout) {
        ConfirmActionDialog(
            title = "Reset Home Layout?",
            body = "Clears your pinned Home & Dock order in Room and re-seeds the default layout from installed apps.",
            confirmLabel = "Reset Layout",
            onConfirm = {
                confirmResetLayout = false
                actions.onResetLauncherLayout()
            },
            onDismiss = { confirmResetLayout = false },
        )
    }

    if (confirmClearHistory) {
        ConfirmActionDialog(
            title = "Clear Notification History?",
            body = "Deletes all ${summary.notificationHistoryCount} locally saved notification records from Room storage.",
            confirmLabel = "Clear",
            onConfirm = {
                confirmClearHistory = false
                actions.onClearNotificationHistory()
            },
            onDismiss = { confirmClearHistory = false },
        )
    }
}

@Composable
private fun SettingsIndexList(
    state: AstraUiState,
    summary: SettingsLiveSummary,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    categories: List<SettingsCategory>,
    highlightedCategory: SettingsCategory?,
    onSelectCategory: (SettingsCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val diag = state.diagnostics

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = AstraSpacing.sm, bottom = AstraSpacing.bottomBarClearance),
        verticalArrangement = Arrangement.spacedBy(AstraSpacing.md),
    ) {
        item(key = "settings_header") {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Persisted via DataStore & Room • 12 categories",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "settings_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search settings…") },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("settings_search_clear"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = glass.glassSurfaceStrong,
                    unfocusedContainerColor = glass.glassSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                    unfocusedBorderColor = glass.glassBorder,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_search_input"),
            )
        }

        if (categories.isEmpty()) {
            item(key = "settings_empty") {
                AstraGlassCard {
                    Text(
                        text = "No matching settings",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try searching for theme, dock, clock, battery, or privacy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            val grouped = SettingsGroup.entries.mapNotNull { group ->
                val items = categories.filter { it.group == group }
                if (items.isEmpty()) null else group to items
            }

            grouped.forEach { (group, items) ->
                item(key = "group_${group.name}") {
                    Column(verticalArrangement = Arrangement.spacedBy(AstraSpacing.xs)) {
                        AstraSectionHeader(title = group.title)
                        AstraGlassCard(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                            items.forEachIndexed { index, cat ->
                                val isHighlighted = highlightedCategory == cat
                                SettingsCategoryRow(
                                    category = cat,
                                    valueText = categoryValueText(cat, state, summary),
                                    isSelected = isHighlighted,
                                    onClick = { onSelectCategory(cat) },
                                )
                                if (index < items.lastIndex) {
                                    AstraGlassDivider(modifier = Modifier.padding(start = 52.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "settings_footer") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "AstraUI v${BuildConfig.VERSION_NAME} • Phase 10 Release",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${diag.manufacturer} ${diag.model} (Android ${diag.androidVersion}, API ${diag.sdkInt})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
private fun SettingsCategoryRow(
    category: SettingsCategory,
    valueText: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val bgModifier = if (isSelected) {
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
    } else {
        Modifier.clip(RoundedCornerShape(14.dp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .then(bgModifier)
            .testTag("settings_cat_${category.name.lowercase()}")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AstraIconBadge(icon = category.icon, tint = category.accent)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = category.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SettingsDetailScaffold(
    category: SettingsCategory,
    state: AstraUiState,
    summary: SettingsLiveSummary,
    actions: SettingsActions,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onRequestResetAll: () -> Unit,
    onRequestResetLayout: () -> Unit,
    onRequestClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = AstraSpacing.sm, bottom = AstraSpacing.bottomBarClearance),
        verticalArrangement = Arrangement.spacedBy(AstraSpacing.md),
    ) {
        item(key = "detail_header_${category.name}") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .testTag("settings_detail_back")
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, AstraThemeTokens.glass.glassBorder, RoundedCornerShape(14.dp))
                            .background(AstraThemeTokens.glass.glassSurface),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                AstraIconBadge(icon = category.icon, tint = category.accent, size = 38.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = category.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item(key = "detail_body_${category.name}") {
            when (category) {
                SettingsCategory.DISPLAY_BRIGHTNESS -> DisplayBrightnessSettingsPane(state, summary, actions)
                SettingsCategory.WALLPAPER -> WallpaperSettingsPane(state, actions)
                SettingsCategory.HOME_SCREEN -> HomeScreenSettingsPane(state, actions, onRequestResetLayout)
                SettingsCategory.LOCK_SCREEN -> LockScreenSettingsPane(state, summary, actions)
                SettingsCategory.CONTROL_CENTER -> ControlCenterSettingsPane(state, summary, actions)
                SettingsCategory.NOTIFICATIONS -> NotificationsSettingsPane(state, summary, actions, onRequestClearHistory)
                SettingsCategory.SOUNDS_HAPTICS -> SoundsHapticsSettingsPane(state, summary, actions)
                SettingsCategory.BATTERY -> BatterySettingsPane(state, actions)
                SettingsCategory.APPS -> AppsSettingsPane(summary, actions)
                SettingsCategory.PRIVACY -> PrivacySettingsPane(state, summary, actions, onRequestClearHistory)
                SettingsCategory.SECURITY -> SecuritySettingsPane(summary, actions)
                SettingsCategory.ABOUT -> AboutAstraSettingsPane(state, actions, onRequestResetAll)
            }
        }
    }
}

private fun categoryValueText(
    cat: SettingsCategory,
    state: AstraUiState,
    summary: SettingsLiveSummary,
): String {
    val prefs = state.preferences
    return when (cat) {
        SettingsCategory.DISPLAY_BRIGHTNESS -> prefs.themeMode.label
        SettingsCategory.WALLPAPER -> prefs.wallpaperPreset.label
        SettingsCategory.HOME_SCREEN -> prefs.launcherGrid.label
        SettingsCategory.LOCK_SCREEN -> prefs.lockClockStyle.label
        SettingsCategory.CONTROL_CENTER -> {
            val enabled = listOf(prefs.ccShowMediaModule, prefs.ccShowQuickActions, prefs.ccShowSystemRow).count { it }
            "$enabled/3 on"
        }
        SettingsCategory.NOTIFICATIONS -> if (summary.isNotificationAccessGranted) "${summary.activeNotificationsCount} live" else "Off"
        SettingsCategory.SOUNDS_HAPTICS -> if (prefs.hapticsEnabled) "Haptics" else "Muted"
        SettingsCategory.BATTERY -> "${state.batteryDiagnostics.percent}%"
        SettingsCategory.APPS -> "${summary.installedAppsCount}"
        SettingsCategory.PRIVACY -> "0 risky"
        SettingsCategory.SECURITY -> if (summary.lockSecurityInfo.isKeyguardSecure) "Locked" else "Open"
        SettingsCategory.ABOUT -> "v${BuildConfig.VERSION_NAME}"
    }
}

@Composable
private fun ConfirmActionDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.testTag("dialog_confirm_btn")) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("dialog_cancel_btn")) {
                Text("Cancel")
            }
        },
    )
}
