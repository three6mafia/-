package com.example

import com.example.data.DayOverrideEntity
import com.example.data.ShiftProfileEntity
import com.example.data.ShiftRepository
import com.example.model.AppDate
import com.example.model.SalaryMode
import com.example.model.ShiftKind
import com.example.model.YearMonth
import com.example.model.computeNightMinutes
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun appDate_epochRoundTrip_andDayOfWeek() {
        val date = AppDate(2026, 12, 12)
        val roundTrip = AppDate.fromEpochDay(date.epochDay)
        assertEquals(date, roundTrip)
        assertEquals(6, date.dayOfWeek) // Saturday = 6 (Сенбі)
        assertEquals("12 желтоқсан 2026 ж., Сенбі", date.formatFullKk())
    }

    @Test
    fun resolveDay_oneThreePattern_wrapsCleanly() {
        val start = AppDate(2026, 12, 1)
        val profile = ShiftProfileEntity(
            id = 1,
            name = "Тест",
            templateName = "1/3",
            patternSerialized = "FULL_24H,OFF,OFF,OFF",
            startEpochDay = start.epochDay,
            isActive = true,
        )

        val day0 = ShiftRepository.resolveDay(start, profile, emptyMap(), emptyMap())
        val day1 = ShiftRepository.resolveDay(start.plusDays(1), profile, emptyMap(), emptyMap())
        val day3 = ShiftRepository.resolveDay(start.plusDays(3), profile, emptyMap(), emptyMap())
        val day4 = ShiftRepository.resolveDay(start.plusDays(4), profile, emptyMap(), emptyMap())
        val prev4 = ShiftRepository.resolveDay(start.plusDays(-4), profile, emptyMap(), emptyMap())

        assertEquals(ShiftKind.FULL_24H, day0.effectiveKind)
        assertEquals(24.0, day0.totalWorkHours, 0.01)
        assertEquals(ShiftKind.OFF, day1.effectiveKind)
        assertEquals(ShiftKind.OFF, day3.effectiveKind)
        assertEquals(ShiftKind.FULL_24H, day4.effectiveKind)
        assertEquals(ShiftKind.FULL_24H, prev4.effectiveKind)
    }

    @Test
    fun nightMinutes_calculatesCorrectlyForNightAnd24h() {
        // 20:00 (1200) -> 08:00 (480) = 12h gross; night window 22:00..06:00 = 8h (480m).
        // With 60m break (1/12 of shift), proportional night = 480 - 40 = 440m.
        val nightMins = computeNightMinutes(ShiftKind.NIGHT, 20 * 60, 8 * 60, 60)
        assertEquals(440, nightMins)

        // 08:00 -> 08:00 (24h, 0 break) includes full 22:00..06:00 = 480m (8h).
        val full24NightMins = computeNightMinutes(ShiftKind.FULL_24H, 8 * 60, 8 * 60, 0)
        assertEquals(480, full24NightMins)
    }

    @Test
    fun monthSummary_countsOverridesAndEarnings() {
        val start = AppDate(2026, 12, 1)
        val profile = ShiftProfileEntity(
            id = 1,
            name = "1/3",
            templateName = "1/3",
            patternSerialized = "FULL_24H,OFF,OFF,OFF",
            startEpochDay = start.epochDay,
            isActive = true,
            salaryMode = SalaryMode.PER_SHIFT.name,
            rateAmount = 20000.0,
            nightMultiplier = 1.0,
            overtimeMultiplier = 1.5,
        )
        // Dec 2026 has 31 days; 1,5,9,13,17,21,25,29 = 8 shifts of 24h.
        // Add an overtime shift on Dec 2 (day off -> overtime).
        val overrides = mapOf(
            AppDate(2026, 12, 2).epochDay to DayOverrideEntity(
                profileId = 1,
                epochDay = AppDate(2026, 12, 2).epochDay,
                shiftKind = ShiftKind.OVERTIME.name,
                note = "Қосымша кезекшілік",
            )
        )
        val summary = ShiftRepository.calculateMonthSummary(
            yearMonth = YearMonth(2026, 12),
            profile = profile,
            overrides = overrides,
            configs = emptyMap(),
        )

        assertEquals(9, summary.workDaysCount)
        assertEquals(8, summary.full24ShiftsCount)
        assertEquals(1, summary.overtimeShiftsCount)
        assertEquals(1, summary.notesCount)
        // 8 * 20000 + 1 * 20000 * 1.5 = 190000
        assertEquals(190000.0, summary.netEarningsTenge, 0.5)
    }
}
