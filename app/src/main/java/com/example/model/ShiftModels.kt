package com.example.model

import kotlin.math.max
import kotlin.math.min

enum class ShiftKind(
    val titleKk: String,
    val shortCodeKk: String,
    val defaultStartMin: Int,
    val defaultEndMin: Int,
    val defaultBreakMin: Int,
    val isWorking: Boolean,
) {
    DAY("Күндізгі", "К", 8 * 60, 20 * 60, 60, true),
    NIGHT("Түнгі", "Т", 20 * 60, 8 * 60, 60, true),
    FULL_24H("Тәуліктік 24с", "24", 8 * 60, 8 * 60, 0, true),
    REGULAR_8H("Қалыпты 8с", "8", 9 * 60, 18 * 60, 60, true),
    OVERTIME("Қосымша", "Қ", 9 * 60, 17 * 60, 0, true),
    VACATION("Еңбек демалысы", "ЕД", 0, 0, 0, false),
    SICK_LEAVE("Аурухана", "АП", 0, 0, 0, false),
    OFF("Демалыс", "Д", 0, 0, 0, false);

    companion object {
        fun fromNameOrDefault(name: String?): ShiftKind =
            entries.firstOrNull { it.name == name } ?: OFF
    }
}

enum class SalaryMode(val titleKk: String, val unitKk: String) {
    HOURLY("Сағаттық мөлшерлеме", "₸/сағ"),
    PER_SHIFT("Ауысымдық төлем", "₸/ауысым"),
    MONTHLY("Айлық оклад", "₸/ай");

    companion object {
        fun fromNameOrDefault(name: String?): SalaryMode =
            entries.firstOrNull { it.name == name } ?: HOURLY
    }
}

data class ShiftTypeTimeConfig(
    val shiftKind: ShiftKind,
    val startMin: Int,
    val endMin: Int,
    val breakMin: Int,
) {
    val grossMinutes: Int
        get() = computeGrossMinutes(shiftKind, startMin, endMin)

    val netMinutes: Int
        get() = if (!shiftKind.isWorking) 0 else max(0, grossMinutes - breakMin)

    val nightMinutes: Int
        get() = if (!shiftKind.isWorking) 0 else computeNightMinutes(shiftKind, startMin, endMin, breakMin)
}

fun computeGrossMinutes(kind: ShiftKind, startMin: Int, endMin: Int): Int {
    if (!kind.isWorking) return 0
    if (kind == ShiftKind.FULL_24H && startMin == endMin) return 24 * 60
    return if (endMin > startMin) endMin - startMin else (24 * 60 - startMin) + endMin
}

/**
 * Kazakhstan Labor Code Art. 76: night work is 22:00 (1320) to 06:00 (360).
 * Calculates overlapping minutes with [22:00..30:00] and [00:00..06:00] proportionally minus breaks.
 */
fun computeNightMinutes(kind: ShiftKind, startMin: Int, endMin: Int, breakMin: Int): Int {
    if (!kind.isWorking) return 0
    val gross = computeGrossMinutes(kind, startMin, endMin)
    if (gross <= 0) return 0
    val endAbsolute = startMin + gross

    var nightRaw = 0
    // Night window 1: [0, 360] (00:00 - 06:00)
    nightRaw += max(0, min(endAbsolute, 360) - max(startMin, 0))
    // Night window 2: [1320, 1800] (22:00 - 06:00 next day)
    nightRaw += max(0, min(endAbsolute, 1800) - max(startMin, 1320))
    // Night window 3: [2760, 3240] (22:00 next day if >24h)
    nightRaw += max(0, min(endAbsolute, 3240) - max(startMin, 2760))

    if (nightRaw == 0) return 0
    val breakDeduction = (breakMin.toDouble() * nightRaw.toDouble() / gross.toDouble()).toInt()
    return max(0, nightRaw - breakDeduction)
}

fun formatMinutesAsTime(minutes: Int): String {
    val norm = ((minutes % (24 * 60)) + (24 * 60)) % (24 * 60)
    val h = norm / 60
    val m = norm % 60
    return "%02d:%02d".format(h, m)
}

fun formatHoursCompact(hours: Double): String {
    val rounded = kotlin.math.round(hours * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) "${rounded.toInt()}" else "%.1f".format(rounded)
}

data class ShiftPresetTemplate(
    val id: String,
    val titleKk: String,
    val subtitleKk: String,
    val categoryKk: String,
    val pattern: List<ShiftKind>,
    val alignToMonday: Boolean = false,
)

