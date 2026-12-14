package com.lightwritex.app.features.fall_detection

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coordinates phone impact detection state between the foreground service and Compose UI.
 */
class FallDetectionManager(private val context: Context) {
    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    private val _telemetry = MutableStateFlow(SensorTelemetry())
    val telemetry: StateFlow<SensorTelemetry> = _telemetry.asStateFlow()

    private val _impactEvents = MutableSharedFlow<ImpactAssessment>(extraBufferCapacity = 4)
    val impactEvents: SharedFlow<ImpactAssessment> = _impactEvents.asSharedFlow()

    fun startService(sensitivity: Float) {
        val intent = Intent(context, FallDetectionService::class.java).apply {
            action = FallDetectionService.ACTION_START
            putExtra(FallDetectionService.EXTRA_SENSITIVITY, sensitivity)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun stopService() {
        val intent = Intent(context, FallDetectionService::class.java).apply {
            action = FallDetectionService.ACTION_STOP
        }
        context.stopService(intent)
        _isMonitoring.value = false
    }

    fun updateSensitivity(sensitivity: Float) {
        if (!_isMonitoring.value) return
        val intent = Intent(context, FallDetectionService::class.java).apply {
            action = FallDetectionService.ACTION_UPDATE_SENSITIVITY
            putExtra(FallDetectionService.EXTRA_SENSITIVITY, sensitivity)
        }
        context.startService(intent)
    }

    internal fun setMonitoringState(running: Boolean) {
        _isMonitoring.value = running
    }

    internal fun publishTelemetry(telemetry: SensorTelemetry) {
        _telemetry.value = telemetry
    }

    fun publishImpactDetected(assessment: ImpactAssessment) {
        _impactEvents.tryEmit(assessment)
    }
}
