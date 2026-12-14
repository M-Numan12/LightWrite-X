package com.lightwritex.app.data.models

data class EmergencyEvent(
    val id: Long = 0L,
    val eventType: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String
)
