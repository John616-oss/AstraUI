package com.example.feature.notifications

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.database.NotificationHistoryEntity
import com.example.core.design.AstraGlassCard
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraPillButton
import com.example.core.design.AstraSegmentedControl
import com.example.core.design.AstraStatusBadge
import com.example.core.design.AstraToggleRow
import com.example.data.repository.ActiveNotificationItem
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterSheet(
    state: NotificationCenterUiState,
    viewModel: NotificationCenterViewModel,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glass = AstraThemeTokens.glass
    val prefs = state.preferences

    LaunchedEffect(Unit) {
        viewModel.refreshAccess()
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
                .fillMaxHeight(0.88f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Notifications",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        AstraStatusBadge(
                            label = if (state.isAccessGranted) "${state.activeNotifications.size} Live" else "Opt-In",
                            color = if (state.isAccessGranted) glass.positive else glass.caution,
                        )
                    }
                    Text(
                        text = "Grouped alerts, local Room history & privacy controls",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    IconButton(
                        onClick = viewModel::refreshAccess,
                        modifier = Modifier.testTag("notif_refresh_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh notification access",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("notif_close_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Notification Center",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            AstraSegmentedControl(
                options = NotificationTab.entries,
                selectedOption = state.selectedTab,
                labelProvider = { it.label },
                onOptionSelected = viewModel::selectTab,
                testTagPrefix = "notif_tab_seg",
            )

            when (state.selectedTab) {
                NotificationTab.ACTIVE -> ActiveNotificationsTab(
                    state = state,
                    onGrantAccess = viewModel::openAccessSettings,
                    onOpenItem = viewModel::openNotification,
                    onDismissItem = viewModel::dismissNotification,
                    onDismissGroup = viewModel::dismissGroup,
                    onDismissAll = viewModel::dismissAll,
                    modifier = Modifier.weight(1f),
                )

                NotificationTab.HISTORY -> HistoryNotificationsTab(
                    state = state,
                    onSearchChange = viewModel::setHistorySearch,
                    onDeleteItem = viewModel::deleteHistoryItem,
                    onClearAll = viewModel::clearHistory,
                    modifier = Modifier.weight(1f),
                )

                NotificationTab.PRIVACY -> PrivacySettingsTab(
                    state = state,
                    onToggleSaveHistory = viewModel::setSaveHistory,
                    onToggleHidePreviews = viewModel::setHidePreviews,
                    onToggleGroupByApp = viewModel::setGroupByApp,
                    onOpenAccessSettings = viewModel::openAccessSettings,
                    onClearHistory = viewModel::clearHistory,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ActiveNotificationsTab(
    state: NotificationCenterUiState,
    onGrantAccess: () -> Unit,
    onOpenItem: (ActiveNotificationItem) -> Unit,
    onDismissItem: (String) -> Unit,
    onDismissGroup: (String) -> Unit,
    onDismissAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val hidePreviews = state.preferences.notifHidePreviews
    val groupByApp = state.preferences.notifGroupByApp
    val expandedGroups = remember { mutableStateMapOf<String, Boolean>() }
    val expandedItems = remember { mutableStateMapOf<String, Boolean>() }

    if (!state.isAccessGranted) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AstraGlassCard(
                contentPadding = PaddingValues(20.dp),
                testTag = "notif_access_gate_card",
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Enable Opt-In Notification Access",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "AstraUI only reads, groups, or dismisses notifications after you explicitly approve AstraUI in Android Notification Access. All notification history stays strictly local on your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                AstraPillButton(
                    text = "Open Notification Access Settings",
                    leadingIcon = Icons.Rounded.Security,
                    isPrimary = true,
                    onClick = onGrantAccess,
                    testTag = "btn_open_notif_access",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        return
    }

    if (state.activeNotifications.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsNone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(46.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "All caught up",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "No active notifications right now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "clear_all_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${state.activeNotifications.size} active",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AstraPillButton(
                    text = "Clear All",
                    leadingIcon = Icons.Rounded.ClearAll,
                    isPrimary = false,
                    onClick = onDismissAll,
                    testTag = "notif_clear_all_btn",
                )
            }
        }

        if (groupByApp) {
            val grouped = state.activeNotifications.groupBy { it.packageName }
            grouped.forEach { (pkg, items) ->
                val appLabel = items.first().appLabel
                val isExpanded = expandedGroups[pkg] ?: (items.size <= 2)
                item(key = "group_$pkg") {
                    AstraGlassCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = { expandedGroups[pkg] = !isExpanded },
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = appLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                AstraStatusBadge(label = "${items.size}", color = MaterialTheme.colorScheme.primary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onDismissGroup(pkg) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.ClearAll,
                                        contentDescription = "Clear $appLabel notifications",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse group" else "Expand group",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Spacer(modifier = Modifier.height(6.dp))
                                items.forEachIndexed { idx, notif ->
                                    if (idx > 0) AstraGlassDivider()
                                    NotificationCardRow(
                                        item = notif,
                                        hidePreview = hidePreviews,
                                        expanded = expandedItems[notif.key] == true,
                                        onToggleExpand = {
                                            expandedItems[notif.key] = !(expandedItems[notif.key] ?: false)
                                        },
                                        onOpen = { onOpenItem(notif) },
                                        onDismiss = { onDismissItem(notif.key) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            items(state.activeNotifications, key = { it.key }) { notif ->
                AstraGlassCard(contentPadding = PaddingValues(12.dp)) {
                    NotificationCardRow(
                        item = notif,
                        hidePreview = hidePreviews,
                        expanded = expandedItems[notif.key] == true,
                        onToggleExpand = {
                            expandedItems[notif.key] = !(expandedItems[notif.key] ?: false)
                        },
                        onOpen = { onOpenItem(notif) },
                        onDismiss = { onDismissItem(notif.key) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationCardRow(
    item: ActiveNotificationItem,
    hidePreview: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    val timeLabel = remember(item.postedAt) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.postedAt))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onOpen,
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.appLabel} • $timeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.text.isNotEmpty() && !hidePreview) {
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle notification details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (item.isClearable) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss notification",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
        val bodyText = if (hidePreview) {
            "Preview hidden for privacy"
        } else {
            item.text
        }
        if (bodyText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = bodyText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded && !hidePreview) 6 else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HistoryNotificationsTab(
    state: NotificationCenterUiState,
    onSearchChange: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = AstraThemeTokens.glass
    val hidePreviews = state.preferences.notifHidePreviews

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = state.historySearch,
                onValueChange = onSearchChange,
                placeholder = { Text("Search local history…", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    unfocusedBorderColor = glass.glassBorder,
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("notif_history_search"),
            )
            if (state.history.isNotEmpty()) {
                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("notif_clear_history_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear all notification history",
                        tint = AstraCoral,
                    )
                }
            }
        }

        if (state.history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No history stored yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Notifications saved while access is enabled appear here locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.history, key = { it.id }) { entry ->
                    HistoryEntryCard(
                        entry = entry,
                        hidePreview = hidePreviews,
                        onDelete = { onDeleteItem(entry.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(
    entry: NotificationHistoryEntity,
    hidePreview: Boolean,
    onDelete: () -> Unit,
) {
    val stamp = remember(entry.postedAt) {
        SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()).format(Date(entry.postedAt))
    }
    AstraGlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title.ifBlank { entry.appLabel },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.appLabel} • $stamp",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Delete history entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        val body = if (hidePreview) "Preview hidden for privacy" else entry.text
        if (body.isNotEmpty()) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PrivacySettingsTab(
    state: NotificationCenterUiState,
    onToggleSaveHistory: (Boolean) -> Unit,
    onToggleHidePreviews: (Boolean) -> Unit,
    onToggleGroupByApp: (Boolean) -> Unit,
    onOpenAccessSettings: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = state.preferences
    val glass = AstraThemeTokens.glass

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AstraGlassCard {
                AstraToggleRow(
                    title = "Group by App",
                    subtitle = "Stack alerts from the same app into collapsible cards",
                    leadingIcon = Icons.Rounded.Layers,
                    iconTint = MaterialTheme.colorScheme.primary,
                    checked = prefs.notifGroupByApp,
                    onCheckedChange = onToggleGroupByApp,
                    testTag = "notif_toggle_group",
                )
                AstraGlassDivider()
                AstraToggleRow(
                    title = "Hide Sensitive Previews",
                    subtitle = "Mask notification message bodies inside AstraUI",
                    leadingIcon = Icons.Rounded.VisibilityOff,
                    iconTint = AstraViolet,
                    checked = prefs.notifHidePreviews,
                    onCheckedChange = onToggleHidePreviews,
                    testTag = "notif_toggle_hide_previews",
                )
                AstraGlassDivider()
                AstraToggleRow(
                    title = "Save Local History",
                    subtitle = "Keep up to 120 recent alerts in on-device Room database",
                    leadingIcon = Icons.Rounded.History,
                    iconTint = AstraAzure,
                    checked = prefs.notifSaveHistory,
                    onCheckedChange = onToggleSaveHistory,
                    testTag = "notif_toggle_save_history",
                )
            }
        }

        item {
            AstraGlassCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = if (state.isAccessGranted) glass.positive else glass.caution,
                    )
                    Text(
                        text = if (state.isAccessGranted) {
                            "Notification Access is Active"
                        } else {
                            "Notification Access is Off"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "You can grant or revoke Notification Access anytime in Android Settings. History is stored exclusively on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AstraPillButton(
                        text = "System Access",
                        isPrimary = !state.isAccessGranted,
                        onClick = onOpenAccessSettings,
                        testTag = "btn_notif_privacy_access",
                        modifier = Modifier.weight(1f),
                    )
                    AstraPillButton(
                        text = "Clear History",
                        isPrimary = false,
                        onClick = onClearHistory,
                        testTag = "btn_notif_privacy_clear",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
