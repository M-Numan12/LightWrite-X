package com.lightwritex.app.features.fall_detection

import com.lightwritex.app.core.constants.EmergencyConstants
import kotlin.math.abs
import kotlin.math.sqrt

data class ImpactAssessment(
    val impactDetected: Boolean,
    val peakAccelerationMs2: Float,
    val peakGyroRadS: Float,
    val postImpactStillnessConfirmed: Boolean,
    val reason: String
)

/**
 * Evaluates 3-axis accelerometer and gyroscope readings for possible severe phone impacts
 * and post-impact stillness. Note: detects phone impact/movement, not the user's body directly.
 */
class ImpactDetector(
    var sensitivity: Float = EmergencyConstants.DEFAULT_SENSITIVITY
) {
    private var lastFreeFallTimeMs: Long = 0L
    private var candidateImpactTimeMs: Long = 0L
    private var candidatePeakAccel: Float = 0f
    private var candidatePeakGyro: Float = 0f
    private var latestGyroMagnitude: Float = 0f
    private val postImpactAccelSamples = mutableListOf<Float>()

    /**
     * Higher sensitivity lowers the impact trigger threshold within [HIGH_IMPACT_MIN_MS2, HIGH_IMPACT_MAX_MS2].
     */
    fun currentImpactThresholdMs2(): Float {
        val clamped = sensitivity.coerceIn(0.1f, 1.0f)
        return EmergencyConstants.HIGH_IMPACT_MAX_MS2 -
            (clamped * (EmergencyConstants.HIGH_IMPACT_MAX_MS2 - EmergencyConstants.HIGH_IMPACT_MIN_MS2))
    }

    fun onGyroscopeSample(gx: Float, gy: Float, gz: Float) {
        latestGyroMagnitude = sqrt(gx * gx + gy * gy + gz * gz)
        if (candidateImpactTimeMs > 0L && latestGyroMagnitude > candidatePeakGyro) {
            candidatePeakGyro = latestGyroMagnitude
        }
    }

    fun onAccelerometerSample(
        ax: Float,
        ay: Float,
        az: Float,
        timestampMs: Long = System.currentTimeMillis()
    ): ImpactAssessment {
        val magnitude = sqrt(ax * ax + ay * ay + az * az)
        val threshold = currentImpactThresholdMs2()

        // Step 1: Detect possible free-fall dip
        if (magnitude < EmergencyConstants.FREE_FALL_THRESHOLD_MS2) {
            lastFreeFallTimeMs = timestampMs
        }

        // Step 2: Detect severe impact spike
        if (candidateImpactTimeMs == 0L && magnitude >= threshold) {
            val hadRecentFreeFall = (timestampMs - lastFreeFallTimeMs) in 0L..1200L
            val hasRotationSpike = latestGyroMagnitude >= EmergencyConstants.GYRO_SPIKE_THRESHOLD_RADS

            if (hadRecentFreeFall || hasRotationSpike || magnitude >= threshold + 6.0f) {
                candidateImpactTimeMs = timestampMs
                candidatePeakAccel = magnitude
                candidatePeakGyro = latestGyroMagnitude
                postImpactAccelSamples.clear()
                return ImpactAssessment(
                    impactDetected = false,
                    peakAccelerationMs2 = magnitude,
                    peakGyroRadS = latestGyroMagnitude,
                    postImpactStillnessConfirmed = false,
                    reason = "Severe impact candidate detected; verifying post-impact stillness..."
                )
            }
        }

        // Step 3: Evaluate post-impact stillness window
        if (candidateImpactTimeMs > 0L) {
            if (magnitude > candidatePeakAccel) {
                candidatePeakAccel = magnitude
            }
            val elapsed = timestampMs - candidateImpactTimeMs
            if (elapsed >= 400L) {
                postImpactAccelSamples.add(magnitude)
            }

            if (elapsed >= EmergencyConstants.POST_IMPACT_WINDOW_MS) {
                val stillness = evaluateStillness(postImpactAccelSamples)
                val peakA = candidatePeakAccel
                val peakG = candidatePeakGyro
                resetCandidate()

                return if (stillness || peakA >= threshold + 10.0f) {
                    ImpactAssessment(
                        impactDetected = true,
                        peakAccelerationMs2 = peakA,
                        peakGyroRadS = peakG,
                        postImpactStillnessConfirmed = stillness,
                        reason = if (stillness) {
                            "Severe phone impact followed by post-impact inactivity detected."
                        } else {
                            "Extreme phone impact spike detected."
                        }
                    )
                } else {
                    ImpactAssessment(
                        impactDetected = false,
                        peakAccelerationMs2 = peakA,
                        peakGyroRadS = peakG,
                        postImpactStillnessConfirmed = false,
                        reason = "Normal movement resumed after shock; alert suppressed."
                    )
                }
            }
        }

        return ImpactAssessment(
            impactDetected = false,
            peakAccelerationMs2 = magnitude,
            peakGyroRadS = latestGyroMagnitude,
            postImpactStillnessConfirmed = false,
            reason = "Monitoring sensors"
        )
    }

    private fun evaluateStillness(samples: List<Float>): Boolean {
        if (samples.size < 3) return true
        val mean = samples.average().toFloat()
        val avgDeviation = samples.map { abs(it - mean) }.average().toFloat()
        return avgDeviation <= EmergencyConstants.STILLNESS_VARIANCE_THRESHOLD
    }

    private fun resetCandidate() {
        candidateImpactTimeMs = 0L
        candidatePeakAccel = 0f
        candidatePeakGyro = 0f
        postImpactAccelSamples.clear()
    }

    fun reset() {
        lastFreeFallTimeMs = 0L
        latestGyroMagnitude = 0f
        resetCandidate()
    }
}
