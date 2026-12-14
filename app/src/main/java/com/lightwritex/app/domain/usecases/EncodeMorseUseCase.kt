package com.lightwritex.app.domain.usecases

import com.lightwritex.app.features.morse.MorseEncoder

class EncodeMorseUseCase(
    private val morseEncoder: MorseEncoder = MorseEncoder()
) {
    operator fun invoke(text: String): String = morseEncoder.encode(text)
}
