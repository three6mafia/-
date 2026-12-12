package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ShiftProfileEntity::class,
        DayOverrideEntity::class,
        ShiftTypeConfigEntity::class,
        AppSettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class JumysDatabase : RoomDatabase() {
    abstract fun shiftDao(): ShiftDao

    companion object {
        @Volatile
        private var INSTANCE: JumysDatabase? = null

        fun getInstance(context: Context): JumysDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JumysDatabase::class.java,
                    "jumys_kestesi.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
