package com.lightwritex.app

import com.lightwritex.app.features.performance.AccuracyAnalyzer
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveThresholdAndRecognitionTest {

    @Test
    fun adaptiveThresholdOutperformsFixedAcrossVaryingAmbientLighting() {
        val analyzer = AccuracyAnalyzer()
        val results = analyzer.runComparativeBenchmarks(unitMs = 180L)

        assertTrue("Expected 4 benchmark scenarios", results.size == 4)

        val adaptiveAvg = results.map { it.adaptiveAccuracy }.average()
        val fixedAvg = results.map { it.fixedAccuracy }.average()

        assertTrue(
            "Adaptive accuracy ($adaptiveAvg%) should be >= 85% and >= Fixed ($fixedAvg%)",
            adaptiveAvg >= 85.0 && adaptiveAvg >= fixedAvg
        )
    }

    @Test
    fun levenshteinAccuracyComputesExactAndPartialMatches() {
        val analyzer = AccuracyAnalyzer()
        assertTrue(analyzer.computeCharacterAccuracy("SOS", "SOS") == 100f)
        assertTrue(analyzer.computeCharacterAccuracy("SOS", "") == 0f)
        val partial = analyzer.computeCharacterAccuracy("HELLO", "HELLA")
        assertTrue(partial in 75f..85f)
    }
}
