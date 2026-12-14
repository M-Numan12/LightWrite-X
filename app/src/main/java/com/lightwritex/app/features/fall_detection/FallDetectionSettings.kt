package com.lightwritex.app.features.fall_detection

import com.lightwritex.app.core.constants.EmergencyConstants

data class FallDetectionSettings(
    val enabled: Boolean = false,
    val sensitivity: Float = EmergencyConstants.DEFAULT_SENSITIVITY,
    val countdownSeconds: Int = EmergencyConstants.DEFAULT_COUNTDOWN_SECONDS,
    val autoSosEnabled: Boolean = true
)
