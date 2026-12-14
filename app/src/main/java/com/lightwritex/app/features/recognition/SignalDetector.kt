package com.lightwritex.app.features.recognition

data class DetectedInterval(
    val isLightOn: Boolean,
    val durationMs: Long,
    val startTimestampMs: Long,
    val endTimestampMs: Long
)

/**
 * Tracks binary ON/OFF light state transitions over time and emits debounced pulse intervals.
 */
class SignalDetector(
    private val minValidPulseMs: Long = 55L
) {
    private var lastState: Boolean? = null
    private var stateStartMs: Long = 0L

    fun onStateSample(isLightOn: Boolean, timestampMs: Long): DetectedInterval? {
        val previous = lastState
        if (previous == null) {
            lastState = isLightOn
            stateStartMs = timestampMs
            return null
        }

        if (isLightOn != previous) {
            val duration = (timestampMs - stateStartMs).coerceAtLeast(0L)
            lastState = isLightOn
            val intervalStart = stateStartMs
            stateStartMs = timestampMs

            if (duration >= minValidPulseMs) {
                return DetectedInterval(
                    isLightOn = previous,
                    durationMs = duration,
                    startTimestampMs = intervalStart,
                    endTimestampMs = timestampMs
                )
            }
        }
        return null
    }

    fun currentIdleDurationMs(nowMs: Long): Long {
        if (lastState != false || stateStartMs == 0L) return 0L
        return (nowMs - stateStartMs).coerceAtLeast(0L)
    }

    fun reset() {
        lastState = null
        stateStartMs = 0L
    }
}
