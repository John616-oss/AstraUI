package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.datastore.NavTransitionStyle
import com.example.core.datastore.ThemeMode
import com.example.core.design.AstraWallpaperBackground
import com.example.core.navigation.AstraDestination
import com.example.core.navigation.AstraFloatingNavBar
import com.example.core.navigation.AstraNavigationRail
import com.example.feature.AstraMainViewModel
import com.example.feature.aosp.AospResearchSheet
import com.example.feature.components.ComponentsKitScreen
import com.example.feature.controlcenter.ControlCenterSheet
import com.example.feature.controlcenter.ControlCenterViewModel
import com.example.feature.integration.SystemIntegrationSheet
import com.example.feature.integration.SystemIntegrationViewModel
import com.example.feature.launcher.LauncherHomeScreen
import com.example.feature.launcher.LauncherViewModel
import com.example.feature.lockscreen.LockScreenStudioScreen
import com.example.feature.lockscreen.LockScreenViewModel
import com.example.feature.notifications.NotificationCenterSheet
import com.example.feature.notifications.NotificationCenterViewModel
import com.example.feature.overview.OverviewScreen
import com.example.feature.settings.SettingsActions
import com.example.feature.settings.SettingsLiveSummary
import com.example.feature.settings.SettingsScreen
import com.example.ui.theme.AstraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as AstraApplication).container

        setContent {
            val viewModel: AstraMainViewModel = viewModel(
                factory = AstraMainViewModel.provideFactory(
                    preferencesRepository = container.preferencesRepository,
                    systemInfoProvider = container.systemInfoProvider,
                )
            )
            val launcherViewModel: LauncherViewModel = viewModel(
                factory = LauncherViewModel.provideFactory(
                    preferencesRepository = container.preferencesRepository,
                    appsRepository = container.installedAppsRepository,
                    layoutRepository = container.launcherLayoutRepository,
                    systemInfoProvider = container.systemInfoProvider,
                )
            )
            val lockScreenViewModel: LockScreenViewModel = viewModel(
                factory = LockScreenViewModel.provideFactory(
                    preferencesRepository = container.preferencesRepository,
                    systemInfoProvider = container.systemInfoProvider,
                    flashlightController = container.flashlightController,
                    notificationRepository = container.notificationRepository,
                )
            )
            val controlCenterViewModel: ControlCenterViewModel = viewModel(
                factory = ControlCenterViewModel.provideFactory(
                    controller = container.controlCenterController,
                    flashlightController = container.flashlightController,
                )
            )
            val notificationViewModel: NotificationCenterViewModel = viewModel(
                factory = NotificationCenterViewModel.provideFactory(
                    preferencesRepository = container.preferencesRepository,
                    notificationRepository = container.notificationRepository,
                )
            )
            val integrationViewModel: SystemIntegrationViewModel = viewModel(
                factory = SystemIntegrationViewModel.provideFactory(
                    manager = container.systemIntegrationManager,
                    lifecycleMonitor = container.appLifecycleMonitor,
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val prefs = uiState.preferences

            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            AstraTheme(
                darkTheme = useDarkTheme,
                dynamicColor = prefs.useDynamicColor,
                glassOpacity = prefs.glassOpacity,
                reduceMotion = prefs.reduceMotion,
                hapticsEnabled = prefs.hapticsEnabled,
            ) {
                AstraAppRoot(
                    state = uiState,
                    viewModel = viewModel,
                    launcherViewModel = launcherViewModel,
                    lockScreenViewModel = lockScreenViewModel,
                    controlCenterViewModel = controlCenterViewModel,
                    notificationViewModel = notificationViewModel,
                    integrationViewModel = integrationViewModel,
                    onApplyWindowBrightness = { brightness ->
                        val lp = window.attributes
                        lp.screenBrightness = brightness.coerceIn(0.08f, 1f)
                        window.attributes = lp
                    },
                )
            }
        }
    }
}

