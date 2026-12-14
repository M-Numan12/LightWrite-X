package com.lightwritex.app.features.morse

import com.lightwritex.app.core.constants.MorseConstants

data class OpticalPulse(
    val isLightOn: Boolean,
    val durationMs: Long,
    val symbolLabel: String
)

class MorseEncoder {
    fun encode(text: String): String {
        val cleaned = text.trim().uppercase()
        if (cleaned.isEmpty()) return ""
        val words = cleaned.split(Regex("\\s+"))
        return words.mapNotNull { word ->
            val encodedChars = word.mapNotNull { ch -> MorseAlphabet.charToMorse[ch] }
            if (encodedChars.isEmpty()) null else encodedChars.joinToString(MorseConstants.CHAR_SEPARATOR)
        }.joinToString(" ${MorseConstants.WORD_SEPARATOR} ")
    }

    fun toPulses(morseCode: String, unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS): List<OpticalPulse> {
        val pulses = mutableListOf<OpticalPulse>()
        val trimmed = morseCode.trim()
        if (trimmed.isEmpty()) return pulses

        val words = trimmed.split(Regex("\\s*/\\s*"))
        words.forEachIndexed { wordIndex, word ->
            val characters = word.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            characters.forEachIndexed { charIndex, code ->
                code.forEachIndexed { symbolIndex, symbol ->
                    when (symbol) {
                        MorseConstants.DOT_CHAR -> {
                            pulses.add(OpticalPulse(true, unitDurationMs * MorseConstants.DOT_UNITS, "."))
                        }
                        MorseConstants.DASH_CHAR -> {
                            pulses.add(OpticalPulse(true, unitDurationMs * MorseConstants.DASH_UNITS, "-"))
                        }
                    }
                    if (symbolIndex < code.lastIndex) {
                        pulses.add(
                            OpticalPulse(
                                false,
                                unitDurationMs * MorseConstants.INTRA_CHAR_GAP_UNITS,
                                "gap"
                            )
                        )
                    }
                }
                if (charIndex < characters.lastIndex) {
                    pulses.add(
                        OpticalPulse(
                            false,
                            unitDurationMs * MorseConstants.INTER_CHAR_GAP_UNITS,
                            "char_gap"
                        )
                    )
                }
            }
            if (wordIndex < words.lastIndex) {
                pulses.add(
                    OpticalPulse(
                        false,
                        unitDurationMs * MorseConstants.WORD_GAP_UNITS,
                        "word_gap"
                    )
                )
            }
        }
        return pulses
    }
}
