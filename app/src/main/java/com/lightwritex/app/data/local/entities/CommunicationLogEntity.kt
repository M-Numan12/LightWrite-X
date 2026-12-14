package com.lightwritex.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "communication_logs")
data class CommunicationLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val signalType: String,
    val accuracy: Float,
    val duration: Long,
    val timestamp: Long = System.currentTimeMillis()
)