object PresetShiftTemplates {
    val all: List<ShiftPresetTemplate> = listOf(
        ShiftPresetTemplate(
            id = "1_3_24h",
            titleKk = "1/3 (Тәуліктік — 3 күн демалыс)",
            subtitleKk = "1 тәулік (24 сағ) жұмыс, 3 күн демалыс",
            categoryKk = "Ауысымдық",
            pattern = listOf(ShiftKind.FULL_24H, ShiftKind.OFF, ShiftKind.OFF, ShiftKind.OFF),
        ),
        ShiftPresetTemplate(
            id = "2_2_day",
            titleKk = "2/2 (Күндізгі)",
            subtitleKk = "2 күн күндізгі ауысым, 2 күн демалыс",
            categoryKk = "Ауысымдық",
            pattern = listOf(ShiftKind.DAY, ShiftKind.DAY, ShiftKind.OFF, ShiftKind.OFF),
        ),
        ShiftPresetTemplate(
            id = "day_night_2off",
            titleKk = "Күн / Түн / 2 демалыс",
            subtitleKk = "1 күн, 1 түн, кейін 2 күн демалыс",
            categoryKk = "Ауыспалы",
            pattern = listOf(ShiftKind.DAY, ShiftKind.NIGHT, ShiftKind.OFF, ShiftKind.OFF),
        ),
        ShiftPresetTemplate(
            id = "5_2_office",
            titleKk = "5/2 (Бес күндік апта)",
            subtitleKk = "Дүйсенбі–Жұма 8 сағат, Сенбі–Жексенбі демалыс",
            categoryKk = "Апталық",
            pattern = listOf(
                ShiftKind.REGULAR_8H,
                ShiftKind.REGULAR_8H,
                ShiftKind.REGULAR_8H,
                ShiftKind.REGULAR_8H,
                ShiftKind.REGULAR_8H,
                ShiftKind.OFF,
                ShiftKind.OFF,
            ),
            alignToMonday = true,
        ),
        ShiftPresetTemplate(
            id = "1_2_24h",
            titleKk = "1/2 (Тәуліктік — 2 күн демалыс)",
            subtitleKk = "1 тәулік жұмыс, 2 күн демалыс",
            categoryKk = "Ауысымдық",
            pattern = listOf(ShiftKind.FULL_24H, ShiftKind.OFF, ShiftKind.OFF),
        ),
        ShiftPresetTemplate(
            id = "2_2_night",
            titleKk = "2/2 (Түнгі ауысым)",
            subtitleKk = "2 түн жұмыс, 2 күн демалыс",
            categoryKk = "Ауысымдық",
            pattern = listOf(ShiftKind.NIGHT, ShiftKind.NIGHT, ShiftKind.OFF, ShiftKind.OFF),
        ),
        ShiftPresetTemplate(
            id = "3_3_day",
            titleKk = "3/3 (Күндізгі)",
            subtitleKk = "3 күн жұмыс, 3 күн демалыс",
            categoryKk = "Ауысымдық",
            pattern = listOf(
                ShiftKind.DAY, ShiftKind.DAY, ShiftKind.DAY,
                ShiftKind.OFF, ShiftKind.OFF, ShiftKind.OFF,
            ),
        ),
        ShiftPresetTemplate(
            id = "2_1_day",
            titleKk = "2/1 (Қарқынды кесте)",
            subtitleKk = "2 күн жұмыс, 1 күн демалыс",
            categoryKk = "Ауысымдық",
            pattern = listOf(ShiftKind.DAY, ShiftKind.DAY, ShiftKind.OFF),
        ),
        ShiftPresetTemplate(
            id = "4_4_vahta",
            titleKk = "4/4 (Күн-түн ауыспалы)",
            subtitleKk = "2 күн, 2 түн, 4 күн демалыс",
            categoryKk = "Ауыспалы",
            pattern = listOf(
                ShiftKind.DAY, ShiftKind.DAY, ShiftKind.NIGHT, ShiftKind.NIGHT,
                ShiftKind.OFF, ShiftKind.OFF, ShiftKind.OFF, ShiftKind.OFF,
            ),
        ),
        ShiftPresetTemplate(
            id = "15_15_vahta",
            titleKk = "15/15 (Вахталық әдіс)",
            subtitleKk = "15 күн вахта жұмысы, 15 күн демалыс",
            categoryKk = "Вахта",
            pattern = List(15) { ShiftKind.DAY } + List(15) { ShiftKind.OFF },
        ),
    )
}

data class ResolvedDayShift(
    val date: AppDate,
    val templateKind: ShiftKind,
    val effectiveKind: ShiftKind,
    val startMin: Int,
    val endMin: Int,
    val breakMin: Int,
    val extraOvertimeHours: Double,
    val note: String,
    val isManualOverride: Boolean,
) {
    val baseWorkHours: Double
        get() {
            if (!effectiveKind.isWorking) return 0.0
            val gross = computeGrossMinutes(effectiveKind, startMin, endMin)
            return max(0, gross - breakMin) / 60.0
        }

    val totalWorkHours: Double
        get() = baseWorkHours + extraOvertimeHours

    val nightHours: Double
        get() {
            if (!effectiveKind.isWorking) return 0.0
            return computeNightMinutes(effectiveKind, startMin, endMin, breakMin) / 60.0
        }

    val timeRangeTextKk: String
        get() = if (!effectiveKind.isWorking) {
            effectiveKind.titleKk
        } else {
            "${formatMinutesAsTime(startMin)} – ${formatMinutesAsTime(endMin)}"
        }
}

data class MonthSummary(
    val yearMonth: YearMonth,
    val workDaysCount: Int,
    val dayShiftsCount: Int,
    val nightShiftsCount: Int,
    val full24ShiftsCount: Int,
    val regular8ShiftsCount: Int,
    val overtimeShiftsCount: Int,
    val offDaysCount: Int,
    val vacationDaysCount: Int,
    val sickDaysCount: Int,
    val totalWorkHours: Double,
    val nightHours: Double,
    val overtimeHours: Double,
    val grossEarningsTenge: Double,
    val netEarningsTenge: Double,
    val notesCount: Int,
)
