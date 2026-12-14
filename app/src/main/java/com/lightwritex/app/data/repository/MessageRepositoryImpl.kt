package com.lightwritex.app.data.repository

import com.lightwritex.app.data.local.database.CommunicationLogDao
import com.lightwritex.app.data.local.database.MessageDao
import com.lightwritex.app.data.local.entities.CommunicationLogEntity
import com.lightwritex.app.data.local.entities.MessageEntity
import com.lightwritex.app.data.models.CommunicationLog
import com.lightwritex.app.data.models.Message
import com.lightwritex.app.data.models.MessageType
import com.lightwritex.app.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MessageRepositoryImpl(
    private val messageDao: MessageDao,
    private val communicationLogDao: CommunicationLogDao
) : MessageRepository {

    override fun observeMessages(): Flow<List<Message>> {
        return messageDao.observeAllMessages().map { list -> list.map { it.toDomain() } }
    }

    override fun observeMessagesByType(type: MessageType): Flow<List<Message>> {
        return messageDao.observeMessagesByType(type.name).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveMessage(message: Message): Long {
        return messageDao.insertMessage(message.toEntity())
    }

    override suspend fun deleteMessage(id: Long) {
        messageDao.deleteById(id)
    }

    override suspend fun clearAllMessages() {
        messageDao.clearAll()
    }

    override fun observeCommunicationLogs(): Flow<List<CommunicationLog>> {
        return communicationLogDao.observeAllLogs().map { list ->
            list.map {
                CommunicationLog(
                    id = it.id,
                    signalType = it.signalType,
                    accuracy = it.accuracy,
                    duration = it.duration,
                    timestamp = it.timestamp
                )
            }
        }
    }

    override suspend fun saveCommunicationLog(log: CommunicationLog): Long {
        return communicationLogDao.insertLog(
            CommunicationLogEntity(
                id = log.id,
                signalType = log.signalType,
                accuracy = log.accuracy,
                duration = log.duration,
                timestamp = log.timestamp
            )
        )
    }

    override suspend fun clearAllLogs() {
        communicationLogDao.clearAll()
    }

    private fun MessageEntity.toDomain(): Message {
        val parsedType = runCatching { MessageType.valueOf(type) }.getOrDefault(MessageType.SENT)
        return Message(
            id = id,
            messageText = messageText,
            morseCode = morseCode,
            type = parsedType,
            timestamp = timestamp
        )
    }

    private fun Message.toEntity() = MessageEntity(
        id = id,
        messageText = messageText,
        morseCode = morseCode,
        type = type.name,
        timestamp = timestamp
    )
}
