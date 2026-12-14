package com.lightwritex.app.features.receiver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.core.constants.MorseConstants
import com.lightwritex.app.data.local.preferences.AppPreferences
import com.lightwritex.app.domain.usecases.ReceiveOpticalMessageUseCase
import com.lightwritex.app.features.morse.MorseEncoder
import com.lightwritex.app.features.recognition.PatternRecognizer
import com.lightwritex.app.features.recognition.RecognitionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReceiverUiState(
    val isScanning: Boolean = false,
    val useAdaptiveThreshold: Boolean = true,
    val unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS,
    val recognition: RecognitionResult = RecognitionResult(),
    val brightnessHistory: List<Float> = emptyList(),
    val thresholdHistory: List<Float> = emptyList(),
    val statusMessage: String = "Point the reticle at a transmitting flashlight and press Start.",
    val cameraError: String? = null
)

class ReceiverViewModel(
    private val receiveOpticalMessageUseCase: ReceiveOpticalMessageUseCase,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val recognizer = PatternRecognizer()
    private val recognizerLock = Any()
    private val morseEncoder = MorseEncoder()

    private val _uiState = MutableStateFlow(ReceiverUiState())
    val uiState: StateFlow<ReceiverUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null

    init {
        viewModelScope.launch {
            appPreferences.settingsFlow.collect { settings ->
                synchronized(recognizerLock) {
                    recognizer.setThresholdMode(settings.useAdaptiveThreshold)
                    recognizer.setUnitDurationMs(settings.unitDurationMs)
                }
                _uiState.update {
                    it.copy(
                        useAdaptiveThreshold = settings.useAdaptiveThreshold,
                        unitDurationMs = settings.unitDurationMs
                    )
                }
            }
        }
    }

    fun onBrightnessSample(luminance: Float, timestampMs: Long) {
        if (!_uiState.value.isScanning) return
        val result = synchronized(recognizerLock) {
            recognizer.processBrightnessSample(luminance, timestampMs)
        }
        _uiState.update { state ->
            val updatedBrightness = (state.brightnessHistory + result.filteredBrightness).takeLast(50)
            val updatedThresholds = (state.thresholdHistory + result.activeThreshold).takeLast(50)
            state.copy(
                recognition = result,
                brightnessHistory = updatedBrightness,
                thresholdHistory = updatedThresholds,
                statusMessage = if (result.isSosDetected) {
                    "EMERGENCY OPTICAL SOS DETECTED!"
                } else if (result.decodedText.isNotEmpty()) {
                    "Receiving optical signal..."
                } else {
                    "Monitoring ambient light & pulses..."
                }
            )
        }
    }

    fun startScanning() {
        simulationJob?.cancel()
        synchronized(recognizerLock) {
            recognizer.reset()
            recognizer.setThresholdMode(_uiState.value.useAdaptiveThreshold)
            recognizer.setUnitDurationMs(_uiState.value.unitDurationMs)
        }
        _uiState.update {
            it.copy(
                isScanning = true,
                recognition = RecognitionResult(useAdaptiveMode = it.useAdaptiveThreshold),
                brightnessHistory = emptyList(),
                thresholdHistory = emptyList(),
                cameraError = null,
                statusMessage = "Scanning for optical Morse pulses..."
            )
        }
    }

    fun stopAndSave() {
        simulationJob?.cancel()
        val finalResult = synchronized(recognizerLock) {
            recognizer.finalizeCurrentMessage()
        }
        _uiState.update {
            it.copy(
                isScanning = false,
                recognition = finalResult,
                statusMessage = if (finalResult.decodedText.isNotBlank()) {
                    "Decoded & saved: ${finalResult.decodedText}"
                } else {
                    "Scanning stopped."
                }
            )
        }
        if (finalResult.decodedText.isNotBlank()) {
            viewModelScope.launch {
                val storeHistory = appPreferences.settingsFlow.first().storeCommunicationHistory
                if (storeHistory) {
                    receiveOpticalMessageUseCase.saveResult(finalResult)
                }
            }
        }
    }

    fun clearDecodedBuffer() {
        synchronized(recognizerLock) {
            recognizer.reset()
        }
        _uiState.update {
            it.copy(
                recognition = RecognitionResult(useAdaptiveMode = it.useAdaptiveThreshold),
                brightnessHistory = emptyList(),
                thresholdHistory = emptyList(),
                statusMessage = "Buffer cleared."
            )
        }
    }

    fun toggleAdaptiveThreshold(useAdaptive: Boolean) {
        synchronized(recognizerLock) {
            recognizer.setThresholdMode(useAdaptive)
        }
        _uiState.update { it.copy(useAdaptiveThreshold = useAdaptive) }
        viewModelScope.launch {
            appPreferences.setUseAdaptiveThreshold(useAdaptive)
        }
    }

    fun onCameraError(message: String) {
        _uiState.update { it.copy(cameraError = message) }
    }

    /**
     * Built-in optical signal simulator so the receiver can be demonstrated and tested
     * directly inside Android Studio Emulator or on a single phone.
     */
    fun runDemoSimulation(sampleMessage: String = "SOS HELP") {
        simulationJob?.cancel()
        val unitMs = _uiState.value.unitDurationMs
        synchronized(recognizerLock) {
            recognizer.reset()
            recognizer.setThresholdMode(_uiState.value.useAdaptiveThreshold)
            recognizer.setUnitDurationMs(unitMs)
        }

        _uiState.update {
            it.copy(
                isScanning = true,
                brightnessHistory = emptyList(),
                thresholdHistory = emptyList(),
                statusMessage = "Running optical signal simulation ($sampleMessage)..."
            )
        }

        simulationJob = viewModelScope.launch(Dispatchers.Default) {
            val morse = morseEncoder.encode(sampleMessage)
            val pulses = morseEncoder.toPulses(morse, unitMs)
            val frameStepMs = 33L
            var simTime = 1000L

            // Initial ambient calibration frames
            repeat(15) {
                onBrightnessSample(52f + (it % 3) * 1.5f, simTime)
                simTime += frameStepMs
                delay(15L)
            }

            // Emit pulses over simulated varying ambient lighting
            pulses.forEach { pulse ->
                var elapsed = 0L
                while (elapsed < pulse.durationMs) {
                    val ambientDrift = 52f + ((simTime / 400L) % 10) * 1.5f
                    val brightness = if (pulse.isLightOn) ambientDrift + 125f else ambientDrift
                    onBrightnessSample(brightness, simTime)
                    simTime += frameStepMs
                    elapsed += frameStepMs
                    delay(12L)
                }
            }

            // Trailing dark frames to flush last symbol
            repeat(20) {
                onBrightnessSample(55f, simTime)
                simTime += frameStepMs
                delay(12L)
            }

            stopAndSave()
        }
    }
}