@Composable
private fun AstraAppRoot(
    state: com.example.feature.AstraUiState,
    viewModel: AstraMainViewModel,
    launcherViewModel: LauncherViewModel,
    lockScreenViewModel: LockScreenViewModel,
    controlCenterViewModel: ControlCenterViewModel,
    notificationViewModel: NotificationCenterViewModel,
    integrationViewModel: SystemIntegrationViewModel,
    onApplyWindowBrightness: (Float) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentDestination = AstraDestination.entries.firstOrNull { it.route == currentRoute }
        ?: AstraDestination.OVERVIEW

    val launcherState by launcherViewModel.uiState.collectAsStateWithLifecycle()
    val lockScreenState by lockScreenViewModel.uiState.collectAsStateWithLifecycle()
    val controlCenterState by controlCenterViewModel.uiState.collectAsStateWithLifecycle()
    val notificationState by notificationViewModel.uiState.collectAsStateWithLifecycle()
    val integrationState by integrationViewModel.uiState.collectAsStateWithLifecycle()

    var showControlCenter by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showSystemIntegration by remember { mutableStateOf(false) }
    var showAospResearch by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDiagnostics()
                controlCenterViewModel.refresh()
                notificationViewModel.refreshAccess()
                integrationViewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
    }
    LaunchedEffect(launcherViewModel) {
        launcherViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
    }
    LaunchedEffect(lockScreenViewModel) {
        lockScreenViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
    }
    LaunchedEffect(controlCenterViewModel) {
        controlCenterViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
    }
    LaunchedEffect(notificationViewModel) {
        notificationViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
    }
    LaunchedEffect(integrationViewModel) {
        integrationViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    val navigateTo: (AstraDestination) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(AstraDestination.OVERVIEW.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val reduceMotion = state.preferences.reduceMotion
    val transitionStyle = if (reduceMotion) NavTransitionStyle.INSTANT else state.preferences.navTransitionStyle

    AstraWallpaperBackground(wallpaperPreset = state.preferences.wallpaperPreset) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (useRail) 16.dp else 92.dp),
                    )
                },
            ) { _ ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        AstraNavigationRail(
                            currentDestination = currentDestination,
                            onNavigate = navigateTo,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars),
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AstraDestination.OVERVIEW.route,
                            enterTransition = {
                                when (transitionStyle) {
                                    NavTransitionStyle.INSTANT -> fadeIn(tween(0))
                                    NavTransitionStyle.FADE_SCALE -> fadeIn(tween(180)) + scaleIn(
                                        initialScale = 0.96f,
                                        animationSpec = tween(220),
                                    )
                                    NavTransitionStyle.FLUID_SLIDE -> fadeIn(tween(180)) +
                                        slideIntoContainer(
                                            AnimatedContentTransitionScope.SlideDirection.Up,
                                            animationSpec = tween(220),
                                            initialOffset = { it / 20 },
                                        )
                                }
                            },
                            exitTransition = {
                                when (transitionStyle) {
                                    NavTransitionStyle.INSTANT -> fadeOut(tween(0))
                                    NavTransitionStyle.FADE_SCALE -> fadeOut(tween(140)) + scaleOut(
                                        targetScale = 1.02f,
                                        animationSpec = tween(160),
                                    )
                                    NavTransitionStyle.FLUID_SLIDE -> fadeOut(tween(150))
                                }
                            },
                        ) {
                            composable(AstraDestination.OVERVIEW.route) {
                                OverviewScreen(
                                    state = state,
                                    controlCenterState = controlCenterState,
                                    notificationCount = if (notificationState.isAccessGranted) {
                                        notificationState.activeNotifications.size
                                    } else 0,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onNavigate = navigateTo,
                                    onOpenControlCenter = { showControlCenter = true },
                                    onOpenNotifications = { showNotifications = true },
                                    integrationReadinessLabel = "${integrationState.snapshot.readinessCount}/${integrationState.snapshot.readinessTotal} Ready",
                                    onOpenSystemIntegration = { showSystemIntegration = true },
                                    onOpenAospResearch = { showAospResearch = true },
                                )
                            }
                            composable(AstraDestination.LAUNCHER.route) {
                                LauncherHomeScreen(
                                    state = launcherState,
                                    viewModel = launcherViewModel,
                                    isStandaloneHomeActivity = false,
                                    onOpenControlCenter = { showControlCenter = true },
                                    onOpenNotifications = { showNotifications = true },
                                )
                            }
                            composable(AstraDestination.LOCKSCREEN.route) {
                                LockScreenStudioScreen(
                                    state = lockScreenState,
                                    viewModel = lockScreenViewModel,
                                    onOpenNotifications = { showNotifications = true },
                                )
                            }
                            composable(AstraDestination.COMPONENTS.route) {
                                ComponentsKitScreen(
                                    state = state,
                                    onSampleToggleChange = viewModel::setSampleToggle,
                                    onSampleSegmentChange = viewModel::setSampleSegment,
                                    onButtonTap = viewModel::emitMessage,
                                )
                            }
                            composable(AstraDestination.SETTINGS.route) {
                                val settingsSummary = remember(
                                    launcherState.installedApps,
                                    launcherState.homePages,
                                    launcherState.dockItems,
                                    launcherState.hiddenCount,
                                    notificationState.isAccessGranted,
                                    notificationState.activeNotifications,
                                    notificationState.history,
                                    lockScreenState.securityInfo,
                                    controlCenterState.windowBrightness,
                                    controlCenterState.status,
                                ) {
                                    SettingsLiveSummary(
                                        installedAppsCount = launcherState.installedApps.size,
                                        pinnedAppsCount = launcherState.homePages.sumOf { it.size } + launcherState.dockItems.size,
                                        hiddenAppsCount = launcherState.hiddenCount,
                                        isNotificationAccessGranted = notificationState.isAccessGranted,
                                        activeNotificationsCount = notificationState.activeNotifications.size,
                                        notificationHistoryCount = notificationState.history.size,
                                        lockSecurityInfo = lockScreenState.securityInfo,
                                        windowBrightness = controlCenterState.windowBrightness,
                                        mediaVolumeFraction = controlCenterState.status.musicVolumeFraction,
                                        wifiConnected = controlCenterState.status.wifiConnected,
                                        cellularConnected = controlCenterState.status.cellularConnected,
                                        airplaneModeOn = controlCenterState.status.airplaneModeOn,
                                    )
                                }
                                val settingsActions = remember(
                                    viewModel,
                                    launcherViewModel,
                                    lockScreenViewModel,
                                    controlCenterViewModel,
                                    notificationViewModel,
                                    onApplyWindowBrightness,
                                ) {
                                    SettingsActions(
                                        onSelectThemeMode = viewModel::setThemeMode,
                                        onToggleDynamicColor = viewModel::setDynamicColor,
                                        onGlassOpacityChange = viewModel::setGlassOpacity,
                                        onApplyWindowBrightness = { value ->
                                            controlCenterViewModel.setWindowBrightness(value)
                                            onApplyWindowBrightness(value)
                                        },
                                        onToggleReduceMotion = viewModel::setReduceMotion,
                                        onSelectNavBarStyle = viewModel::setNavBarStyle,
                                        onSelectNavTransitionStyle = viewModel::setNavTransitionStyle,
                                        onToggleInAppStatusBar = viewModel::setShowInAppStatusBar,
                                        onToggleGestureIndicator = viewModel::setShowGestureIndicator,
                                        onSelectHomeWallpaper = viewModel::setWallpaperPreset,
                                        onSelectLockWallpaper = lockScreenViewModel::setWallpaperPreset,
                                        onOpenWallpaperChooser = viewModel::openWallpaperChooser,
                                        onSelectIconShape = launcherViewModel::setIconShapeStyle,
                                        onSelectLauncherGrid = launcherViewModel::setLauncherGrid,
                                        onToggleHomeLabels = launcherViewModel::setShowHomeLabels,
                                        onToggleDockLabels = launcherViewModel::setShowDockLabels,
                                        onOpenDefaultHomeSettings = viewModel::openDefaultHomeSettings,
                                        onResetLauncherLayout = launcherViewModel::resetLayout,
                                        onSelectLockClockStyle = lockScreenViewModel::setClockStyle,
                                        onSelectLockClockTint = lockScreenViewModel::setClockTint,
                                        onSelectLockWidgetSlot = lockScreenViewModel::setWidgetSlot,
                                        onToggleLockShowDate = lockScreenViewModel::setShowDate,
                                        onToggleLock24Hour = lockScreenViewModel::set24HourFormat,
                                        onToggleLockNotifSlot = lockScreenViewModel::setShowNotificationSlot,
                                        onToggleCcMediaModule = viewModel::setCcShowMediaModule,
                                        onToggleCcQuickActions = viewModel::setCcShowQuickActions,
                                        onToggleCcSystemRow = viewModel::setCcShowSystemRow,
                                        onOpenControlCenter = { showControlCenter = true },
                                        onToggleNotifSaveHistory = notificationViewModel::setSaveHistory,
                                        onToggleNotifHidePreviews = notificationViewModel::setHidePreviews,
                                        onToggleNotifGroupByApp = notificationViewModel::setGroupByApp,
                                        onOpenNotifications = { showNotifications = true },
                                        onOpenNotificationAccessSettings = notificationViewModel::openAccessSettings,
                                        onOpenAppNotificationSettings = viewModel::openAppNotificationSettings,
                                        onClearNotificationHistory = notificationViewModel::clearHistory,
                                        onToggleHaptics = viewModel::setHapticsEnabled,
                                        onMusicVolumeChange = controlCenterViewModel::setMusicVolume,
                                        onOpenSoundSettings = viewModel::openSoundSettings,
                                        onOpenDndSettings = viewModel::openDndSettings,
                                        onOpenDisplaySettings = viewModel::openDisplaySettings,
                                        onOpenBatterySettings = viewModel::openBatterySettings,
                                        onOpenBatteryOptimizationSettings = viewModel::openBatteryOptimizationSettings,
                                        onUnhideAllApps = launcherViewModel::unhideAllApps,
                                        onOpenManageAppsSettings = viewModel::openManageAppsSettings,
                                        onOpenDefaultAppsSettings = viewModel::openDefaultAppsSettings,
                                        onOpenOwnAppDetailsSettings = viewModel::openOwnAppDetailsSettings,
                                        onOpenPrivacySettings = viewModel::openPrivacySettings,
                                        onOpenSecuritySettings = viewModel::openSecuritySettings,
                                        onOpenSystemSettings = viewModel::openSystemSettings,
                                        onOpenSystemIntegration = { showSystemIntegration = true },
                                        onOpenAospResearch = { showAospResearch = true },
                                        onRefreshDiagnostics = {
                                            viewModel.refreshDiagnostics()
                                            controlCenterViewModel.refresh()
                                            notificationViewModel.refreshAccess()
                                            integrationViewModel.refresh()
                                        },
                                        onResetAllDefaults = viewModel::resetDefaults,
                                    )
                                }
                                SettingsScreen(
                                    state = state,
                                    summary = settingsSummary,
                                    actions = settingsActions,
                                )
                            }
                        }

                        if (!useRail) {
                            AstraFloatingNavBar(
                                currentDestination = currentDestination,
                                onNavigate = navigateTo,
                                style = state.preferences.navBarStyle,
                                showGestureIndicator = state.preferences.showGestureIndicator,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showControlCenter) {
        ControlCenterSheet(
            state = controlCenterState,
            viewModel = controlCenterViewModel,
            onApplyWindowBrightness = onApplyWindowBrightness,
            onShowInfo = { msg -> viewModel.emitMessage(msg) },
            onDismiss = { showControlCenter = false },
            showMediaModule = state.preferences.ccShowMediaModule,
            showQuickActions = state.preferences.ccShowQuickActions,
            showSystemRow = state.preferences.ccShowSystemRow,
        )
    }

    if (showNotifications) {
        NotificationCenterSheet(
            state = notificationState,
            viewModel = notificationViewModel,
            onDismiss = { showNotifications = false },
        )
    }

    if (showSystemIntegration) {
        SystemIntegrationSheet(
            state = integrationState,
            viewModel = integrationViewModel,
            onDismiss = { showSystemIntegration = false },
        )
    }

    if (showAospResearch) {
        AospResearchSheet(
            diagnostics = state.diagnostics,
            onDismiss = { showAospResearch = false },
        )
    }
}
