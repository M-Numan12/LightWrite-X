package com.lightwritex.app.features.morse

class MorseDecoder {
    fun decode(morseCode: String): String {
        val trimmed = morseCode.trim()
        if (trimmed.isEmpty()) return ""

        val words = trimmed.split(Regex("\\s*/\\s*"))
        return words.map { word ->
            word.trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .map { token -> MorseAlphabet.morseToChar[token] ?: '?' }
                .joinToString("")
        }.filter { it.isNotEmpty() }.joinToString(" ")
    }

    fun decodeSymbol(symbol: String): Char? = MorseAlphabet.morseToChar[symbol.trim()]
}
