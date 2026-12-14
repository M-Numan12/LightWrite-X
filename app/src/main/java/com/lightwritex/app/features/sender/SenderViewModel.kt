package com.lightwritex.app.features.sender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.core.constants.MorseConstants
import com.lightwritex.app.data.local.preferences.AppPreferences
import com.lightwritex.app.domain.usecases.SendOpticalMessageUseCase
import com.lightwritex.app.security.MessageValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SenderUiState(
    val inputText: String = "",
    val encodedMorse: String = "",
    val unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS,
    val includeChecksum: Boolean = false,
    val isTransmitting: Boolean = false,
    val isLightOn: Boolean = false,
    val progress: Float = 0f,
    val activeSymbol: String = "",
    val estimatedDurationMs: Long = 0L,
    val hasHardwareFlash: Boolean = true,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class SenderViewModel(
    private val sendOpticalMessageUseCase: SendOpticalMessageUseCase,
    private val flashlightController: FlashlightController,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SenderUiState(hasHardwareFlash = flashlightController.hasHardwareFlash)
    )
    val uiState: StateFlow<SenderUiState> = _uiState.asStateFlow()

    private var transmitJob: Job? = null

    init {
        viewModelScope.launch {
            flashlightController.isTorchOn.collect { torchOn ->
                _uiState.update { it.copy(isLightOn = torchOn) }
            }
        }
        viewModelScope.launch {
            appPreferences.settingsFlow.collect { settings ->
                if (!_uiState.value.isTransmitting) {
                    updateUnitDurationInternal(settings.unitDurationMs)
                }
            }
        }
    }

    fun onTextChanged(text: String) {
        val state = _uiState.value
        val encoded = if (text.isBlank()) null else sendOpticalMessageUseCase.prepare(
            text = text,
            unitDurationMs = state.unitDurationMs,
            includeChecksum = state.includeChecksum
        )
        _uiState.update {
            it.copy(
                inputText = text,
                encodedMorse = encoded?.morseCode ?: "",
                estimatedDurationMs = encoded?.estimatedDurationMs ?: 0L,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun onUnitDurationChanged(unitMs: Long) {
        val clamped = unitMs.coerceIn(MorseConstants.MIN_UNIT_MS, MorseConstants.MAX_UNIT_MS)
        updateUnitDurationInternal(clamped)
        viewModelScope.launch {
            appPreferences.setUnitDurationMs(clamped)
        }
    }

    private fun updateUnitDurationInternal(unitMs: Long) {
        val text = _uiState.value.inputText
        val encoded = if (text.isBlank()) null else sendOpticalMessageUseCase.prepare(
            text = text,
            unitDurationMs = unitMs,
            includeChecksum = _uiState.value.includeChecksum
        )
        _uiState.update {
            it.copy(
                unitDurationMs = unitMs,
                encodedMorse = encoded?.morseCode ?: "",
                estimatedDurationMs = encoded?.estimatedDurationMs ?: 0L
            )
        }
    }

    fun onToggleChecksum(enabled: Boolean) {
        val text = _uiState.value.inputText
        val encoded = if (text.isBlank()) null else sendOpticalMessageUseCase.prepare(
            text = text,
            unitDurationMs = _uiState.value.unitDurationMs,
            includeChecksum = enabled
        )
        _uiState.update {
            it.copy(
                includeChecksum = enabled,
                encodedMorse = encoded?.morseCode ?: "",
                estimatedDurationMs = encoded?.estimatedDurationMs ?: 0L
            )
        }
    }

    fun startTransmission(repeatSos: Boolean = false) {
        if (_uiState.value.isTransmitting) return
        val textToSend = if (repeatSos) MorseConstants.SOS_TEXT else _uiState.value.inputText
        val validation = MessageValidator.validatePlainText(textToSend)
        if (!validation.isValid) {
            _uiState.update { it.copy(errorMessage = validation.errorMessage) }
            return
        }

        val encoded = sendOpticalMessageUseCase.prepare(
            text = validation.sanitizedText,
            unitDurationMs = _uiState.value.unitDurationMs,
            includeChecksum = if (repeatSos) false else _uiState.value.includeChecksum
        )

        if (encoded.pulses.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No supported Morse characters in message.") }
            return
        }

        transmitJob = viewModelScope.launch {
            val saveHistory = appPreferences.settingsFlow.first().storeCommunicationHistory
            _uiState.update {
                it.copy(
                    inputText = if (repeatSos) MorseConstants.SOS_TEXT else it.inputText,
                    encodedMorse = encoded.morseCode,
                    isTransmitting = true,
                    progress = 0f,
                    errorMessage = null,
                    statusMessage = if (it.hasHardwareFlash) {
                        "Transmitting optical pulses..."
                    } else {
                        "No hardware flash detected — running visual pulse simulation"
                    }
                )
            }
            try {
                sendOpticalMessageUseCase.transmit(
                    encoded = encoded,
                    isSos = repeatSos,
                    saveToHistory = saveHistory
                ) { index, total, pulse ->
                    _uiState.update {
                        it.copy(
                            progress = (index + 1).toFloat() / total.toFloat(),
                            activeSymbol = pulse.symbolLabel
                        )
                    }
                }
                _uiState.update {
                    it.copy(
                        isTransmitting = false,
                        progress = 1f,
                        activeSymbol = "",
                        statusMessage = "Transmission completed successfully."
                    )
                }
            } catch (_: CancellationException) {
                _uiState.update {
                    it.copy(
                        isTransmitting = false,
                        progress = 0f,
                        activeSymbol = "",
                        statusMessage = "Transmission stopped."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isTransmitting = false,
                        errorMessage = "Flashlight error: ${e.message ?: "Unable to transmit"}"
                    )
                }
            }
        }
    }

    fun stopTransmission() {
        transmitJob?.cancel()
        transmitJob = null
        sendOpticalMessageUseCase.stop()
        _uiState.update {
            it.copy(
                isTransmitting = false,
                isLightOn = false,
                progress = 0f,
                activeSymbol = "",
                statusMessage = "Transmission stopped."
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTransmission()
    }
}
