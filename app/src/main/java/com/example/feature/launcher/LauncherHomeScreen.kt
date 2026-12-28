package com.example.feature.launcher

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.LauncherActivity
import com.example.MainActivity
import com.example.core.design.AstraStatusBadge
import com.example.ui.theme.AstraSpacing
import com.example.ui.theme.AstraThemeTokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    isStandaloneHomeActivity: Boolean,
    onOpenControlCenter: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val glass = AstraThemeTokens.glass
    val pages = state.homePages.ifEmpty { listOf(emptyList()) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })

    var showDrawer by remember { mutableStateOf(false) }
    var showCustomize by remember { mutableStateOf(false) }
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDiagnostics()
    }

    val openDefaultHomePrompt: () -> Unit = {
        val intent = viewModel.createDefaultHomeIntent()
        if (intent != null) {
            try {
                roleLauncher.launch(intent)
            } catch (_: Exception) {
                viewModel.emitMessage("Unable to open Default Home role picker.")
            }
        } else {
            viewModel.emitMessage("Default Home settings are unavailable on this device.")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                        if (dragAccumulated < -120f) {
                            showDrawer = true
                            dragAccumulated = 0f
                        }
                    },
                )
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(
                    start = AstraSpacing.screenHorizontal,
                    end = AstraSpacing.screenHorizontal,
                    top = AstraSpacing.xs,
                    bottom = if (isStandaloneHomeActivity) 16.dp else AstraSpacing.bottomBarClearance,
                ),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: page status + Customize + App Library / Hub button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AstraStatusBadge(
                    label = if (state.diagnostics?.isAstraDefaultLauncher == true) {
                        "AstraUI Home"
                    } else {
                        "Page ${pagerState.currentPage + 1}/${pages.size}"
                    },
                    color = if (state.diagnostics?.isAstraDefaultLauncher == true) {
                        glass.positive
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .testTag("launcher_notifications_btn")
                            .clip(CircleShape)
                            .background(glass.glassSurfaceStrong)
                            .border(1.dp, glass.glassBorder, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Open Notification Center",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onOpenControlCenter,
                        modifier = Modifier
                            .testTag("launcher_control_center_btn")
                            .clip(CircleShape)
                            .background(glass.glassSurfaceStrong)
                            .border(1.dp, glass.glassBorder, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ToggleOn,
                            contentDescription = "Open Control Center",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { showCustomize = true },
                        modifier = Modifier
                            .testTag("launcher_customize_btn")
                            .clip(CircleShape)
                            .background(glass.glassSurfaceStrong)
                            .border(1.dp, glass.glassBorder, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Customize Home",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { showDrawer = true },
                        modifier = Modifier
                            .testTag("launcher_drawer_btn")
                            .clip(CircleShape)
                            .background(glass.glassSurfaceStrong)
                            .border(1.dp, glass.glassBorder, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "Open App Library",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (isStandaloneHomeActivity) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                val hubIntent = Intent(context, MainActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(hubIntent)
                            },
                            modifier = Modifier
                                .testTag("launcher_open_hub_btn")
                                .clip(CircleShape)
                                .background(glass.glassSurfaceStrong)
                                .border(1.dp, glass.glassBorder, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open AstraUI Settings Hub",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real-data top widgets
            LauncherWidgetsRow(
                timeText = state.timeText,
                dateText = state.dateText,
                dayProgress = state.dayProgress,
                diagnostics = state.diagnostics,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Paged home app grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                if (state.isLoadingApps && state.installedApps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Loading installed apps…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("launcher_home_pager"),
                    ) { pageIndex ->
                        val pageItems = pages.getOrElse(pageIndex) { emptyList() }
                        if (pageItems.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Swipe up or tap Search to pin apps here",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(state.preferences.launcherGrid.columns),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(
                                    items = pageItems,
                                    key = { it.app.componentKey },
                                ) { item ->
                                    LauncherAppTile(
                                        item = item,
                                        shapeStyle = state.preferences.iconShapeStyle,
                                        showLabel = state.preferences.showHomeLabels,
                                        loadIcon = viewModel::loadIcon,
                                        onClick = { viewModel.launchApp(item.app) },
                                        onLongClick = { viewModel.openItemActions(item) },
                                        iconSize = if (state.preferences.launcherGrid.columns >= 5) 50.dp else 56.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Page indicator dots + Search pill
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (pages.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(pages.size) { index ->
                            val selected = pagerState.currentPage == index
                            val width by animateDpAsState(
                                targetValue = if (selected) 18.dp else 6.dp,
                                label = "dot_width",
                            )
                            val color by animateColorAsState(
                                targetValue = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                },
                                label = "dot_color",
                            )
                            Box(
                                modifier = Modifier
                                    .width(width)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                    }
                }

                LauncherSearchPill(
                    appCount = state.installedApps.size,
                    onClick = { showDrawer = true },
                )

                LauncherDockBar(
                    dockItems = state.dockItems,
                    shapeStyle = state.preferences.iconShapeStyle,
                    showLabels = state.preferences.showDockLabels,
                    loadIcon = viewModel::loadIcon,
                    onLaunchApp = viewModel::launchApp,
                    onLongPressItem = viewModel::openItemActions,
                )
            }
        }
    }

    if (showDrawer) {
        AppDrawerSheet(
            state = state,
            loadIcon = viewModel::loadIcon,
            onSearchChange = viewModel::setSearchQuery,
            onFilterChange = viewModel::setDrawerFilter,
            onRefreshApps = viewModel::reloadInstalledAppsAndSeed,
            onLaunchApp = { app ->
                showDrawer = false
                viewModel.launchApp(app)
            },
            onLongPressItem = { item -> viewModel.openItemActions(item) },
            onDismiss = { showDrawer = false },
        )
    }

    val selectedItem = state.selectedItem
    if (selectedItem != null) {
        AppActionsSheet(
            item = selectedItem,
            shortcuts = state.selectedItemShortcuts,
            currentPage = pagerState.currentPage,
            totalPages = pages.size,
            isDefaultHome = state.diagnostics?.isAstraDefaultLauncher == true,
            loadIcon = viewModel::loadIcon,
            onTogglePin = { viewModel.togglePin(selectedItem, pagerState.currentPage) },
            onToggleDock = { viewModel.toggleDock(selectedItem, pagerState.currentPage) },
            onMoveLeft = { viewModel.moveItem(selectedItem, -1) },
            onMoveRight = { viewModel.moveItem(selectedItem, 1) },
            onMoveToNextPage = {
                val targetPage = if (pagerState.currentPage + 1 < pages.size) {
                    pagerState.currentPage + 1
                } else {
                    pagerState.currentPage + 1
                }
                viewModel.moveItemToPage(selectedItem, targetPage)
            },
            onRename = { newName -> viewModel.renameItem(selectedItem, newName) },
            onToggleHide = { viewModel.toggleHideApp(selectedItem) },
            onOpenShortcut = { shortcutId ->
                viewModel.launchShortcut(selectedItem.app.packageName, shortcutId)
            },
            onOpenAppInfo = { viewModel.openAppInfo(selectedItem) },
            onUninstall = { viewModel.requestUninstall(selectedItem) },
            onDismiss = viewModel::dismissItemActions,
        )
    }

    if (showCustomize) {
        LauncherCustomizeSheet(
            state = state,
            isStandaloneHomeActivity = isStandaloneHomeActivity,
            onSelectIconShape = viewModel::setIconShapeStyle,
            onSelectGrid = viewModel::setLauncherGrid,
            onToggleHomeLabels = viewModel::setShowHomeLabels,
            onToggleDockLabels = viewModel::setShowDockLabels,
            onResetLayout = {
                showCustomize = false
                viewModel.resetLayout()
            },
            onSetAsDefaultHome = {
                showCustomize = false
                openDefaultHomePrompt()
            },
            onLaunchFullScreenHome = {
                showCustomize = false
                context.startActivity(Intent(context, LauncherActivity::class.java))
            },
            onDismiss = { showCustomize = false },
        )
    }
}
