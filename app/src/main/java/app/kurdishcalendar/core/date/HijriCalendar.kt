package app.kurdishcalendar.core.date

import java.time.LocalDate

/** A Hijri (lunar) date. [month] is 1..12 (1 = Muharram). */
data class HijriDate(val year: Int, val month: Int, val day: Int)

/**
 * Tabular (arithmetic, "civil") Islamic calendar. It is computed, not observed: it can differ by
 * one or two days from the date announced by local moon sighting. [dayOffset] shifts the result
 * to compensate (not exposed in the UI yet).
 */
object HijriCalendar {
    /** Epoch day (days since 1970-01-01) of the given tabular Islamic date. */
    private fun toEpochDay(year: Int, month: Int, day: Int): Long {
        val monthDays = (59L * (month - 1) + 1) / 2 // ceil(29.5 * (month - 1))
        return day + monthDays + (year - 1L) * 354 + Math.floorDiv(3L + 11L * year, 30L) - 492149L
    }

    fun fromGregorian(date: LocalDate, dayOffset: Int = 0): HijriDate {
        val n = date.toEpochDay() + dayOffset
        val year = Math.floorDiv(30L * (n + 492148L) + 10646L, 10631L).toInt()
        val start = toEpochDay(year, 1, 1)
        val x = n - 29 - start
        val month = minOf(12L, -Math.floorDiv(-2 * x, 59L) + 1).toInt()
        val day = (n - toEpochDay(year, month, 1) + 1).toInt()
        return HijriDate(year, month, day)
    }
}
