package com.example.feature.controlcenter

import android.view.KeyEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.platform.ControlCenterController
import com.example.core.platform.ControlCenterStatus
import com.example.core.platform.FlashlightController
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ControlCenterUiState(
    val status: ControlCenterStatus = ControlCenterStatus(
        wifiConnected = false,
        cellularConnected = false,
        airplaneModeOn = false,
        autoRotateOn = true,
        dndActive = false,
        batteryPercent = 100,
        isCharging = false,
        musicVolumeFraction = 0.5f,
        maxMusicVolume = 15,
        currentMusicVolume = 7,
        isMusicActive = false,
    ),
    val windowBrightness: Float = 0.65f,
    val isTorchAvailable: Boolean = false,
    val isTorchOn: Boolean = false,
)

class ControlCenterViewModel(
    private val controller: ControlCenterController,
    private val flashlightController: FlashlightController,
) : ViewModel() {

    private val statusFlow = MutableStateFlow(controller.readStatus())
    private val brightnessFlow = MutableStateFlow(0.65f)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<ControlCenterUiState> = combine(
        statusFlow,
        brightnessFlow,
        flashlightController.isAvailable,
        flashlightController.isTorchOn,
    ) { status, brightness, torchAvailable, torchOn ->
        ControlCenterUiState(
            status = status,
            windowBrightness = brightness,
            isTorchAvailable = torchAvailable,
            isTorchOn = torchOn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ControlCenterUiState(
            status = statusFlow.value,
            isTorchAvailable = flashlightController.isAvailable.value,
            isTorchOn = flashlightController.isTorchOn.value,
        ),
    )

    fun refresh() {
        statusFlow.value = controller.readStatus()
    }

    fun setWindowBrightness(value: Float) {
        brightnessFlow.value = value.coerceIn(0.08f, 1f)
    }

    fun setMusicVolume(fraction: Float) {
        val result = controller.setMusicVolumeFraction(fraction)
        result.onSuccess {
            statusFlow.value = controller.readStatus()
        }.onFailure {
            _events.tryEmit("Volume adjustment blocked by system Do Not Disturb policy.")
        }
    }

    fun toggleFlashlight() {
        flashlightController.toggle().onFailure { err ->
            _events.tryEmit(err.message ?: "Flashlight unavailable on this device.")
        }
    }

    fun mediaPrevious() {
        if (!controller.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)) {
            _events.tryEmit("Unable to send media command.")
        }
    }

    fun mediaPlayPause() {
        if (!controller.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)) {
            _events.tryEmit("Unable to send media command.")
        } else {
            statusFlow.value = controller.readStatus()
        }
    }

    fun mediaNext() {
        if (!controller.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)) {
            _events.tryEmit("Unable to send media command.")
        }
    }

    fun openInternetPanel() {
        if (!controller.openInternetPanel()) {
            _events.tryEmit("Unable to open Internet connectivity panel.")
        }
    }

    fun openBluetoothSettings() {
        if (!controller.openBluetoothSettings()) {
            _events.tryEmit("Unable to open Bluetooth settings.")
        }
    }

    fun openAirplaneModeSettings() {
        if (!controller.openAirplaneModeSettings()) {
            _events.tryEmit("Unable to open Airplane mode settings.")
        }
    }

    fun openDndSettings() {
        if (!controller.openDndSettings()) {
            _events.tryEmit("Unable to open Do Not Disturb settings.")
        }
    }

    fun openDisplaySettings() {
        if (!controller.openDisplaySettings()) {
            _events.tryEmit("Unable to open Display settings.")
        }
    }

    fun openBatterySettings() {
        if (!controller.openBatterySettings()) {
            _events.tryEmit("Unable to open Battery settings.")
        }
    }

    fun openCamera() {
        if (!controller.openCamera()) {
            _events.tryEmit("No Camera app available on this device.")
        }
    }

    fun openSystemSettings() {
        if (!controller.openSystemSettings()) {
            _events.tryEmit("Unable to open Android System Settings.")
        }
    }

    companion object {
        fun provideFactory(
            controller: ControlCenterController,
            flashlightController: FlashlightController,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ControlCenterViewModel(
                    controller = controller,
                    flashlightController = flashlightController,
                ) as T
            }
        }
    }
}
