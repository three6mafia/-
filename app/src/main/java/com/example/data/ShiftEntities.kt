package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.AppAccentTheme
import com.example.model.SalaryMode
import com.example.model.ShiftKind
import com.example.ui.theme.ThemePreference

@Entity(tableName = "shift_profiles")
data class ShiftProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val templateName: String,
    val patternSerialized: String,
    val startEpochDay: Long,
    val isActive: Boolean = false,
    val salaryMode: String = SalaryMode.HOURLY.name,
    val rateAmount: Double = 2500.0,
    val nightMultiplier: Double = 1.5,
    val overtimeMultiplier: Double = 1.5,
    val monthlyBonus: Double = 0.0,
    val applyDeductions: Boolean = false,
    val deductionPercent: Double = 20.0,
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun patternList(): List<ShiftKind> =
        patternSerialized.split(",")
            .filter { it.isNotBlank() }
            .map { ShiftKind.fromNameOrDefault(it.trim()) }
            .ifEmpty { listOf(ShiftKind.OFF) }
}

@Entity(
    tableName = "day_overrides",
    indices = [Index(value = ["profileId", "epochDay"], unique = true)],
)
data class DayOverrideEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val epochDay: Long,
    val shiftKind: String? = null,
    val customStartMin: Int? = null,
    val customEndMin: Int? = null,
    val customBreakMin: Int? = null,
    val extraOvertimeHours: Double = 0.0,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "shift_type_configs")
data class ShiftTypeConfigEntity(
    @PrimaryKey val shiftKind: String,
    val startMin: Int,
    val endMin: Int,
    val breakMin: Int,
    val colorKey: String? = null,
    val iconKey: String? = null,
    val isWorkingOverride: Boolean? = null,
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themePreference: String = ThemePreference.SYSTEM.name,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val accentThemeKey: String = AppAccentTheme.TEAL.name,
    val showHoursInCalendar: Boolean = false,
)
