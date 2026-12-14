package com.lightwritex.app.features.emergency

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.core.utils.DeviceUtils
import com.lightwritex.app.data.local.preferences.AppPreferences
import com.lightwritex.app.data.models.Contact
import com.lightwritex.app.domain.repository.ContactRepository
import com.lightwritex.app.domain.usecases.SendEmergencySOSUseCase
import com.lightwritex.app.features.fall_detection.FallDetectionManager
import com.lightwritex.app.features.sms.SMSFallback
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class EmergencyViewModel(
    private val context: Context,
    private val emergencyManager: EmergencyManager,
    private val sosManager: SOSManager,
    private val sendEmergencySOSUseCase: SendEmergencySOSUseCase,
    private val fallDetectionManager: FallDetectionManager,
    private val contactRepository: ContactRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    val emergencyState: StateFlow<EmergencyState> = emergencyManager.state
    val isMonitoringImpact: StateFlow<Boolean> = fallDetectionManager.isMonitoring
    val sensorTelemetry = fallDetectionManager.telemetry
    val trustedContacts: StateFlow<List<Contact>> = contactRepository.observeContacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var countdownJob: Job? = null
    private var opticalBeaconJob: Job? = null

    init {
        viewModelScope.launch {
            fallDetectionManager.impactEvents.collect { assessment ->
                val settings = appPreferences.settingsFlow.first()
                if (settings.autoSosEnabled && emergencyState.value.phase != EmergencyPhase.COUNTDOWN_ACTIVE) {
                    startEmergencyCountdown("Phone Impact Detected: ${assessment.reason}")
                }
            }
        }
    }

    fun startEmergencyCountdown(reason: String = "Manual Emergency SOS Trigger") {
        countdownJob?.cancel()
        viewModelScope.launch {
            val seconds = appPreferences.settingsFlow.first().countdownDuration
            emergencyManager.updateState {
                it.copy(
                    phase = EmergencyPhase.COUNTDOWN_ACTIVE,
                    triggerReason = reason,
                    remainingSeconds = seconds,
                    totalCountdownSeconds = seconds
                )
            }
            countdownJob = launch {
                for (sec in seconds downTo 1) {
                    emergencyManager.updateState { it.copy(remainingSeconds = sec) }
                    DeviceUtils.vibrateAlert(context, 180L)
                    delay(1000L)
                }
                triggerSosExecution(reason)
            }
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        val reason = emergencyState.value.triggerReason
        emergencyManager.updateState {
            it.copy(
                phase = EmergencyPhase.CANCELLED,
                remainingSeconds = it.totalCountdownSeconds
            )
        }
        viewModelScope.launch {
            emergencyManager.logCancelledAlert(reason)
        }
    }

    fun sendImmediately() {
        countdownJob?.cancel()
        countdownJob = null
        val reason = emergencyState.value.triggerReason
        viewModelScope.launch {
            triggerSosExecution(reason)
        }
    }

    private suspend fun triggerSosExecution(reason: String) {
        emergencyManager.updateState { it.copy(phase = EmergencyPhase.EXECUTING_SOS, remainingSeconds = 0) }
        val report = sendEmergencySOSUseCase(reason)
        emergencyManager.updateState {
            it.copy(
                phase = EmergencyPhase.SOS_COMPLETED,
                lastReport = report
            )
        }
        if (report.opticalSosStarted) {
            startNearbyOpticalSosBeacon()
        }
    }

    fun startNearbyOpticalSosBeacon() {
        if (opticalBeaconJob?.isActive == true) return
        opticalBeaconJob = viewModelScope.launch {
            val unitMs = appPreferences.settingsFlow.first().unitDurationMs
            emergencyManager.updateState {
                it.copy(
                    phase = EmergencyPhase.OPTICAL_SOS_BEACON,
                    isOpticalBeaconActive = true
                )
            }
            try {
                while (isActive) {
                    sosManager.transmitNearbyOpticalSosCycle(unitMs)
                    delay(1400L)
                }
            } catch (_: CancellationException) {
                // Stopped by user
            } finally {
                sosManager.stopOpticalSos()
                emergencyManager.updateState { it.copy(isOpticalBeaconActive = false) }
            }
        }
    }

    fun stopNearbyOpticalSosBeacon() {
        opticalBeaconJob?.cancel()
        opticalBeaconJob = null
        sosManager.stopOpticalSos()
        emergencyManager.updateState {
            it.copy(
                phase = if (it.lastReport != null) EmergencyPhase.SOS_COMPLETED else EmergencyPhase.IDLE,
                isOpticalBeaconActive = false
            )
        }
    }

    fun openSmsComposerFallback(): Boolean {
        val report = emergencyState.value.lastReport ?: return false
        return SMSFallback.launchSmsComposer(context, report.recipientPhones, report.messageBody)
    }

    fun resetToIdle() {
        countdownJob?.cancel()
        stopNearbyOpticalSosBeacon()
        emergencyManager.updateState { EmergencyState() }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
        opticalBeaconJob?.cancel()
        sosManager.stopOpticalSos()
    }
}
