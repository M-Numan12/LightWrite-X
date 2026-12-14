package com.lightwritex.app.features.recognition

import com.lightwritex.app.core.constants.MorseConstants

/**
 * Classifies ON/OFF pulse durations into Morse dots, dashes, character gaps, and word gaps.
 */
class SignalProcessor(
    var unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS
) {
    private val completedTokens = mutableListOf<String>()
    private val currentSymbol = StringBuilder()
    private var firstPulseTimeMs: Long? = null
    private var lastActivityTimeMs: Long? = null

    fun processInterval(interval: DetectedInterval) {
        if (firstPulseTimeMs == null && interval.isLightOn) {
            firstPulseTimeMs = interval.startTimestampMs
        }
        lastActivityTimeMs = interval.endTimestampMs

        val dotDashBoundary = (unitDurationMs * 2.0).toLong()
        val charGapBoundary = (unitDurationMs * 2.1).toLong()
        val wordGapBoundary = (unitDurationMs * 5.2).toLong()

        if (interval.isLightOn) {
            if (interval.durationMs < dotDashBoundary) {
                currentSymbol.append(MorseConstants.DOT_CHAR)
            } else {
                currentSymbol.append(MorseConstants.DASH_CHAR)
            }
        } else {
            if (currentSymbol.isNotEmpty()) {
                when {
                    interval.durationMs >= wordGapBoundary -> {
                        completedTokens.add(currentSymbol.toString())
                        currentSymbol.clear()
                        if (completedTokens.lastOrNull() != MorseConstants.WORD_SEPARATOR) {
                            completedTokens.add(MorseConstants.WORD_SEPARATOR)
                        }
                    }
                    interval.durationMs >= charGapBoundary -> {
                        completedTokens.add(currentSymbol.toString())
                        currentSymbol.clear()
                    }
                }
            }
        }
    }

    /**
     * Flushes any trailing Morse symbol if the signal has been dark longer than an inter-character gap.
     */
    fun flushIfIdle(idleDurationMs: Long): Boolean {
        val flushThreshold = (unitDurationMs * 2.6).toLong()
        if (currentSymbol.isNotEmpty() && idleDurationMs >= flushThreshold) {
            completedTokens.add(currentSymbol.toString())
            currentSymbol.clear()
            return true
        }
        return false
    }

    fun forceFlush() {
        if (currentSymbol.isNotEmpty()) {
            completedTokens.add(currentSymbol.toString())
            currentSymbol.clear()
        }
    }

    fun getCurrentSymbolBuffer(): String = currentSymbol.toString()

    fun getFullMorseSequence(): String {
        val all = buildList {
            addAll(completedTokens)
            if (currentSymbol.isNotEmpty()) add(currentSymbol.toString())
        }
        return all.joinToString(" ").trim()
    }

    fun getCompletedMorseSequence(): String {
        return completedTokens.joinToString(" ").trim()
    }

    fun getDecodingDurationMs(): Long {
        val start = firstPulseTimeMs ?: return 0L
        val end = lastActivityTimeMs ?: return 0L
        return (end - start).coerceAtLeast(0L)
    }

    fun reset() {
        completedTokens.clear()
        currentSymbol.clear()
        firstPulseTimeMs = null
        lastActivityTimeMs = null
    }
}
