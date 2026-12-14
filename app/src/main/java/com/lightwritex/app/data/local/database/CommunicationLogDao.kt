package com.lightwritex.app.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lightwritex.app.data.local.entities.CommunicationLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunicationLogDao {
    @Query("SELECT * FROM communication_logs ORDER BY timestamp DESC")
    fun observeAllLogs(): Flow<List<CommunicationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CommunicationLogEntity): Long

    @Query("DELETE FROM communication_logs")
    suspend fun clearAll()
}
