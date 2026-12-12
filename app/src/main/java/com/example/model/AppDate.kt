package com.example.model

import java.util.Calendar

data class AppDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
) : Comparable<AppDate> {

    val epochDay: Long by lazy { toEpochDay(year, month, day) }

    /** 1 = Дүйсенбі (Monday) .. 7 = Жексенбі (Sunday) */
    val dayOfWeek: Int
        get() = (((epochDay + 3L) % 7L + 7L) % 7L).toInt() + 1

    fun plusDays(days: Int): AppDate = fromEpochDay(epochDay + days)

    fun toYearMonth(): YearMonth = YearMonth(year, month)

    fun formatFullKk(): String {
        val monthName = KazakhCalendarStrings.monthsGenitive[month - 1]
        val weekday = KazakhCalendarStrings.weekdaysFull[dayOfWeek - 1]
        return "$day $monthName $year ж., $weekday"
    }

    fun formatShortKk(): String {
        val monthName = KazakhCalendarStrings.monthsGenitive[month - 1]
        return "$day $monthName"
    }

    fun formatNumeric(): String =
        "%02d.%02d.%04d".format(day, month, year)

    override fun compareTo(other: AppDate): Int =
        epochDay.compareTo(other.epochDay)

    companion object {
        fun today(): AppDate {
            val cal = Calendar.getInstance()
            return AppDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        /** Howard Hinnant's civil-to-epoch-day algorithm (exact for all proleptic Gregorian dates) */
        fun toEpochDay(year: Int, month: Int, day: Int): Long {
            val y = if (month <= 2) year - 1L else year.toLong()
            val era = (if (y >= 0) y else y - 399) / 400
            val yoe = y - era * 400
            val doy = (153 * (month + (if (month > 2) -3 else 9)) + 2) / 5 + day - 1
            val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
            return era * 146097 + doe - 719468
        }

        fun fromEpochDay(epochDay: Long): AppDate {
            val z = epochDay + 719468
            val era = (if (z >= 0) z else z - 146096) / 146097
            val doe = z - era * 146097
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val y = yoe + era * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = mp + (if (mp < 10) 3 else -9)
            val finalYear = y + (if (m <= 2) 1 else 0)
            return AppDate(finalYear.toInt(), m.toInt(), d.toInt())
        }
    }
}

data class YearMonth(
    val year: Int,
    val month: Int, // 1..12
) {
    fun plusMonths(delta: Int): YearMonth {
        val totalMonths = year * 12 + (month - 1) + delta
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        return YearMonth(newYear, newMonth)
    }

    fun lengthOfMonth(): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    fun firstDay(): AppDate = AppDate(year, month, 1)

    fun lastDay(): AppDate = AppDate(year, month, lengthOfMonth())

    fun formatTitleKk(): String = "${KazakhCalendarStrings.monthsNominative[month - 1]} $year"

    companion object {
        fun current(): YearMonth = AppDate.today().toYearMonth()

        fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }
}

object KazakhCalendarStrings {
    val monthsNominative = listOf(
        "Қаңтар", "Ақпан", "Наурыз", "Сәуір", "Мамыр", "Маусым",
        "Шілде", "Тамыз", "Қыркүйек", "Қазан", "Қараша", "Желтоқсан"
    )

    val monthsGenitive = listOf(
        "қаңтар", "ақпан", "наурыз", "сәуір", "мамыр", "маусым",
        "шілде", "тамыз", "қыркүйек", "қазан", "қараша", "желтоқсан"
    )

    val weekdaysShort = listOf("Дс", "Сс", "Ср", "Бс", "Жм", "Сб", "Жс")

    val weekdaysFull = listOf(
        "Дүйсенбі", "Сейсенбі", "Сәрсенбі", "Бейсенбі", "Жұма", "Сенбі", "Жексенбі"
    )
}
