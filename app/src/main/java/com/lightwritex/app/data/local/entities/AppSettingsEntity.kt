package com.lightwritex.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lightwritex.app.core.constants.EmergencyConstants

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val detectionSensitivity: Float = EmergencyConstants.DEFAULT_SENSITIVITY,
    val countdownDuration: Int = EmergencyConstants.DEFAULT_COUNTDOWN_SECONDS,
    val autoSOS: Boolean = true
)
