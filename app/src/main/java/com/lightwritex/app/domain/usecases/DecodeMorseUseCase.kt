package com.lightwritex.app.domain.usecases

import com.lightwritex.app.features.morse.MorseDecoder

class DecodeMorseUseCase(
    private val morseDecoder: MorseDecoder = MorseDecoder()
) {
    operator fun invoke(morse: String): String = morseDecoder.decode(morse)
}
