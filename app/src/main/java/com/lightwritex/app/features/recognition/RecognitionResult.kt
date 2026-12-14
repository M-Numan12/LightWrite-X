package com.lightwritex.app.features.recognition

data class RecognitionResult(
    val currentBrightness: Float = 0f,
    val filteredBrightness: Float = 0f,
    val ambientBaseline: Float = 0f,
    val activeThreshold: Float = 140f,
    val isLightDetected: Boolean = false,
    val rawMorseBuffer: String = "",
    val currentSymbolBuffer: String = "",
    val decodedText: String = "",
    val isSosDetected: Boolean = false,
    val confidencePercent: Float = 0f,
    val decodingDurationMs: Long = 0L,
    val useAdaptiveMode: Boolean = true,
    val validSymbolsCount: Int = 0,
    val totalSymbolsCount: Int = 0
)
