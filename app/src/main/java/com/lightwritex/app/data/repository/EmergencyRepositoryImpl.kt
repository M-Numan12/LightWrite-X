package com.lightwritex.app.data.repository

import com.lightwritex.app.data.local.database.EmergencyDao
import com.lightwritex.app.data.local.entities.EmergencyEntity
import com.lightwritex.app.data.models.EmergencyEvent
import com.lightwritex.app.domain.repository.EmergencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EmergencyRepositoryImpl(
    private val emergencyDao: EmergencyDao
) : EmergencyRepository {

    override fun observeEmergencyEvents(): Flow<List<EmergencyEvent>> {
        return emergencyDao.observeAllEvents().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun logEmergencyEvent(event: EmergencyEvent): Long {
        return emergencyDao.insertEvent(event.toEntity())
    }

    override suspend fun deleteEmergencyEvent(id: Long) {
        emergencyDao.deleteById(id)
    }

    override suspend fun clearAllEmergencyEvents() {
        emergencyDao.clearAll()
    }

    private fun EmergencyEntity.toDomain() = EmergencyEvent(
        id = id,
        eventType = eventType,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp,
        status = status
    )

    private fun EmergencyEvent.toEntity() = EmergencyEntity(
        id = id,
        eventType = eventType,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp,
        status = status
    )
}
