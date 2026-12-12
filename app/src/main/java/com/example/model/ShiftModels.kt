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

enum class ShiftColorPreset(
    val titleKk: String,
    val lightContainerHex: Long,
    val lightContentHex: Long,
    val accentHex: Long,
    val darkContainerHex: Long,
    val darkContentHex: Long,
) {
    AMBER("Сары", 0xFFFEF3C7, 0xFF92400E, 0xFFF59E0B, 0xFF422C08, 0xFFFDE68A),
    INDIGO("Қою көк", 0xFFE0E7FF, 0xFF3730A3, 0xFF4F46E5, 0xFF1F2256, 0xFFC7D2FE),
    CRIMSON("Қызыл", 0xFFFFE4E6, 0xFF9F1239, 0xFFE11D48, 0xFF4C0D1E, 0xFFFECDD3),
    EMERALD("Жасыл", 0xFFD1FAE5, 0xFF065F46, 0xFF059669, 0xFF083B2E, 0xFFA7F3D0),
    ORANGE("Қызғылт сары", 0xFFFFEDD5, 0xFF9A3412, 0xFFEA580C, 0xFF471C07, 0xFFFED7AA),
    SKY("Аспан көк", 0xFFE0F2FE, 0xFF075985, 0xFF0284C7, 0xFF0B324C, 0xFFBAE6FD),
    ROSE("Алқызыл", 0xFFFCE7F3, 0xFF9D174D, 0xFFDB2777, 0xFF4D0D2A, 0xFFFBCFE8),
    SLATE("Сұр", 0xFFEEF2F6, 0xFF475569, 0xFF64748B, 0xFF1E262E, 0xFFCBD5E1),
    TEAL("Көгілдір", 0xFFCCFBF1, 0xFF115E59, 0xFF0D9488, 0xFF0D3B38, 0xFF99F6E4),
    VIOLET("Күлгін", 0xFFEDE9FE, 0xFF5B21B6, 0xFF7C3AED, 0xFF2E1065, 0xFFDDD6FE),
    LIME("Ашық жасыл", 0xFFECFCCB, 0xFF3F6212, 0xFF65A30D, 0xFF1A2E05, 0xFFD9F99D),
    BLUE("Көк", 0xFFDBEAFE, 0xFF1E40AF, 0xFF2563EB, 0xFF172554, 0xFFBFDBFE);

    companion object {
        fun defaultFor(kind: ShiftKind): ShiftColorPreset = when (kind) {
            ShiftKind.DAY -> AMBER
            ShiftKind.NIGHT -> INDIGO
            ShiftKind.FULL_24H -> CRIMSON
            ShiftKind.REGULAR_8H -> EMERALD
            ShiftKind.OVERTIME -> ORANGE
            ShiftKind.VACATION -> SKY
            ShiftKind.SICK_LEAVE -> ROSE
            ShiftKind.OFF -> SLATE
        }

        fun fromNameOrDefault(name: String?, kind: ShiftKind): ShiftColorPreset =
            entries.firstOrNull { it.name == name } ?: defaultFor(kind)
    }
}

enum class ShiftIconPreset(val titleKk: String) {
    SUN("Күн"),
    MOON("Ай"),
    CLOCK("Сағат"),
    WORK("Жұмыс"),
    OVERTIME("Үстеме"),
    BEACH("Демалыс"),
    HOSPITAL("Медицина"),
    REST("Тынығу"),
    STAR("Жұлдыз"),
    BOLT("Энергия"),
    COFFEE("Кофе"),
    HOME("Үй"),
    WRENCH("Техника"),
    SHIELD("Күзет"),
    TRUCK("Көлік"),
    HEART("Жүрек");

    companion object {
        fun defaultFor(kind: ShiftKind): ShiftIconPreset = when (kind) {
            ShiftKind.DAY -> SUN
            ShiftKind.NIGHT -> MOON
            ShiftKind.FULL_24H -> CLOCK
            ShiftKind.REGULAR_8H -> WORK
            ShiftKind.OVERTIME -> OVERTIME
            ShiftKind.VACATION -> BEACH
            ShiftKind.SICK_LEAVE -> HOSPITAL
            ShiftKind.OFF -> REST
        }

        fun fromNameOrDefault(name: String?, kind: ShiftKind): ShiftIconPreset =
            entries.firstOrNull { it.name == name } ?: defaultFor(kind)
    }
}

