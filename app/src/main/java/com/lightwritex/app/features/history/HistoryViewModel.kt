package com.lightwritex.app.features.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.data.models.EmergencyEvent
import com.lightwritex.app.data.models.Message
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    val messages: StateFlow<List<Message>> = historyRepository.observeMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emergencyEvents: StateFlow<List<EmergencyEvent>> = historyRepository.observeEmergencyEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteMessage(id: Long) {
        viewModelScope.launch { historyRepository.deleteMessage(id) }
    }

    fun deleteEmergencyEvent(id: Long) {
        viewModelScope.launch { historyRepository.deleteEmergencyEvent(id) }
    }

    fun clearAllMessages() {
        viewModelScope.launch { historyRepository.clearAllMessages() }
    }

    fun clearAllEmergencyEvents() {
        viewModelScope.launch { historyRepository.clearAllEmergencyEvents() }
    }
}
