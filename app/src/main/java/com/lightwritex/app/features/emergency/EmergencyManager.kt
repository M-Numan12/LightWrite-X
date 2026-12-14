package com.lightwritex.app.features.emergency

import com.lightwritex.app.data.models.EmergencyEvent
import com.lightwritex.app.domain.repository.EmergencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class EmergencyPhase {
    IDLE,
    COUNTDOWN_ACTIVE,
    EXECUTING_SOS,
    SOS_COMPLETED,
    OPTICAL_SOS_BEACON,
    CANCELLED
}

data class EmergencyState(
    val phase: EmergencyPhase = EmergencyPhase.IDLE,
    val triggerReason: String = "Manual Emergency SOS",
    val remainingSeconds: Int = 15,
    val totalCountdownSeconds: Int = 15,
    val lastReport: SosExecutionReport? = null,
    val isOpticalBeaconActive: Boolean = false
)

class EmergencyManager(
    private val emergencyRepository: EmergencyRepository
) {
    private val _state = MutableStateFlow(EmergencyState())
    val state: StateFlow<EmergencyState> = _state.asStateFlow()

    fun updateState(transform: (EmergencyState) -> EmergencyState) {
        _state.value = transform(_state.value)
    }

    suspend fun logCancelledAlert(triggerReason: String) {
        emergencyRepository.logEmergencyEvent(
            EmergencyEvent(
                eventType = triggerReason,
                latitude = null,
                longitude = null,
                status = "Cancelled by user during countdown — no SOS sent."
            )
        )
    }
}
