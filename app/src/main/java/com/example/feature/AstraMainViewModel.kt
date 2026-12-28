package com.example.feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.datastore.AstraPreferences
import com.example.core.datastore.IconShapeStyle
import com.example.core.datastore.LauncherGridPreset
import com.example.core.datastore.NavBarStyle
import com.example.core.datastore.NavTransitionStyle
import com.example.core.datastore.PreferencesRepository
import com.example.core.datastore.ThemeMode
import com.example.core.datastore.WallpaperPreset
import com.example.core.platform.AudioSystemInfo
import com.example.core.platform.BatteryDiagnostics
import com.example.core.platform.DeviceDiagnostics
import com.example.core.platform.SystemInfoProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AstraUiState(
    val preferences: AstraPreferences = AstraPreferences(),
    val diagnostics: DeviceDiagnostics = DeviceDiagnostics(
        manufacturer = "Android",
        model = "Device",
        deviceCode = "generic",
        androidVersion = "14",
        sdkInt = 34,
        totalRamGb = 0.0,
        batteryPercent = 100,
        isCharging = false,
        currentDefaultLauncher = "System Default",
        isAstraDefaultLauncher = false,
        isTargetGalaxyA15 = false,
        supportsDynamicColor = true,
        supportsWindowBlur = true,
    ),
    val batteryDiagnostics: BatteryDiagnostics = BatteryDiagnostics(),
    val audioSystemInfo: AudioSystemInfo = AudioSystemInfo(),
    val displaySummary: String = "Adaptive",
    val currentTimeText: String = "09:41",
    val currentDateText: String = "Monday",
    val sampleToggleEnabled: Boolean = true,
    val sampleSegmentIndex: Int = 0,
)

class AstraMainViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val systemInfoProvider: SystemInfoProvider,
) : ViewModel() {

    private val diagnosticsFlow = MutableStateFlow(systemInfoProvider.readDiagnostics())
    private val batteryFlow = MutableStateFlow(systemInfoProvider.readBatteryDiagnostics())
    private val audioFlow = MutableStateFlow(systemInfoProvider.readAudioSystemInfo())
    private val displaySummary = systemInfoProvider.readDisplaySummary()
    private val timeFlow = MutableStateFlow(formatTimeAndDate())
    private val sampleToggleFlow = MutableStateFlow(true)
    private val sampleSegmentFlow = MutableStateFlow(0)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<AstraUiState> = combine(
        preferencesRepository.preferencesFlow,
        diagnosticsFlow,
        combine(batteryFlow, audioFlow) { b, a -> b to a },
        timeFlow,
        combine(sampleToggleFlow, sampleSegmentFlow) { t, s -> t to s },
    ) { prefs, diag, extraPair, timePair, samplePair ->
        AstraUiState(
            preferences = prefs,
            diagnostics = diag,
            batteryDiagnostics = extraPair.first,
            audioSystemInfo = extraPair.second,
            displaySummary = displaySummary,
            currentTimeText = timePair.first,
            currentDateText = timePair.second,
            sampleToggleEnabled = samplePair.first,
            sampleSegmentIndex = samplePair.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AstraUiState(
            diagnostics = diagnosticsFlow.value,
            batteryDiagnostics = batteryFlow.value,
            audioSystemInfo = audioFlow.value,
            displaySummary = displaySummary,
            currentTimeText = timeFlow.value.first,
            currentDateText = timeFlow.value.second,
        ),
    )

    init {
        viewModelScope.launch {
            while (true) {
                timeFlow.value = formatTimeAndDate()
                delay(15_000)
            }
        }
    }

    fun refreshDiagnostics() {
        diagnosticsFlow.value = systemInfoProvider.readDiagnostics()
        batteryFlow.value = systemInfoProvider.readBatteryDiagnostics()
        audioFlow.value = systemInfoProvider.readAudioSystemInfo()
        timeFlow.value = formatTimeAndDate()
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDynamicColor(enabled) }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch { preferencesRepository.setWallpaperPreset(preset) }
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch { preferencesRepository.setGlassOpacity(opacity) }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setReduceMotion(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setIconShapeStyle(style: IconShapeStyle) {
        viewModelScope.launch { preferencesRepository.setIconShapeStyle(style) }
    }

    fun setLauncherGrid(preset: LauncherGridPreset) {
        viewModelScope.launch { preferencesRepository.setLauncherGrid(preset) }
    }

    fun setShowDockLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowDockLabels(show) }
    }

    fun setNavBarStyle(style: NavBarStyle) {
        viewModelScope.launch { preferencesRepository.setNavBarStyle(style) }
    }

    fun setNavTransitionStyle(style: NavTransitionStyle) {
        viewModelScope.launch { preferencesRepository.setNavTransitionStyle(style) }
    }

    fun setShowInAppStatusBar(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowInAppStatusBar(show) }
    }

    fun setShowGestureIndicator(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowGestureIndicator(show) }
    }

    fun setCcShowMediaModule(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setCcShowMediaModule(show) }
    }

    fun setCcShowQuickActions(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setCcShowQuickActions(show) }
    }

    fun setCcShowSystemRow(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setCcShowSystemRow(show) }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            preferencesRepository.resetDefaults()
            _events.emit("Preferences restored to AstraUI defaults.")
        }
    }

    fun setSampleToggle(enabled: Boolean) {
        sampleToggleFlow.value = enabled
    }

    fun setSampleSegment(index: Int) {
        sampleSegmentFlow.value = index
    }

    fun openDialer() {
        if (!systemInfoProvider.launchDialer()) {
            _events.tryEmit("No Phone app handler available on this device.")
        }
    }

    fun openMessages() {
        if (!systemInfoProvider.launchMessages()) {
            _events.tryEmit("No Messages app handler available on this device.")
        }
    }

    fun openCamera() {
        if (!systemInfoProvider.launchCamera()) {
            _events.tryEmit("No Camera app handler available on this device.")
        }
    }

    fun openSystemSettings() {
        if (!systemInfoProvider.launchSystemSettings()) {
            _events.tryEmit("Unable to open Android System Settings.")
        }
    }

    fun openDefaultHomeSettings() {
        if (!systemInfoProvider.launchDefaultHomeSettings()) {
            _events.tryEmit("Default Home settings are unavailable on this device.")
        }
    }

    fun openDisplaySettings() {
        if (!systemInfoProvider.launchDisplaySettings()) {
            _events.tryEmit("Display settings are unavailable on this device.")
        }
    }

    fun openWallpaperChooser() {
        if (!systemInfoProvider.launchWallpaperChooser()) {
            _events.tryEmit("System wallpaper picker is unavailable on this device.")
        }
    }

    fun openAppNotificationSettings() {
        if (!systemInfoProvider.launchAppNotificationSettings()) {
            _events.tryEmit("Notification settings are unavailable on this device.")
        }
    }

    fun openSoundSettings() {
        if (!systemInfoProvider.launchSoundSettings()) {
            _events.tryEmit("Sound settings are unavailable on this device.")
        }
    }

    fun openDndSettings() {
        if (!systemInfoProvider.launchDndSettings()) {
            _events.tryEmit("Do Not Disturb settings are unavailable on this device.")
        }
    }

    fun openBatterySettings() {
        if (!systemInfoProvider.launchBatterySettings()) {
            _events.tryEmit("Battery settings are unavailable on this device.")
        }
    }

    fun openBatteryOptimizationSettings() {
        if (!systemInfoProvider.launchBatteryOptimizationSettings()) {
            _events.tryEmit("Battery optimization settings are unavailable on this device.")
        }
    }

    fun openManageAppsSettings() {
        if (!systemInfoProvider.launchManageAppsSettings()) {
            _events.tryEmit("App settings are unavailable on this device.")
        }
    }

    fun openDefaultAppsSettings() {
        if (!systemInfoProvider.launchDefaultAppsSettings()) {
            _events.tryEmit("Default apps settings are unavailable on this device.")
        }
    }

    fun openOwnAppDetailsSettings() {
        if (!systemInfoProvider.launchOwnAppDetailsSettings()) {
            _events.tryEmit("App Info is unavailable on this device.")
        }
    }

    fun openPrivacySettings() {
        if (!systemInfoProvider.launchPrivacySettings()) {
            _events.tryEmit("Privacy settings are unavailable on this device.")
        }
    }

    fun openSecuritySettings() {
        if (!systemInfoProvider.launchSecuritySettings()) {
            _events.tryEmit("Security settings are unavailable on this device.")
        }
    }

    fun emitMessage(message: String) {
        _events.tryEmit(message)
    }

    private fun formatTimeAndDate(): Pair<String, String> {
        val now = Date()
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        return timeFmt.format(now) to dateFmt.format(now)
    }

    companion object {
        fun provideFactory(
            preferencesRepository: PreferencesRepository,
            systemInfoProvider: SystemInfoProvider,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AstraMainViewModel(preferencesRepository, systemInfoProvider) as T
            }
        }
    }
}
