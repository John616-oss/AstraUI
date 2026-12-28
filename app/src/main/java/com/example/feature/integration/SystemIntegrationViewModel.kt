package com.example.feature.integration

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.platform.AppLifecycleMonitor
import com.example.core.platform.AppLifecycleSnapshot
import com.example.core.platform.SystemIntegrationManager
import com.example.core.platform.SystemIntegrationSnapshot
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SystemIntegrationUiState(
    val snapshot: SystemIntegrationSnapshot = SystemIntegrationSnapshot(),
    val lifecycle: AppLifecycleSnapshot = AppLifecycleSnapshot(),
    val isApplyingWallpaper: Boolean = false,
)

class SystemIntegrationViewModel(
    private val manager: SystemIntegrationManager,
    private val lifecycleMonitor: AppLifecycleMonitor,
) : ViewModel() {

    private val snapshotFlow = MutableStateFlow(manager.readSnapshot())
    private val applyingWallpaperFlow = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<SystemIntegrationUiState> = combine(
        snapshotFlow,
        lifecycleMonitor.snapshot,
        applyingWallpaperFlow,
    ) { snapshot, lifecycle, applying ->
        SystemIntegrationUiState(
            snapshot = snapshot,
            lifecycle = lifecycle,
            isApplyingWallpaper = applying,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SystemIntegrationUiState(
            snapshot = snapshotFlow.value,
            lifecycle = lifecycleMonitor.snapshot.value,
        ),
    )

    fun refresh() {
        snapshotFlow.value = manager.readSnapshot()
    }

    fun createDefaultHomeRoleIntent(): Intent? = manager.createDefaultHomeRoleIntent()

    fun applyBundledWallpaper(useDark: Boolean) {
        if (applyingWallpaperFlow.value) return
        viewModelScope.launch {
            applyingWallpaperFlow.value = true
            val result = manager.applyBundledWallpaper(useDark)
            applyingWallpaperFlow.value = false
            result.onSuccess {
                _events.emit(
                    if (useDark) "Obsidian wallpaper applied to device."
                    else "Pearl wallpaper applied to device."
                )
            }.onFailure { err ->
                _events.emit(err.message ?: "Unable to apply system wallpaper.")
            }
            refresh()
        }
    }

    fun openAccessibilitySettings() {
        if (!manager.openAccessibilitySettings()) {
            _events.tryEmit("Accessibility settings are unavailable on this device.")
        }
    }

    fun openNotificationAccessSettings() {
        if (!manager.openNotificationAccessSettings()) {
            _events.tryEmit("Notification Access settings are unavailable.")
        }
    }

    fun openWallpaperChooser() {
        if (!manager.openWallpaperChooser()) {
            _events.tryEmit("System wallpaper picker is unavailable.")
        }
    }

    fun openBatteryOptimizationSettings() {
        if (!manager.openBatteryOptimizationSettings()) {
            _events.tryEmit("Battery optimization settings are unavailable.")
        }
    }

    fun openAppDetailsSettings() {
        if (!manager.openAppDetailsSettings()) {
            _events.tryEmit("App Info settings are unavailable.")
        }
    }

    fun openPrivacySettings() {
        if (!manager.openPrivacySettings()) {
            _events.tryEmit("Privacy settings are unavailable.")
        }
    }

    fun openDefaultAppsSettings() {
        if (!manager.openDefaultAppsSettings()) {
            _events.tryEmit("Default apps settings are unavailable.")
        }
    }

    fun emitMessage(message: String) {
        _events.tryEmit(message)
    }

    companion object {
        fun provideFactory(
            manager: SystemIntegrationManager,
            lifecycleMonitor: AppLifecycleMonitor,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SystemIntegrationViewModel(manager, lifecycleMonitor) as T
            }
        }
    }
}
