package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ShiftProfileEntity::class,
        DayOverrideEntity::class,
        ShiftTypeConfigEntity::class,
        AppSettingsEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class JumysDatabase : RoomDatabase() {
    abstract fun shiftDao(): ShiftDao

    companion object {
        @Volatile
        private var INSTANCE: JumysDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE shift_type_configs ADD COLUMN colorKey TEXT")
                db.execSQL("ALTER TABLE shift_type_configs ADD COLUMN iconKey TEXT")
                db.execSQL("ALTER TABLE shift_type_configs ADD COLUMN isWorkingOverride INTEGER")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN accentThemeKey TEXT NOT NULL DEFAULT 'TEAL'")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN showHoursInCalendar INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): JumysDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JumysDatabase::class.java,
                    "jumys_kestesi.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
