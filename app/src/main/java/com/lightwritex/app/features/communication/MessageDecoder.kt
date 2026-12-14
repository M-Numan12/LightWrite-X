package com.lightwritex.app.features.communication

import com.lightwritex.app.features.morse.MorseDecoder

data class DecodedOpticalMessage(
    val rawMorse: String,
    val decodedText: String,
    val frame: ParsedOpticalFrame
)

class MessageDecoder(
    private val morseDecoder: MorseDecoder = MorseDecoder()
) {
    fun decodeFromMorse(morseCode: String): DecodedOpticalMessage {
        val text = morseDecoder.decode(morseCode)
        val frame = OpticalProtocol.parsePayload(text)
        return DecodedOpticalMessage(
            rawMorse = morseCode.trim(),
            decodedText = frame.payload,
            frame = frame
        )
    }
}
