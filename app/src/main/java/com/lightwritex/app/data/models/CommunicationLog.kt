package com.lightwritex.app.data.models

data class CommunicationLog(
    val id: Long = 0L,
    val signalType: String,
    val accuracy: Float,
    val duration: Long,
    val timestamp: Long = System.currentTimeMillis()
)
