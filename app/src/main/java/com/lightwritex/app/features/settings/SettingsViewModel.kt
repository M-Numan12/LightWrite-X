package com.lightwritex.app.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.data.local.database.AppSettingsDao
import com.lightwritex.app.data.local.entities.AppSettingsEntity
import com.lightwritex.app.data.local.preferences.AppPreferences
import com.lightwritex.app.data.local.preferences.UserSettings
import com.lightwritex.app.domain.repository.ContactRepository
import com.lightwritex.app.domain.repository.EmergencyRepository
import com.lightwritex.app.domain.repository.MessageRepository
import com.lightwritex.app.features.fall_detection.FallDetectionManager
import com.lightwritex.app.security.SecurePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val appPreferences: AppPreferences,
    private val appSettingsDao: AppSettingsDao,
    private val contactRepository: ContactRepository,
    private val messageRepository: MessageRepository,
    private val emergencyRepository: EmergencyRepository,
    private val fallDetectionManager: FallDetectionManager,
    private val securePreferences: SecurePreferences
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = appPreferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun updateSensitivity(value: Float) {
        viewModelScope.launch {
            appPreferences.setDetectionSensitivity(value)
            fallDetectionManager.updateSensitivity(value)
            syncRoomSettings(sensitivity = value)
        }
    }

    fun updateCountdownSeconds(seconds: Int) {
        viewModelScope.launch {
            appPreferences.setCountdownDuration(seconds)
            syncRoomSettings(countdown = seconds)
        }
    }

    fun updateAutoSos(enabled: Boolean) {
        viewModelScope.launch {
            appPreferences.setAutoSosEnabled(enabled)
            syncRoomSettings(autoSos = enabled)
        }
    }

    fun updateAdaptiveThreshold(enabled: Boolean) {
        viewModelScope.launch {
            appPreferences.setUseAdaptiveThreshold(enabled)
        }
    }

    fun updateUnitDurationMs(unitMs: Long) {
        viewModelScope.launch {
            appPreferences.setUnitDurationMs(unitMs)
        }
    }

    fun updateIncludeLocation(enabled: Boolean) {
        viewModelScope.launch {
            appPreferences.setIncludeLocationInSos(enabled)
        }
    }

    fun updateOpticalSosFallback(enabled: Boolean) {
        viewModelScope.launch {
            appPreferences.setEnableNearbyOpticalSosFallback(enabled)
        }
    }

    fun updateStoreHistory(enabled: Boolean) {
        viewModelScope.launch {
            appPreferences.setStoreCommunicationHistory(enabled)
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            messageRepository.clearAllMessages()
            messageRepository.clearAllLogs()
            emergencyRepository.clearAllEmergencyEvents()
            contactRepository.clearAllContacts()
            securePreferences.clearAll()
            _statusBanner.value = "All local messages, logs, emergency records, and contacts deleted."
        }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    private suspend fun syncRoomSettings(
        sensitivity: Float = userSettings.value.detectionSensitivity,
        countdown: Int = userSettings.value.countdownDuration,
        autoSos: Boolean = userSettings.value.autoSosEnabled
    ) {
        appSettingsDao.upsertSettings(
            AppSettingsEntity(
                id = 1,
                detectionSensitivity = sensitivity,
                countdownDuration = countdown,
                autoSOS = autoSos
            )
        )
    }
}
