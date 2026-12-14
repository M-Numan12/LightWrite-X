package com.lightwritex.app

import com.lightwritex.app.features.fall_detection.ImpactDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImpactDetectorTest {

    @Test
    fun normalGravityDoesNotTriggerImpact() {
        val detector = ImpactDetector(sensitivity = 0.6f)
        var triggered = false
        for (t in 0L..4000L step 100L) {
            val res = detector.onAccelerometerSample(0f, 9.81f, 0f, t)
            if (res.impactDetected) triggered = true
        }
        assertFalse(triggered)
    }

    @Test
    fun freeFallPlusSevereImpactAndStillnessTriggersAlert() {
        val detector = ImpactDetector(sensitivity = 0.6f)
        // Free-fall phase
        detector.onAccelerometerSample(0.2f, 0.5f, 0.3f, 1000L)
        // Rotational spike
        detector.onGyroscopeSample(5.5f, 2.0f, 1.5f)
        // Hard impact spike (~36 m/s^2)
        val candidate = detector.onAccelerometerSample(20f, 25f, 16f, 1250L)
        assertFalse(candidate.impactDetected)

        // Post-impact stillness (~1G lying flat) for 2.6 seconds
        var detected = false
        for (t in 1700L..4000L step 150L) {
            val res = detector.onAccelerometerSample(0.1f, 9.8f, 0.1f, t)
            if (res.impactDetected) {
                detected = true
                break
            }
        }
        assertTrue("Expected severe impact + stillness to trigger SOS countdown", detected)
    }
}
