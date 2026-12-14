package com.lightwritex.app.domain.usecases

import com.lightwritex.app.features.fall_detection.ImpactAssessment
import com.lightwritex.app.features.fall_detection.ImpactDetector

class DetectImpactUseCase(
    private val impactDetector: ImpactDetector = ImpactDetector()
) {
    fun updateSensitivity(sensitivity: Float) {
        impactDetector.sensitivity = sensitivity
    }

    fun onGyroscope(gx: Float, gy: Float, gz: Float) {
        impactDetector.onGyroscopeSample(gx, gy, gz)
    }

    fun onAccelerometer(ax: Float, ay: Float, az: Float, timestampMs: Long): ImpactAssessment {
        return impactDetector.onAccelerometerSample(ax, ay, az, timestampMs)
    }

    fun reset() = impactDetector.reset()
}
