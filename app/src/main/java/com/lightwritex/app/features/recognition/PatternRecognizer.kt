package com.lightwritex.app.features.recognition

import com.lightwritex.app.core.constants.MorseConstants
import com.lightwritex.app.features.communication.MessageDecoder
import com.lightwritex.app.features.morse.MorseAlphabet

/**
 * End-to-end adaptive optical pattern recognizer combining filtering, adaptive/fixed thresholding,
 * edge detection, Morse timing classification, and message decoding.
 */
class PatternRecognizer(
    unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS,
    private val messageDecoder: MessageDecoder = MessageDecoder()
) {
    private val noiseFilter = NoiseFilter(windowSize = 3)
    private val adaptiveThreshold = AdaptiveThreshold()
    private val signalDetector = SignalDetector(minValidPulseMs = (unitDurationMs * 0.30).toLong().coerceAtLeast(35L))
    private val signalProcessor = SignalProcessor(unitDurationMs = unitDurationMs)

    fun setThresholdMode(useAdaptive: Boolean) {
        adaptiveThreshold.mode = if (useAdaptive) ThresholdMode.ADAPTIVE else ThresholdMode.FIXED
    }

    fun setUnitDurationMs(unitMs: Long) {
        signalProcessor.unitDurationMs = unitMs.coerceIn(MorseConstants.MIN_UNIT_MS, MorseConstants.MAX_UNIT_MS)
    }

    fun processBrightnessSample(rawLuminance: Float, timestampMs: Long): RecognitionResult {
        val filtered = noiseFilter.filter(rawLuminance)
        val evaluation = adaptiveThreshold.evaluate(filtered)

        val interval = signalDetector.onStateSample(evaluation.isSignalHigh, timestampMs)
        if (interval != null) {
            signalProcessor.processInterval(interval)
        } else if (!evaluation.isSignalHigh) {
            val idleMs = signalDetector.currentIdleDurationMs(timestampMs)
            signalProcessor.flushIfIdle(idleMs)
        }

        return buildResult(
            rawLuminance = rawLuminance,
            filteredLuminance = filtered,
            evaluation = evaluation
        )
    }

    fun finalizeCurrentMessage(): RecognitionResult {
        signalProcessor.forceFlush()
        return buildResult(
            rawLuminance = 0f,
            filteredLuminance = 0f,
            evaluation = ThresholdEvaluation(false, 0f, 0f, 0f)
        )
    }

    private fun buildResult(
        rawLuminance: Float,
        filteredLuminance: Float,
        evaluation: ThresholdEvaluation
    ): RecognitionResult {
        val completedMorse = signalProcessor.getCompletedMorseSequence()
        val fullMorse = signalProcessor.getFullMorseSequence()
        val decoded = if (completedMorse.isNotEmpty()) {
            messageDecoder.decodeFromMorse(completedMorse)
        } else {
            null
        }

        val tokens = completedMorse.split(" ").filter { it.isNotBlank() && it != "/" }
        val validCount = tokens.count { MorseAlphabet.morseToChar.containsKey(it) }
        val confidence = if (tokens.isEmpty()) {
            0f
        } else {
            (validCount.toFloat() / tokens.size.toFloat()) * 100f
        }

        return RecognitionResult(
            currentBrightness = rawLuminance,
            filteredBrightness = filteredLuminance,
            ambientBaseline = evaluation.ambientBaseline,
            activeThreshold = evaluation.threshold,
            isLightDetected = evaluation.isSignalHigh,
            rawMorseBuffer = fullMorse,
            currentSymbolBuffer = signalProcessor.getCurrentSymbolBuffer(),
            decodedText = decoded?.decodedText ?: "",
            isSosDetected = decoded?.frame?.isSos == true,
            confidencePercent = confidence,
            decodingDurationMs = signalProcessor.getDecodingDurationMs(),
            useAdaptiveMode = adaptiveThreshold.mode == ThresholdMode.ADAPTIVE,
            validSymbolsCount = validCount,
            totalSymbolsCount = tokens.size
        )
    }

    fun reset() {
        noiseFilter.reset()
        adaptiveThreshold.reset()
        signalDetector.reset()
        signalProcessor.reset()
    }
}
