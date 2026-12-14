package com.lightwritex.app.features.communication

import com.lightwritex.app.core.constants.MorseConstants
import com.lightwritex.app.features.morse.MorseEncoder
import com.lightwritex.app.features.morse.OpticalPulse

data class EncodedOpticalMessage(
    val originalText: String,
    val framedText: String,
    val morseCode: String,
    val pulses: List<OpticalPulse>,
    val estimatedDurationMs: Long
)

class MessageEncoder(
    private val morseEncoder: MorseEncoder = MorseEncoder()
) {
    fun encodeForTransmission(
        text: String,
        unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS,
        includeChecksum: Boolean = false
    ): EncodedOpticalMessage {
        val framed = OpticalProtocol.buildFramedPayload(text, includeChecksum)
        val morse = morseEncoder.encode(framed)
        val pulses = morseEncoder.toPulses(morse, unitDurationMs)
        val totalDuration = pulses.sumOf { it.durationMs }
        return EncodedOpticalMessage(
            originalText = text.trim(),
            framedText = framed,
            morseCode = morse,
            pulses = pulses,
            estimatedDurationMs = totalDuration
        )
    }
}
