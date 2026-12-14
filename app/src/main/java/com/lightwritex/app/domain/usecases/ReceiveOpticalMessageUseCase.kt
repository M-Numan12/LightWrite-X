package com.lightwritex.app.domain.usecases

import com.lightwritex.app.features.communication.CommunicationManager
import com.lightwritex.app.features.recognition.RecognitionResult

class ReceiveOpticalMessageUseCase(
    private val communicationManager: CommunicationManager
) {
    suspend fun saveResult(result: RecognitionResult) {
        if (result.decodedText.isBlank()) return
        val modeLabel = if (result.useAdaptiveMode) "ADAPTIVE_RX" else "FIXED_RX"
        communicationManager.recordReceivedMessage(
            text = result.decodedText,
            morse = result.rawMorseBuffer,
            accuracyPercent = result.confidencePercent,
            durationMs = result.decodingDurationMs,
            signalMode = modeLabel
        )
    }
}
