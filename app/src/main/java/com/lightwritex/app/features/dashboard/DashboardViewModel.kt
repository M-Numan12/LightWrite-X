package com.lightwritex.app.features.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.data.local.preferences.AppPreferences
import com.lightwritex.app.domain.repository.ContactRepository
import com.lightwritex.app.domain.repository.EmergencyRepository
import com.lightwritex.app.domain.repository.MessageRepository
import com.lightwritex.app.features.fall_detection.FallDetectionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val trustedContactsCount: Int = 0,
    val messagesCount: Int = 0,
    val emergencyEventsCount: Int = 0,
    val isImpactMonitoringActive: Boolean = false,
    val useAdaptiveThreshold: Boolean = true,
    val countdownSeconds: Int = 15
)

class DashboardViewModel(
    contactRepository: ContactRepository,
    messageRepository: MessageRepository,
    emergencyRepository: EmergencyRepository,
    private val fallDetectionManager: FallDetectionManager,
    private val appPreferences: AppPreferences
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        contactRepository.observeContacts(),
        messageRepository.observeMessages(),
        emergencyRepository.observeEmergencyEvents(),
        fallDetectionManager.isMonitoring,
        appPreferences.settingsFlow
    ) { contacts, messages, emergencies, isMonitoring, settings ->
        DashboardUiState(
            trustedContactsCount = contacts.size,
            messagesCount = messages.size,
            emergencyEventsCount = emergencies.size,
            isImpactMonitoringActive = isMonitoring,
            useAdaptiveThreshold = settings.useAdaptiveThreshold,
            countdownSeconds = settings.countdownDuration
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    fun toggleImpactMonitoring(enable: Boolean) {
        viewModelScope.launch {
            appPreferences.setImpactMonitoringEnabled(enable)
            if (enable) {
                val sens = appPreferences.settingsFlow.first().detectionSensitivity
                fallDetectionManager.startService(sens)
            } else {
                fallDetectionManager.stopService()
            }
        }
    }
}
