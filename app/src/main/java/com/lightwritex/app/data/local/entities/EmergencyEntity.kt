package com.lightwritex.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_events")
data class EmergencyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val eventType: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String
)
