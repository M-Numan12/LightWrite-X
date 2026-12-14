package com.lightwritex.app

import android.app.Application
import android.content.Context
import com.lightwritex.app.data.local.database.AppDatabase
import com.lightwritex.app.data.local.preferences.AppPreferences
import com.lightwritex.app.data.repository.ContactRepositoryImpl
import com.lightwritex.app.data.repository.EmergencyRepositoryImpl
import com.lightwritex.app.data.repository.MessageRepositoryImpl
import com.lightwritex.app.domain.repository.ContactRepository
import com.lightwritex.app.domain.repository.EmergencyRepository
import com.lightwritex.app.domain.repository.MessageRepository
import com.lightwritex.app.domain.usecases.DecodeMorseUseCase
import com.lightwritex.app.domain.usecases.DetectImpactUseCase
import com.lightwritex.app.domain.usecases.EncodeMorseUseCase
import com.lightwritex.app.domain.usecases.ReceiveOpticalMessageUseCase
import com.lightwritex.app.domain.usecases.SendEmergencySOSUseCase
import com.lightwritex.app.domain.usecases.SendOpticalMessageUseCase
import com.lightwritex.app.features.communication.CommunicationManager
import com.lightwritex.app.features.communication.MessageDecoder
import com.lightwritex.app.features.communication.MessageEncoder
import com.lightwritex.app.features.dashboard.DashboardViewModel
import com.lightwritex.app.features.emergency.EmergencyManager
import com.lightwritex.app.features.emergency.EmergencyViewModel
import com.lightwritex.app.features.emergency.SOSManager
import com.lightwritex.app.features.fall_detection.FallDetectionManager
import com.lightwritex.app.features.fall_detection.FallViewModel
import com.lightwritex.app.features.history.HistoryRepository
import com.lightwritex.app.features.history.HistoryViewModel
import com.lightwritex.app.features.location.LocationManager
import com.lightwritex.app.features.morse.MorseDecoder
import com.lightwritex.app.features.morse.MorseEncoder
import com.lightwritex.app.features.morse.MorseViewModel
import com.lightwritex.app.features.onboarding.OnboardingViewModel
import com.lightwritex.app.features.performance.AccuracyAnalyzer
import com.lightwritex.app.features.performance.PerformanceViewModel
import com.lightwritex.app.features.receiver.ReceiverViewModel
import com.lightwritex.app.features.sender.FlashlightController
import com.lightwritex.app.features.sender.SenderViewModel
import com.lightwritex.app.features.settings.SettingsViewModel
import com.lightwritex.app.features.sms.SMSManager
import com.lightwritex.app.features.trusted_contacts.ContactsViewModel
import com.lightwritex.app.security.SecurePreferences

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    // Database & Preferences
    val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }
    val appPreferences: AppPreferences by lazy { AppPreferences(appContext) }
    val securePreferences: SecurePreferences by lazy { SecurePreferences(appContext) }

    // Repositories
    val contactRepository: ContactRepository by lazy {
        ContactRepositoryImpl(database.contactDao())
    }
    val messageRepository: MessageRepository by lazy {
        MessageRepositoryImpl(database.messageDao(), database.communicationLogDao())
    }
    val emergencyRepository: EmergencyRepository by lazy {
        EmergencyRepositoryImpl(database.emergencyDao())
    }
    val historyRepository: HistoryRepository by lazy {
        HistoryRepository(messageRepository, emergencyRepository)
    }

    // Core Hardware & Communication Managers
    val morseEncoder: MorseEncoder by lazy { MorseEncoder() }
    val morseDecoder: MorseDecoder by lazy { MorseDecoder() }
    val messageEncoder: MessageEncoder by lazy { MessageEncoder(morseEncoder) }
    val messageDecoder: MessageDecoder by lazy { MessageDecoder(morseDecoder) }
    val communicationManager: CommunicationManager by lazy {
        CommunicationManager(messageEncoder, messageDecoder, messageRepository)
    }
    val flashlightController: FlashlightController by lazy { FlashlightController(appContext) }
    val fallDetectionManager: FallDetectionManager by lazy { FallDetectionManager(appContext) }
    val locationManager: LocationManager by lazy { LocationManager(appContext) }
    val smsManager: SMSManager by lazy { SMSManager(appContext) }
    val emergencyManager: EmergencyManager by lazy { EmergencyManager(emergencyRepository) }

    // Use Cases
    val encodeMorseUseCase: EncodeMorseUseCase by lazy { EncodeMorseUseCase(morseEncoder) }
    val decodeMorseUseCase: DecodeMorseUseCase by lazy { DecodeMorseUseCase(morseDecoder) }
    val sendOpticalMessageUseCase: SendOpticalMessageUseCase by lazy {
        SendOpticalMessageUseCase(flashlightController, communicationManager)
    }
    val receiveOpticalMessageUseCase: ReceiveOpticalMessageUseCase by lazy {
        ReceiveOpticalMessageUseCase(communicationManager)
    }
    val detectImpactUseCase: DetectImpactUseCase by lazy { DetectImpactUseCase() }
    val sosManager: SOSManager by lazy {
        SOSManager(
            contactRepository = contactRepository,
            emergencyRepository = emergencyRepository,
            locationManager = locationManager,
            smsManager = smsManager,
            sendOpticalMessageUseCase = sendOpticalMessageUseCase,
            appPreferences = appPreferences
        )
    }
    val sendEmergencySOSUseCase: SendEmergencySOSUseCase by lazy {
        SendEmergencySOSUseCase(sosManager)
    }

    // Feature ViewModels
    val onboardingViewModel: OnboardingViewModel by lazy { OnboardingViewModel(appPreferences) }
    val dashboardViewModel: DashboardViewModel by lazy {
        DashboardViewModel(
            contactRepository = contactRepository,
            messageRepository = messageRepository,
            emergencyRepository = emergencyRepository,
            fallDetectionManager = fallDetectionManager,
            appPreferences = appPreferences
        )
    }
    val morseViewModel: MorseViewModel by lazy {
        MorseViewModel(encodeMorseUseCase, decodeMorseUseCase, messageRepository)
    }
    val senderViewModel: SenderViewModel by lazy {
        SenderViewModel(sendOpticalMessageUseCase, flashlightController, appPreferences)
    }
    val receiverViewModel: ReceiverViewModel by lazy {
        ReceiverViewModel(receiveOpticalMessageUseCase, appPreferences)
    }
    val fallViewModel: FallViewModel by lazy {
        FallViewModel(fallDetectionManager, appPreferences)
    }
    val emergencyViewModel: EmergencyViewModel by lazy {
        EmergencyViewModel(
            context = appContext,
            emergencyManager = emergencyManager,
            sosManager = sosManager,
            sendEmergencySOSUseCase = sendEmergencySOSUseCase,
            fallDetectionManager = fallDetectionManager,
            contactRepository = contactRepository,
            appPreferences = appPreferences
        )
    }
    val contactsViewModel: ContactsViewModel by lazy { ContactsViewModel(contactRepository) }
    val historyViewModel: HistoryViewModel by lazy { HistoryViewModel(historyRepository) }
    val performanceViewModel: PerformanceViewModel by lazy {
        PerformanceViewModel(messageRepository, AccuracyAnalyzer(morseEncoder))
    }
    val settingsViewModel: SettingsViewModel by lazy {
        SettingsViewModel(
            appPreferences = appPreferences,
            appSettingsDao = database.appSettingsDao(),
            contactRepository = contactRepository,
            messageRepository = messageRepository,
            emergencyRepository = emergencyRepository,
            fallDetectionManager = fallDetectionManager,
            securePreferences = securePreferences
        )
    }
}

class LightWriteXApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
