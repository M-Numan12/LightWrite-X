package com.lightwritex.app.core.constants

object EmergencyConstants {
    const val DEFAULT_COUNTDOWN_SECONDS = 15
    const val MIN_COUNTDOWN_SECONDS = 5
    const val MAX_COUNTDOWN_SECONDS = 30

    /** Default impact sensitivity (0.0f = low sensitivity / requires stronger impact, 1.0f = high sensitivity). */
    const val DEFAULT_SENSITIVITY = 0.55f

    /** Acceleration thresholds in m/s^2 (1G ≈ 9.81 m/s^2) */
    const val FREE_FALL_THRESHOLD_MS2 = 3.5f
    const val HIGH_IMPACT_MIN_MS2 = 24.0f
    const val HIGH_IMPACT_MAX_MS2 = 42.0f
    const val GYRO_SPIKE_THRESHOLD_RADS = 4.5f
    const val STILLNESS_VARIANCE_THRESHOLD = 1.6f
    const val POST_IMPACT_WINDOW_MS = 2500L

    const val NOTIFICATION_CHANNEL_IMPACT_ID = "lightwritex_impact_monitor"
    const val NOTIFICATION_CHANNEL_EMERGENCY_ID = "lightwritex_emergency_alert"
    const val FOREGROUND_SERVICE_NOTIFICATION_ID = 1001
    const val EMERGENCY_ALERT_NOTIFICATION_ID = 1002
}
