package com.lightwritex.app.data.models

enum class MessageType {
    SENT,
    RECEIVED,
    MORSE_CONVERTED,
    OPTICAL_SOS
}

data class Message(
    val id: Long = 0L,
    val messageText: String,
    val morseCode: String,
    val type: MessageType,
    val timestamp: Long = System.currentTimeMillis()
)
