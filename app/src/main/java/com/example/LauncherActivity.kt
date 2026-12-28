package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.datastore.ThemeMode
import com.example.core.design.AstraWallpaperBackground
import com.example.feature.controlcenter.ControlCenterSheet
import com.example.feature.controlcenter.ControlCenterViewModel
import com.example.feature.launcher.LauncherHomeScreen
import com.example.feature.launcher.LauncherViewModel
import com.example.feature.notifications.NotificationCenterSheet
import com.example.feature.notifications.NotificationCenterViewModel
import com.example.ui.theme.AstraTheme

/**
 * Dedicated CATEGORY_HOME launcher activity with translucent Control Center and Notification Center overlays.
 */
class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as AstraApplication).container

        setContent {
            val launcherViewModel: LauncherViewModel = viewModel(
                factory = LauncherViewModel.provideFactory(
                    preferencesRepository = container.preferencesRepository,
                    appsRepository = container.installedAppsRepository,
                    layoutRepository = container.launcherLayoutRepository,
                    systemInfoProvider = container.systemInfoProvider,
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
            val state by launcherViewModel.uiState.collectAsStateWithLifecycle()
            val controlCenterState by controlCenterViewModel.uiState.collectAsStateWithLifecycle()
            val notificationState by notificationViewModel.uiState.collectAsStateWithLifecycle()
            var showControlCenter by remember { mutableStateOf(false) }
            var showNotifications by remember { mutableStateOf(false) }

            val prefs = state.preferences
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(launcherViewModel) {
                launcherViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
            }
            LaunchedEffect(controlCenterViewModel) {
                controlCenterViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
            }
            LaunchedEffect(notificationViewModel) {
                notificationViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        launcherViewModel.refreshDiagnostics()
                        controlCenterViewModel.refresh()
                        notificationViewModel.refreshAccess()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            BackHandler(enabled = !showControlCenter && !showNotifications) { }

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
                AstraWallpaperBackground(wallpaperPreset = prefs.wallpaperPreset) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            )
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            LauncherHomeScreen(
                                state = state,
                                viewModel = launcherViewModel,
                                isStandaloneHomeActivity = true,
                                onOpenControlCenter = { showControlCenter = true },
                                onOpenNotifications = { showNotifications = true },
                            )
                        }
                    }

                    if (showControlCenter) {
                        ControlCenterSheet(
                            state = controlCenterState,
                            viewModel = controlCenterViewModel,
                            onApplyWindowBrightness = { brightness ->
                                val lp = window.attributes
                                lp.screenBrightness = brightness.coerceIn(0.08f, 1f)
                                window.attributes = lp
                            },
                            onShowInfo = { msg -> launcherViewModel.emitMessage(msg) },
                            onDismiss = { showControlCenter = false },
                            showMediaModule = prefs.ccShowMediaModule,
                            showQuickActions = prefs.ccShowQuickActions,
                            showSystemRow = prefs.ccShowSystemRow,
                        )
                    }

                    if (showNotifications) {
                        NotificationCenterSheet(
                            state = notificationState,
                            viewModel = notificationViewModel,
                            onDismiss = { showNotifications = false },
                        )
                    }
                }
            }
        }
    }
}
