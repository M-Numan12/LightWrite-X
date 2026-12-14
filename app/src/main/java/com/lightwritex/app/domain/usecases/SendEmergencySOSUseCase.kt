package com.lightwritex.app.domain.usecases

import com.lightwritex.app.features.emergency.SOSManager
import com.lightwritex.app.features.emergency.SosExecutionReport

class SendEmergencySOSUseCase(
    private val sosManager: SOSManager
) {
    suspend operator fun invoke(triggerType: String): SosExecutionReport {
        return sosManager.executeSosWorkflow(triggerType)
    }
}
