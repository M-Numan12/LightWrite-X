package com.lightwritex.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lightwritex.app.core.constants.AppConstants
import com.lightwritex.app.data.local.entities.AppSettingsEntity
import com.lightwritex.app.data.local.entities.CommunicationLogEntity
import com.lightwritex.app.data.local.entities.ContactEntity
import com.lightwritex.app.data.local.entities.EmergencyEntity
import com.lightwritex.app.data.local.entities.MessageEntity

@Database(
    entities = [
        ContactEntity::class,
        MessageEntity::class,
        EmergencyEntity::class,
        CommunicationLogEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun messageDao(): MessageDao
    abstract fun emergencyDao(): EmergencyDao
    abstract fun communicationLogDao(): CommunicationLogDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    AppConstants.DATABASE_NAME
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
