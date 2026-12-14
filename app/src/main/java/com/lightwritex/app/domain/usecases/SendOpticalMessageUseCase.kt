package com.lightwritex.app.domain.usecases

import com.lightwritex.app.core.constants.MorseConstants
import com.lightwritex.app.features.communication.CommunicationManager
import com.lightwritex.app.features.communication.EncodedOpticalMessage
import com.lightwritex.app.features.morse.OpticalPulse
import com.lightwritex.app.features.sender.FlashlightController

class SendOpticalMessageUseCase(
    private val flashlightController: FlashlightController,
    private val communicationManager: CommunicationManager
) {
    fun prepare(
        text: String,
        unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS,
        includeChecksum: Boolean = false
    ): EncodedOpticalMessage {
        return communicationManager.prepareOutgoing(text, unitDurationMs, includeChecksum)
    }

    suspend fun transmit(
        encoded: EncodedOpticalMessage,
        isSos: Boolean = false,
        saveToHistory: Boolean = true,
        onProgress: (index: Int, total: Int, pulse: OpticalPulse) -> Unit
    ) {
        val startMs = System.currentTimeMillis()
        flashlightController.transmitPulses(encoded.pulses, onProgress)
        val elapsedMs = (System.currentTimeMillis() - startMs).coerceAtLeast(encoded.estimatedDurationMs)
        if (saveToHistory) {
            communicationManager.recordSentMessage(
                text = encoded.originalText,
                morse = encoded.morseCode,
                durationMs = elapsedMs,
                isSos = isSos
            )
        }
    }

    fun stop() {
        flashlightController.turnOff()
    }
}
