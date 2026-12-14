package com.lightwritex.app.domain.repository

import com.lightwritex.app.data.models.EmergencyEvent
import kotlinx.coroutines.flow.Flow

interface EmergencyRepository {
    fun observeEmergencyEvents(): Flow<List<EmergencyEvent>>
    suspend fun logEmergencyEvent(event: EmergencyEvent): Long
    suspend fun deleteEmergencyEvent(id: Long)
    suspend fun clearAllEmergencyEvents()
}
