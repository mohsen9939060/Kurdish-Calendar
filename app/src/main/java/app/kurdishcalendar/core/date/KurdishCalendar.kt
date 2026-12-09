package app.kurdishcalendar.core.date

import java.time.LocalDate

/** A date in the Kurdish solar calendar. [month] is 1..12 (1 = Xakelêwe), [day] is 1..31. */
data class KurdishDate(val year: Int, val month: Int, val day: Int) {
    init {
        require(month in 1..12) { "Invalid Kurdish month: $month" }
        require(day in 1..31) { "Invalid Kurdish day: $day" }
    }
}

/**
 * Kurdish solar calendar. The year starts at Newroz (about 21 March). Months 1-6 have 31 days,
 * months 7-11 have 30 days and month 12 has 29 days (30 in leap years). Year numbers are
 * Gregorian year + 700 (2026-03-21 starts year 2726). Leap years and the exact Newroz day follow the
 * arithmetic Jalali rules, so Newroz can fall on 20 or 21 March.
 */
object KurdishCalendar {
    /** Kurdish year = Jalali year + this offset. */
    const val YEAR_OFFSET = 1321

    fun isLeapYear(year: Int): Boolean = JalaliAlgorithm.isLeapYear(year - YEAR_OFFSET)

    fun monthLength(year: Int, month: Int): Int {
        require(month in 1..12) { "Invalid Kurdish month: $month" }
        return when {
            month <= 6 -> 31
            month <= 11 -> 30
            isLeapYear(year) -> 30
            else -> 29
        }
    }

    fun fromGregorian(date: LocalDate): KurdishDate {
        val (jy, jm, jd) = JalaliAlgorithm.fromEpochDay(date.toEpochDay())
        return KurdishDate(jy + YEAR_OFFSET, jm, jd)
    }

    /** Throws [IllegalArgumentException] if the day does not exist in that month. */
    fun toGregorian(date: KurdishDate): LocalDate {
        require(date.day <= monthLength(date.year, date.month)) { "Day ${date.day} does not exist in $date" }
        return LocalDate.ofEpochDay(
            JalaliAlgorithm.toEpochDay(date.year - YEAR_OFFSET, date.month, date.day),
        )
    }
}
