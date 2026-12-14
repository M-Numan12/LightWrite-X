package com.lightwritex.app.features.emergency

import com.lightwritex.app.core.constants.MorseConstants
import com.lightwritex.app.data.local.preferences.AppPreferences
import com.lightwritex.app.data.models.EmergencyEvent
import com.lightwritex.app.domain.repository.ContactRepository
import com.lightwritex.app.domain.repository.EmergencyRepository
import com.lightwritex.app.domain.usecases.SendOpticalMessageUseCase
import com.lightwritex.app.features.location.CurrentLocation
import com.lightwritex.app.features.location.LocationManager
import com.lightwritex.app.features.location.LocationMessageBuilder
import com.lightwritex.app.features.sms.SMSManager
import com.lightwritex.app.features.sms.SOSMessage
import com.lightwritex.app.features.sms.SmsDispatchResult
import com.lightwritex.app.security.ContactAuthorization
import kotlinx.coroutines.flow.first

data class SosExecutionReport(
    val triggerType: String,
    val capturedLocation: CurrentLocation?,
    val messageBody: String,
    val recipientPhones: List<String>,
    val smsResult: SmsDispatchResult,
    val opticalSosStarted: Boolean,
    val statusSummary: String,
    val timestampMs: Long = System.currentTimeMillis()
)

class SOSManager(
    private val contactRepository: ContactRepository,
    private val emergencyRepository: EmergencyRepository,
    private val locationManager: LocationManager,
    private val smsManager: SMSManager,
    private val sendOpticalMessageUseCase: SendOpticalMessageUseCase,
    private val appPreferences: AppPreferences
) {
    suspend fun executeSosWorkflow(triggerType: String): SosExecutionReport {
        val settings = appPreferences.settingsFlow.first()
        val allContacts = contactRepository.getContacts()
        val authorizedContacts = ContactAuthorization.filterAuthorizedContacts(allContacts)

        val location = if (settings.includeLocationInSos) {
            locationManager.captureOneTimeLocation()
        } else {
            null
        }

        val messageBody = LocationMessageBuilder.buildEmergencyText(
            triggerReason = triggerType,
            location = location,
            includeLocation = settings.includeLocationInSos
        )

        val sosMessage = SOSMessage(recipients = authorizedContacts, body = messageBody)
        val smsResult = smsManager.sendEmergencySms(sosMessage)

        val shouldUseOpticalSos = settings.enableNearbyOpticalSosFallback &&
            (smsResult.sentDirectCount == 0)

        val statusSummary = buildString {
            append(smsResult.summary)
            if (location != null) {
                append(" ")
                append(location.note)
            }
            if (shouldUseOpticalSos) {
                append(" Nearby Optical SOS beacon ready/active.")
            }
        }

        emergencyRepository.logEmergencyEvent(
            EmergencyEvent(
                eventType = triggerType,
                latitude = location?.latitude,
                longitude = location?.longitude,
                status = statusSummary
            )
        )

        return SosExecutionReport(
            triggerType = triggerType,
            capturedLocation = location,
            messageBody = messageBody,
            recipientPhones = authorizedContacts.map { it.phone },
            smsResult = smsResult,
            opticalSosStarted = shouldUseOpticalSos,
            statusSummary = statusSummary
        )
    }

    suspend fun transmitNearbyOpticalSosCycle(unitDurationMs: Long = MorseConstants.DEFAULT_UNIT_MS) {
        val encoded = sendOpticalMessageUseCase.prepare(
            text = MorseConstants.SOS_TEXT,
            unitDurationMs = unitDurationMs,
            includeChecksum = false
        )
        sendOpticalMessageUseCase.transmit(
            encoded = encoded,
            isSos = true,
            saveToHistory = true
        ) { _, _, _ -> }
    }

    fun stopOpticalSos() {
        sendOpticalMessageUseCase.stop()
    }
}
