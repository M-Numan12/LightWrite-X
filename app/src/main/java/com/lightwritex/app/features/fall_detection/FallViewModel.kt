package com.lightwritex.app.features.fall_detection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.data.local.preferences.AppPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FallViewModel(
    private val fallDetectionManager: FallDetectionManager,
    private val appPreferences: AppPreferences
) : ViewModel() {

    val isMonitoring: StateFlow<Boolean> = fallDetectionManager.isMonitoring
    val telemetry: StateFlow<SensorTelemetry> = fallDetectionManager.telemetry
    val settings = appPreferences.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        com.lightwritex.app.data.local.preferences.UserSettings()
    )

    fun toggleMonitoring(enable: Boolean) {
        viewModelScope.launch {
            appPreferences.setImpactMonitoringEnabled(enable)
            if (enable) {
                val sens = appPreferences.settingsFlow.first().detectionSensitivity
                fallDetectionManager.startService(sens)
            } else {
                fallDetectionManager.stopService()
            }
        }
    }

    fun updateSensitivity(sensitivity: Float) {
        viewModelScope.launch {
            appPreferences.setDetectionSensitivity(sensitivity)
            fallDetectionManager.updateSensitivity(sensitivity)
        }
    }

    fun simulateSevereImpact() {
        fallDetectionManager.publishImpactDetected(
            ImpactAssessment(
                impactDetected = true,
                peakAccelerationMs2 = 34.8f,
                peakGyroRadS = 6.2f,
                postImpactStillnessConfirmed = true,
                reason = "Simulated severe phone impact for SOS countdown verification."
            )
        )
    }
}
