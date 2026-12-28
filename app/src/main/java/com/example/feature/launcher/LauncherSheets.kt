package com.example.feature.launcher

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shortcut
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.datastore.IconShapeStyle
import com.example.core.datastore.LauncherGridPreset
import com.example.core.design.AstraGlassDivider
import com.example.core.design.AstraNavigationRow
import com.example.core.design.AstraPillButton
import com.example.core.design.AstraSegmentedControl
import com.example.core.design.AstraStatusBadge
import com.example.core.design.AstraToggleRow
import com.example.core.platform.AppShortcutItem
import com.example.core.platform.InstalledApp
import com.example.ui.theme.AstraAzure
import com.example.ui.theme.AstraCoral
import com.example.ui.theme.AstraThemeTokens
import com.example.ui.theme.AstraViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerSheet(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onSearchChange: (String) -> Unit,
    onFilterChange: (DrawerFilter) -> Unit,
    onRefreshApps: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressItem: (LauncherDisplayItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glass = AstraThemeTokens.glass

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
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_drawer_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${state.installedApps.size} installed • ${state.hiddenCount} hidden",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onRefreshApps,
                    modifier = Modifier.testTag("drawer_refresh_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh apps",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_apps_hint),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    unfocusedBorderColor = glass.glassBorder,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_search_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            AstraSegmentedControl(
                options = DrawerFilter.entries,
                selectedOption = state.drawerFilter,
                labelProvider = { it.label },
                onOptionSelected = onFilterChange,
                testTagPrefix = "drawer_filter_seg",
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (state.drawerItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (state.drawerFilter == DrawerFilter.HIDDEN) {
                                stringResource(R.string.empty_hidden_apps)
                            } else {
                                stringResource(R.string.empty_drawer_search)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(state.preferences.launcherGrid.columns),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("drawer_app_grid"),
                ) {
                    items(
                        items = state.drawerItems,
                        key = { it.app.componentKey },
                    ) { item ->
                        LauncherAppTile(
                            item = item,
                            shapeStyle = state.preferences.iconShapeStyle,
                            showLabel = true,
                            loadIcon = loadIcon,
                            onClick = { onLaunchApp(item.app) },
                            onLongClick = { onLongPressItem(item) },
                            iconSize = 54.dp,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionsSheet(
    item: LauncherDisplayItem,
    shortcuts: List<AppShortcutItem>,
    currentPage: Int,
    totalPages: Int,
    isDefaultHome: Boolean,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onTogglePin: () -> Unit,
    onToggleDock: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onMoveToNextPage: () -> Unit,
    onRename: (String) -> Unit,
    onToggleHide: () -> Unit,
    onOpenShortcut: (String) -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = AstraThemeTokens.glass
    var showRenameDialog by remember(item.app.componentKey) { mutableStateOf(false) }

    if (showRenameDialog) {
        var text by remember { mutableStateOf(item.displayLabel) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Shortcut Label") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Display label") },
                    placeholder = { Text(item.app.label) },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRenameDialog = false
                        onRename(text)
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = glass.glassSurfaceStrong,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                LauncherAppTile(
                    item = item,
                    shapeStyle = com.example.core.datastore.IconShapeStyle.SQUIRCLE,
                    showLabel = false,
                    loadIcon = loadIcon,
                    onClick = {},
                    onLongClick = {},
                    iconSize = 48.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.displayLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (shortcuts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "APP SHORTCUTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                shortcuts.forEach { shortcut ->
                    AstraNavigationRow(
                        title = shortcut.shortLabel,
                        leadingIcon = Icons.Rounded.Shortcut,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenShortcut(shortcut.id) },
                    )
                }
            } else if (!isDefaultHome) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Dynamic app shortcuts unlock automatically when AstraUI is set as your default Home app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            AstraGlassDivider()

            AstraNavigationRow(
                title = if (item.isPinned) "Remove from Home Screen" else "Pin to Home Screen",
                leadingIcon = Icons.Rounded.PushPin,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = onTogglePin,
                testTag = "action_toggle_pin",
            )
            AstraNavigationRow(
                title = if (item.isDock) "Remove from Dock" else "Add to Dock",
                leadingIcon = Icons.Rounded.Dock,
                iconTint = AstraViolet,
                onClick = onToggleDock,
                testTag = "action_toggle_dock",
            )

            if (item.isPinned) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AstraPillButton(
                        text = "Move Left",
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                        isPrimary = false,
                        onClick = onMoveLeft,
                        modifier = Modifier.weight(1f),
                    )
                    AstraPillButton(
                        text = "Move Right",
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        isPrimary = false,
                        onClick = onMoveRight,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (!item.isDock) {
                    val targetPage = if (currentPage + 1 < totalPages) currentPage + 1 else currentPage + 1
                    AstraNavigationRow(
                        title = "Send to Page ${targetPage + 1}",
                        leadingIcon = Icons.AutoMirrored.Rounded.DriveFileMove,
                        iconTint = AstraAzure,
                        onClick = onMoveToNextPage,
                    )
                }
            }

            AstraNavigationRow(
                title = "Rename Label",
                leadingIcon = Icons.Rounded.Edit,
                iconTint = MaterialTheme.colorScheme.tertiary,
                onClick = { showRenameDialog = true },
            )
            AstraNavigationRow(
                title = if (item.isHidden) "Show in App Library" else "Hide from App Library",
                leadingIcon = if (item.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onToggleHide,
            )

            AstraGlassDivider()

            AstraNavigationRow(
                title = "App Info",
                leadingIcon = Icons.Rounded.Info,
                iconTint = AstraAzure,
                onClick = onOpenAppInfo,
            )
            if (!item.app.isSystemApp) {
                AstraNavigationRow(
                    title = "Uninstall App",
                    leadingIcon = Icons.Rounded.DeleteOutline,
                    iconTint = AstraCoral,
                    onClick = onUninstall,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherCustomizeSheet(
    state: LauncherUiState,
    isStandaloneHomeActivity: Boolean,
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSelectGrid: (LauncherGridPreset) -> Unit,
    onToggleHomeLabels: (Boolean) -> Unit,
    onToggleDockLabels: (Boolean) -> Unit,
    onResetLayout: () -> Unit,
    onSetAsDefaultHome: () -> Unit,
    onLaunchFullScreenHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = AstraThemeTokens.glass
    val prefs = state.preferences
    val isDefault = state.diagnostics?.isAstraDefaultLauncher == true

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = glass.glassSurfaceStrong,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Customize Home",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AstraStatusBadge(
                    label = if (isDefault) "Default Home" else "Preview Mode",
                    color = if (isDefault) glass.positive else glass.caution,
                )
            }

            Column {
                Text(
                    text = "Icon Geometry",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                AstraSegmentedControl(
                    options = IconShapeStyle.entries,
                    selectedOption = prefs.iconShapeStyle,
                    labelProvider = { it.label },
                    onOptionSelected = onSelectIconShape,
                    testTagPrefix = "custom_icon_shape",
                )
            }

            Column {
                Text(
                    text = "Grid Density",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                AstraSegmentedControl(
                    options = LauncherGridPreset.entries,
                    selectedOption = prefs.launcherGrid,
                    labelProvider = { it.label },
                    onOptionSelected = onSelectGrid,
                    testTagPrefix = "custom_grid",
                )
            }

            AstraGlassDivider()

            AstraToggleRow(
                title = "Show Home Screen Labels",
                checked = prefs.showHomeLabels,
                onCheckedChange = onToggleHomeLabels,
                testTag = "toggle_home_labels",
            )
            AstraToggleRow(
                title = "Show Dock Labels",
                checked = prefs.showDockLabels,
                onCheckedChange = onToggleDockLabels,
                testTag = "toggle_dock_labels",
            )

            AstraGlassDivider()

            AstraPillButton(
                text = if (isDefault) "Manage Default Home App" else "Set AstraUI as Default Home",
                leadingIcon = Icons.Rounded.Home,
                isPrimary = !isDefault,
                onClick = onSetAsDefaultHome,
                testTag = "btn_set_default_home",
                modifier = Modifier.fillMaxWidth(),
            )

            if (!isStandaloneHomeActivity) {
                AstraPillButton(
                    text = "Open Full-Screen Launcher",
                    leadingIcon = Icons.Rounded.OpenInFull,
                    isPrimary = false,
                    onClick = onLaunchFullScreenHome,
                    testTag = "btn_open_fullscreen_launcher",
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            AstraPillButton(
                text = "Reset Home Layout",
                leadingIcon = Icons.Rounded.RestartAlt,
                isPrimary = false,
                onClick = onResetLayout,
                testTag = "btn_reset_layout",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
