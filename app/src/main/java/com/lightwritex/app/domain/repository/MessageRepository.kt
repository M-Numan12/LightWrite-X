package com.lightwritex.app.domain.repository

import com.lightwritex.app.data.models.CommunicationLog
import com.lightwritex.app.data.models.Message
import com.lightwritex.app.data.models.MessageType
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun observeMessages(): Flow<List<Message>>
    fun observeMessagesByType(type: MessageType): Flow<List<Message>>
    suspend fun saveMessage(message: Message): Long
    suspend fun deleteMessage(id: Long)
    suspend fun clearAllMessages()

    fun observeCommunicationLogs(): Flow<List<CommunicationLog>>
    suspend fun saveCommunicationLog(log: CommunicationLog): Long
    suspend fun clearAllLogs()
}
