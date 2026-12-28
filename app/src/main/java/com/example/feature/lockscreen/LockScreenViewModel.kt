package com.example.feature.lockscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.datastore.AstraPreferences
import com.example.core.datastore.LockClockStyle
import com.example.core.datastore.LockClockTint
import com.example.core.datastore.LockWidgetSlot
import com.example.core.datastore.PreferencesRepository
import com.example.core.datastore.WallpaperPreset
import com.example.core.platform.FlashlightController
import com.example.core.platform.LockScreenSecurityInfo
import com.example.core.platform.SystemInfoProvider
import com.example.data.repository.NotificationRepository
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
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class LockScreenUiState(
    val preferences: AstraPreferences = AstraPreferences(),
    val timeHours: String = "09",
    val timeMinutes: String = "41",
    val dateText: String = "Monday, December 28",
    val amPmLabel: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val dayProgress: Float = 0.5f,
    val securityInfo: LockScreenSecurityInfo = LockScreenSecurityInfo(false, null),
    val isTorchAvailable: Boolean = false,
    val isTorchOn: Boolean = false,
    val isNotificationAccessGranted: Boolean = false,
    val activeNotificationCount: Int = 0,
    val latestNotificationTitle: String? = null,
)

private data class ClockSnapshot(
    val hours24: String,
    val hours12: String,
    val minutes: String,
    val amPm: String,
    val dateText: String,
    val dayProgress: Float,
)

class LockScreenViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val systemInfoProvider: SystemInfoProvider,
    private val flashlightController: FlashlightController,
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    private val clockFlow = MutableStateFlow(readClockSnapshot())
    private val securityFlow = MutableStateFlow(systemInfoProvider.readLockScreenSecurityInfo())
    private val batteryFlow = MutableStateFlow(readBatteryPair())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<LockScreenUiState> = combine(
        preferencesRepository.preferencesFlow,
        clockFlow,
        combine(securityFlow, batteryFlow) { s, b -> s to b },
        combine(flashlightController.isAvailable, flashlightController.isTorchOn) { a, on -> a to on },
        combine(notificationRepository.isAccessGranted, notificationRepository.activeNotifications) { g, list -> g to list },
    ) { prefs, clock, secBat, torchPair, notifPair ->
        val (security, battery) = secBat
        val (torchAvailable, torchOn) = torchPair
        val (accessGranted, activeList) = notifPair
        val latest = activeList.firstOrNull()
        val latestTitle = when {
            !accessGranted || latest == null -> null
            prefs.notifHidePreviews -> latest.appLabel
            else -> "${latest.appLabel}: ${latest.title}"
        }
        LockScreenUiState(
            preferences = prefs,
            timeHours = if (prefs.lock24HourFormat) clock.hours24 else clock.hours12,
            timeMinutes = clock.minutes,
            dateText = clock.dateText,
            amPmLabel = if (prefs.lock24HourFormat) "" else clock.amPm,
            batteryPercent = battery.first,
            isCharging = battery.second,
            dayProgress = clock.dayProgress,
            securityInfo = security,
            isTorchAvailable = torchAvailable,
            isTorchOn = torchOn,
            isNotificationAccessGranted = accessGranted,
            activeNotificationCount = activeList.size,
            latestNotificationTitle = latestTitle,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LockScreenUiState(
            securityInfo = securityFlow.value,
            isTorchAvailable = flashlightController.isAvailable.value,
            isTorchOn = flashlightController.isTorchOn.value,
        ),
    )

    init {
        viewModelScope.launch {
            while (true) {
                clockFlow.value = readClockSnapshot()
                batteryFlow.value = readBatteryPair()
                securityFlow.value = systemInfoProvider.readLockScreenSecurityInfo()
                delay(15_000)
            }
        }
    }

    fun setClockStyle(style: LockClockStyle) {
        viewModelScope.launch { preferencesRepository.setLockClockStyle(style) }
    }

    fun setClockTint(tint: LockClockTint) {
        viewModelScope.launch { preferencesRepository.setLockClockTint(tint) }
    }

    fun setWidgetSlot(slot: LockWidgetSlot) {
        viewModelScope.launch { preferencesRepository.setLockWidgetSlot(slot) }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch { preferencesRepository.setLockWallpaperPreset(preset) }
    }

    fun setShowDate(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setLockShowDate(show) }
    }

    fun setShowNotificationSlot(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setLockShowNotificationSlot(show) }
    }

    fun set24HourFormat(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setLock24HourFormat(enabled) }
    }

    fun toggleFlashlight() {
        val result = flashlightController.toggle()
        result.onFailure { err ->
            _events.tryEmit(err.message ?: "Flashlight unavailable on this device.")
        }
    }

    fun openCamera() {
        if (!systemInfoProvider.launchCamera()) {
            _events.tryEmit("No Camera app available on this device.")
        }
    }

    fun openSystemSecuritySettings() {
        if (!systemInfoProvider.launchSecuritySettings()) {
            _events.tryEmit("Unable to open Android Security settings.")
        }
    }

    private fun readBatteryPair(): Pair<Int, Boolean> {
        val diag = systemInfoProvider.readDiagnostics()
        return diag.batteryPercent to diag.isCharging
    }

    private fun readClockSnapshot(): ClockSnapshot {
        val now = Date()
        val cal = Calendar.getInstance()
        val minutesPassed = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return ClockSnapshot(
            hours24 = SimpleDateFormat("HH", Locale.getDefault()).format(now),
            hours12 = SimpleDateFormat("h", Locale.getDefault()).format(now),
            minutes = SimpleDateFormat("mm", Locale.getDefault()).format(now),
            amPm = SimpleDateFormat("a", Locale.getDefault()).format(now),
            dateText = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now),
            dayProgress = (minutesPassed / 1440f).coerceIn(0f, 1f),
        )
    }

    companion object {
        fun provideFactory(
            preferencesRepository: PreferencesRepository,
            systemInfoProvider: SystemInfoProvider,
            flashlightController: FlashlightController,
            notificationRepository: NotificationRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LockScreenViewModel(
                    preferencesRepository = preferencesRepository,
                    systemInfoProvider = systemInfoProvider,
                    flashlightController = flashlightController,
                    notificationRepository = notificationRepository,
                ) as T
            }
        }
    }
}
