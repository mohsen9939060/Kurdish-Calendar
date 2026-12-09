package app.kurdishcalendar.core.date

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MonthGridTest {

    @Test
    fun monthArithmeticWrapsYears() {
        assertEquals(KurdishMonth(2727, 1), KurdishMonth(2726, 12) + 1)
        assertEquals(KurdishMonth(2725, 12), KurdishMonth(2726, 1) + -1)
        assertEquals(KurdishMonth(2727, 3), KurdishMonth(2726, 3) + 12)
        assertEquals(KurdishMonth.MIN, KurdishMonth.fromIndex(KurdishMonth.MIN.index))
    }

    @Test
    fun knownMonthLayout() {
        // Sermawez 2726 starts on Sunday 2026-11-22; with Saturday as week start there is 1 blank cell.
        val grid = MonthGrid.create(KurdishMonth(2726, 9))
        assertEquals(LocalDate.of(2026, 11, 22), grid.firstDate)
        assertEquals(30, grid.length)
        assertEquals(1, grid.leadingBlanks)
        assertEquals(5, grid.rowCount)
        assertEquals(LocalDate.of(2026, 12, 21), grid.lastDate)
        assertEquals(LocalDate.of(2026, 12, 9), grid.dateOf(18))
        // Same month with Monday as week start: Sunday is column 7, so 6 blanks and 6 rows.
        val monday = MonthGrid.create(KurdishMonth(2726, 9), DayOfWeek.MONDAY)
        assertEquals(6, monday.leadingBlanks)
        assertEquals(6, monday.rowCount)
    }

    @Test
    fun monthsAreContiguousAcrossTheWholeRange() {
        var month = KurdishMonth.MIN
        var expectedFirst = MonthGrid.create(month).firstDate
        var daysInYear = 0
        while (month.index <= KurdishMonth.MAX.index) {
            val grid = MonthGrid.create(month)
            assertEquals("first date of $month", expectedFirst, grid.firstDate)
            assertTrue("blanks of $month", grid.leadingBlanks in 0..6)
            assertTrue("rows of $month", grid.rowCount in 5..6)
            assertEquals(KurdishCalendar.fromGregorian(grid.firstDate), KurdishDate(month.year, month.month, 1))
            assertEquals(KurdishCalendar.fromGregorian(grid.lastDate), KurdishDate(month.year, month.month, grid.length))
            daysInYear += grid.length
            if (month.month == 12) {
                val expected = if (KurdishCalendar.isLeapYear(month.year)) 366 else 365
                assertEquals("days in ${month.year}", expected, daysInYear)
                daysInYear = 0
            }
            expectedFirst = grid.lastDate.plusDays(1)
            month += 1
        }
    }

    @Test
    fun containingFindsTheRightMonth() {
        assertEquals(KurdishMonth(2726, 9), KurdishMonth.containing(LocalDate.of(2026, 12, 9)))
        assertEquals(KurdishMonth(2726, 1), KurdishMonth.containing(LocalDate.of(2026, 3, 21)))
    }
}
