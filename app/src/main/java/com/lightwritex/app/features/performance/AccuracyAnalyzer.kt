package com.lightwritex.app.features.performance

import com.lightwritex.app.data.models.CommunicationLog
import com.lightwritex.app.features.morse.MorseEncoder
import com.lightwritex.app.features.recognition.PatternRecognizer
import kotlin.math.max
import kotlin.math.min

data class BenchmarkScenarioResult(
    val scenarioName: String,
    val expectedText: String,
    val adaptiveDecoded: String,
    val adaptiveAccuracy: Float,
    val fixedDecoded: String,
    val fixedAccuracy: Float,
    val decodingTimeMs: Long
)

data class PerformanceSummary(
    val totalSessions: Int = 0,
    val adaptiveAverageAccuracy: Float = 0f,
    val fixedAverageAccuracy: Float = 0f,
    val averageDurationMs: Long = 0L
)

/**
 * Computes decoding accuracy (Levenshtein similarity) and runs controlled FYP experiments
 * comparing Fixed-Threshold vs Adaptive-Threshold optical signal recognition under varying
 * ambient lighting, noise, and attenuation scenarios.
 */
class AccuracyAnalyzer(
    private val morseEncoder: MorseEncoder = MorseEncoder()
) {
    fun summarizeLogs(logs: List<CommunicationLog>): PerformanceSummary {
        if (logs.isEmpty()) return PerformanceSummary()
        val adaptiveLogs = logs.filter { it.signalType.contains("ADAPTIVE", ignoreCase = true) }
        val fixedLogs = logs.filter { it.signalType.contains("FIXED", ignoreCase = true) }

        return PerformanceSummary(
            totalSessions = logs.size,
            adaptiveAverageAccuracy = if (adaptiveLogs.isEmpty()) 0f else adaptiveLogs.map { it.accuracy }.average().toFloat(),
            fixedAverageAccuracy = if (fixedLogs.isEmpty()) 0f else fixedLogs.map { it.accuracy }.average().toFloat(),
            averageDurationMs = logs.map { it.duration }.average().toLong()
        )
    }

    fun computeCharacterAccuracy(expected: String, actual: String): Float {
        val e = expected.trim().uppercase()
        val a = actual.trim().uppercase()
        if (e.isEmpty() && a.isEmpty()) return 100f
        if (e.isEmpty() || a.isEmpty()) return 0f

        val dist = levenshteinDistance(e, a)
        val maxLen = max(e.length, a.length)
        return ((1f - dist.toFloat() / maxLen.toFloat()) * 100f).coerceIn(0f, 100f)
    }

    fun runComparativeBenchmarks(unitMs: Long = 180L): List<BenchmarkScenarioResult> {
        val scenarios = listOf(
            Triple("Dim Indoor Ambient (Baseline 30, Signal +85)", 30f, 85f),
            Triple("Normal Room Light (Baseline 85, Signal +105)", 85f, 105f),
            Triple("Bright Daylight Drift (Baseline 165, Signal +75)", 165f, 75f),
            Triple("Long Distance Weak Beam (Baseline 45, Signal +48)", 45f, 48f)
        )
        val testPayload = "SOS LIGHT"
        return scenarios.map { (name, ambient, signalDelta) ->
            val adaptiveResult = simulateDecoding(
                payload = testPayload,
                ambient = ambient,
                signalDelta = signalDelta,
                useAdaptive = true,
                unitMs = unitMs
            )
            val fixedResult = simulateDecoding(
                payload = testPayload,
                ambient = ambient,
                signalDelta = signalDelta,
                useAdaptive = false,
                unitMs = unitMs
            )
            BenchmarkScenarioResult(
                scenarioName = name,
                expectedText = testPayload,
                adaptiveDecoded = adaptiveResult.first,
                adaptiveAccuracy = computeCharacterAccuracy(testPayload, adaptiveResult.first),
                fixedDecoded = fixedResult.first,
                fixedAccuracy = computeCharacterAccuracy(testPayload, fixedResult.first),
                decodingTimeMs = adaptiveResult.second
            )
        }
    }

    private fun simulateDecoding(
        payload: String,
        ambient: Float,
        signalDelta: Float,
        useAdaptive: Boolean,
        unitMs: Long
    ): Pair<String, Long> {
        val recognizer = PatternRecognizer(unitDurationMs = unitMs)
        recognizer.setThresholdMode(useAdaptive)

        val morse = morseEncoder.encode(payload)
        val pulses = morseEncoder.toPulses(morse, unitMs)
        val frameStep = 25L
        var ts = 0L

        // Pre-calibration ambient frames with deterministic camera noise spikes
        repeat(20) { i ->
            val noise = if (i % 7 == 0) 6f else ((i % 3) - 1) * 2f
            recognizer.processBrightnessSample((ambient + noise).coerceIn(0f, 255f), ts)
            ts += frameStep
        }

        pulses.forEachIndexed { pulseIdx, pulse ->
            var elapsed = 0L
            while (elapsed < pulse.durationMs) {
                val drift = ((pulseIdx % 5) - 2) * 1.5f
                val spike = if (elapsed == frameStep * 2) 14f else 0f // single-frame sensor spike
                val raw = if (pulse.isLightOn) {
                    ambient + drift + signalDelta
                } else {
                    ambient + drift + spike
                }
                recognizer.processBrightnessSample(raw.coerceIn(0f, 255f), ts)
                ts += frameStep
                elapsed += frameStep
            }
        }

        // Trailing dark frames
        repeat(25) {
            recognizer.processBrightnessSample(ambient, ts)
            ts += frameStep
        }

        val finalRes = recognizer.finalizeCurrentMessage()
        return finalRes.decodedText to finalRes.decodingDurationMs
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }
}
