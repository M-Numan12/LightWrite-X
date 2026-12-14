package com.lightwritex.app.features.recognition

import kotlin.math.max

enum class ThresholdMode {
    ADAPTIVE,
    FIXED
}

data class ThresholdEvaluation(
    val isSignalHigh: Boolean,
    val threshold: Float,
    val ambientBaseline: Float,
    val peakEstimate: Float
)

/**
 * Estimates ambient background brightness continuously and computes an adaptive threshold
 * with hysteresis to distinguish flashlight pulses from ambient light variations.
 * Also supports a FIXED threshold mode for FYP comparative evaluation.
 */
class AdaptiveThreshold(
    private val fixedThresholdValue: Float = 145f,
    private val minSignalMargin: Float = 22f,
    private val hysteresisRatio: Float = 0.12f
) {
    var mode: ThresholdMode = ThresholdMode.ADAPTIVE

    private val recentWindow = ArrayDeque<Float>(60)
    private var ambientBaseline: Float = 60f
    private var peakEstimate: Float = 120f
    private var initialized = false
    private var currentStateHigh = false

    fun evaluate(filteredLuminance: Float): ThresholdEvaluation {
        if (!initialized) {
            ambientBaseline = filteredLuminance
            peakEstimate = filteredLuminance + minSignalMargin * 1.5f
            initialized = true
        }

        if (recentWindow.size >= 60) {
            recentWindow.removeFirst()
        }
        recentWindow.addLast(filteredLuminance)

        // Estimate ambient background from the lower quartile of recent frames
        val sorted = recentWindow.sorted()
        val p25Index = (sorted.size * 0.25f).toInt().coerceIn(0, sorted.lastIndex)
        val p95Index = (sorted.size * 0.95f).toInt().coerceIn(0, sorted.lastIndex)
        val windowAmbient = sorted[p25Index]
        val windowPeak = sorted[p95Index]

        // Smooth ambient adaptation (faster when getting darker, steady when brighter)
        ambientBaseline = ambientBaseline * 0.85f + windowAmbient * 0.15f

        // Track signal peak with gentle decay so distance changes adapt
        peakEstimate = if (windowPeak > peakEstimate) {
            peakEstimate * 0.6f + windowPeak * 0.4f
        } else {
            max(ambientBaseline + minSignalMargin * 1.4f, peakEstimate * 0.985f + windowPeak * 0.015f)
        }

        val threshold = when (mode) {
            ThresholdMode.FIXED -> fixedThresholdValue
            ThresholdMode.ADAPTIVE -> {
                val dynamicRange = max(minSignalMargin, peakEstimate - ambientBaseline)
                (ambientBaseline + max(minSignalMargin * 0.85f, dynamicRange * 0.48f))
                    .coerceIn(20f, 248f)
            }
        }

        val hysteresis = max(4f, (peakEstimate - ambientBaseline) * hysteresisRatio)
        currentStateHigh = if (currentStateHigh) {
            filteredLuminance >= (threshold - hysteresis)
        } else {
            filteredLuminance >= (threshold + hysteresis * 0.5f)
        }

        return ThresholdEvaluation(
            isSignalHigh = currentStateHigh,
            threshold = threshold,
            ambientBaseline = ambientBaseline,
            peakEstimate = peakEstimate
        )
    }

    fun reset() {
        recentWindow.clear()
        ambientBaseline = 60f
        peakEstimate = 120f
        initialized = false
        currentStateHigh = false
    }
}
