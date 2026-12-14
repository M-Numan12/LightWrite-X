package com.lightwritex.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val messageText: String,
    val morseCode: String,
    val type: String,
    val timestamp: Long = System.currentTimeMillis()
)
