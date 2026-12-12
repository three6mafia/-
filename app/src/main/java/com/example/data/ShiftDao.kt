package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {
    // Profiles
    @Query("SELECT * FROM shift_profiles ORDER BY createdAt ASC")
    fun observeAllProfiles(): Flow<List<ShiftProfileEntity>>

    @Query("SELECT * FROM shift_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActiveProfile(): Flow<ShiftProfileEntity?>

    @Query("SELECT * FROM shift_profiles ORDER BY createdAt ASC")
    suspend fun getAllProfilesOnce(): List<ShiftProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ShiftProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ShiftProfileEntity)

    @Query("UPDATE shift_profiles SET isActive = (id = :profileId)")
    suspend fun setActiveProfile(profileId: Long)

    @Query("DELETE FROM shift_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Long)

    @Query("DELETE FROM day_overrides WHERE profileId = :profileId")
    suspend fun deleteOverridesForProfile(profileId: Long)

    @Transaction
    suspend fun deleteProfileAndOverrides(profileId: Long) {
        deleteOverridesForProfile(profileId)
        deleteProfileById(profileId)
    }

    // Day Overrides & Notes
    @Query("SELECT * FROM day_overrides WHERE profileId = :profileId ORDER BY epochDay ASC")
    fun observeOverridesForProfile(profileId: Long): Flow<List<DayOverrideEntity>>

    @Query("SELECT * FROM day_overrides WHERE profileId = :profileId AND epochDay = :epochDay LIMIT 1")
    suspend fun getOverride(profileId: Long, epochDay: Long): DayOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOverride(overrideEntity: DayOverrideEntity)

    @Query("DELETE FROM day_overrides WHERE profileId = :profileId AND epochDay = :epochDay")
    suspend fun deleteOverride(profileId: Long, epochDay: Long)

    // Shift Type Configs
    @Query("SELECT * FROM shift_type_configs")
    fun observeShiftTypeConfigs(): Flow<List<ShiftTypeConfigEntity>>

    @Query("SELECT * FROM shift_type_configs")
    suspend fun getShiftTypeConfigsOnce(): List<ShiftTypeConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShiftTypeConfig(config: ShiftTypeConfigEntity)

    // App Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)
}
