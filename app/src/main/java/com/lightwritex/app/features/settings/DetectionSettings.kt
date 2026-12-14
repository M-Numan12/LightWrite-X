package com.lightwritex.app.features.settings

import com.lightwritex.app.core.constants.EmergencyConstants
import com.lightwritex.app.core.constants.MorseConstants

data class DetectionSettings(
    val sensitivity: Float = EmergencyConstants.DEFAULT_SENSITIVITY,
    val countdownSeconds: Int = EmergencyConstants.DEFAULT_COUNTDOWN_SECONDS,
    val autoSosEnabled: Boolean = true,
    val useAdaptiveThreshold: Boolean = true,
    val unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS
)