enum class AppAccentTheme(
    val titleKk: String,
    val primaryLightHex: Long,
    val containerLightHex: Long,
    val onContainerLightHex: Long,
    val primaryDarkHex: Long,
    val containerDarkHex: Long,
    val onContainerDarkHex: Long,
) {
    TEAL("Көгілдір", 0xFF0B6E6E, 0xFFCCEBE9, 0xFF002020, 0xFF4FD1C5, 0xFF004F4F, 0xFF9BF3EA),
    BLUE("Көк", 0xFF1D4ED8, 0xFFDBEAFE, 0xFF1E3A8A, 0xFF60A5FA, 0xFF1E3A8A, 0xFFDBEAFE),
    EMERALD("Жасыл", 0xFF047857, 0xFFD1FAE5, 0xFF064E3B, 0xFF34D399, 0xFF064E3B, 0xFFD1FAE5),
    INDIGO("Индиго", 0xFF4338CA, 0xFFE0E7FF, 0xFF312E81, 0xFF818CF8, 0xFF312E81, 0xFFE0E7FF),
    AMBER("Алтын", 0xFFB45309, 0xFFFEF3C7, 0xFF78350F, 0xFFFBBF24, 0xFF78350F, 0xFFFEF3C7),
    ROSE("Алқызыл", 0xFFBE123C, 0xFFFFE4E6, 0xFF881337, 0xFFFB7185, 0xFF881337, 0xFFFFE4E6);

    companion object {
        fun fromNameOrDefault(name: String?): AppAccentTheme =
            entries.firstOrNull { it.name == name } ?: TEAL
    }
}

data class ShiftTypeTimeConfig(
    val shiftKind: ShiftKind,
    val startMin: Int,
    val endMin: Int,
    val breakMin: Int,
    val colorPreset: ShiftColorPreset = ShiftColorPreset.defaultFor(shiftKind),
    val iconPreset: ShiftIconPreset = ShiftIconPreset.defaultFor(shiftKind),
    val isWorkingStatus: Boolean = shiftKind.isWorking,
) {
    val grossMinutes: Int
        get() = computeGrossMinutes(shiftKind, startMin, endMin)

    val netMinutes: Int
        get() = if (!isWorkingStatus) 0 else max(0, grossMinutes - breakMin)

    val nightMinutes: Int
        get() = if (!isWorkingStatus) 0 else computeNightMinutes(shiftKind, startMin, endMin, breakMin)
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
    val isWorkingDay: Boolean = effectiveKind.isWorking,
    val colorPreset: ShiftColorPreset = ShiftColorPreset.defaultFor(effectiveKind),
    val iconPreset: ShiftIconPreset = ShiftIconPreset.defaultFor(effectiveKind),
) {
    val statusLabelKk: String
        get() = when {
            isWorkingDay -> "Жұмыс"
            effectiveKind == ShiftKind.VACATION -> "Еңбек демалысы"
            effectiveKind == ShiftKind.SICK_LEAVE -> "Аурухана"
            else -> "Демалыс"
        }

    val statusShortLabelKk: String
        get() = if (isWorkingDay) "Жұмыс" else "Демалыс"

    val baseWorkHours: Double
        get() {
            if (!isWorkingDay) return 0.0
            val gross = computeGrossMinutes(effectiveKind, startMin, endMin)
            return max(0, gross - breakMin) / 60.0
        }

    val totalWorkHours: Double
        get() = baseWorkHours + extraOvertimeHours

    val nightHours: Double
        get() {
            if (!isWorkingDay) return 0.0
            return computeNightMinutes(effectiveKind, startMin, endMin, breakMin) / 60.0
        }

    val timeRangeTextKk: String
        get() = if (!isWorkingDay) {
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
