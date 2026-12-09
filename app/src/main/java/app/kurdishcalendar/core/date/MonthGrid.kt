package app.kurdishcalendar.core.date

import java.time.DayOfWeek
import java.time.LocalDate

/** A month of the Kurdish calendar (month 1..12). Used for navigation. */
data class KurdishMonth(val year: Int, val month: Int) {
    init {
        require(month in 1..12) { "Invalid Kurdish month: $month" }
    }

    /** Continuous month number, so months can be added and compared. */
    val index: Int get() = year * 12 + (month - 1)

    operator fun plus(months: Int): KurdishMonth = fromIndex(index + months)

    companion object {
        /** Navigation limits: Kurdish years 2600..2800 (Gregorian 1900..2100). */
        val MIN = KurdishMonth(2600, 1)
        val MAX = KurdishMonth(2800, 12)

        fun fromIndex(index: Int): KurdishMonth =
            KurdishMonth(Math.floorDiv(index, 12), Math.floorMod(index, 12) + 1)

        fun of(date: KurdishDate): KurdishMonth = KurdishMonth(date.year, date.month)

        /** Month that contains the given Gregorian date. */
        fun containing(date: LocalDate): KurdishMonth = of(KurdishCalendar.fromGregorian(date))
    }
}

/**
 * Layout data for one month grid. [leadingBlanks] empty cells come before day 1
 * so that the first day falls in the right weekday column.
 */
data class MonthGrid(
    val month: KurdishMonth,
    val firstDate: LocalDate,
    val length: Int,
    val leadingBlanks: Int,
) {
    val lastDate: LocalDate get() = firstDate.plusDays(length - 1L)

    /** Number of week rows needed (4..6). */
    val rowCount: Int get() = (leadingBlanks + length + 6) / 7

    /** Gregorian date of Kurdish day number [day] (1-based). */
    fun dateOf(day: Int): LocalDate {
        require(day in 1..length) { "Day $day is outside 1..$length" }
        return firstDate.plusDays(day - 1L)
    }

    companion object {
        /** [weekStart] is the first column of the week (Saturday by default). */
        fun create(month: KurdishMonth, weekStart: DayOfWeek = DayOfWeek.SATURDAY): MonthGrid {
            val first = KurdishCalendar.toGregorian(KurdishDate(month.year, month.month, 1))
            val length = KurdishCalendar.monthLength(month.year, month.month)
            val blanks = Math.floorMod(first.dayOfWeek.value - weekStart.value, 7)
            return MonthGrid(month, first, length, blanks)
        }
    }
}
