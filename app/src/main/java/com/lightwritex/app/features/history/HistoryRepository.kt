package com.lightwritex.app.features.history

import com.lightwritex.app.data.models.EmergencyEvent
import com.lightwritex.app.data.models.Message
import com.lightwritex.app.domain.repository.EmergencyRepository
import com.lightwritex.app.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow

class HistoryRepository(
    private val messageRepository: MessageRepository,
    private val emergencyRepository: EmergencyRepository
) {
    fun observeMessages(): Flow<List<Message>> = messageRepository.observeMessages()
    fun observeEmergencyEvents(): Flow<List<EmergencyEvent>> = emergencyRepository.observeEmergencyEvents()

    suspend fun deleteMessage(id: Long) = messageRepository.deleteMessage(id)
    suspend fun deleteEmergencyEvent(id: Long) = emergencyRepository.deleteEmergencyEvent(id)
    suspend fun clearAllMessages() = messageRepository.clearAllMessages()
    suspend fun clearAllEmergencyEvents() = emergencyRepository.clearAllEmergencyEvents()
}
