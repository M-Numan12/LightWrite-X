package com.lightwritex.app.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lightwritex.app.data.local.entities.EmergencyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyDao {
    @Query("SELECT * FROM emergency_events ORDER BY timestamp DESC")
    fun observeAllEvents(): Flow<List<EmergencyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EmergencyEntity): Long

    @Query("DELETE FROM emergency_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM emergency_events")
    suspend fun clearAll()
}
