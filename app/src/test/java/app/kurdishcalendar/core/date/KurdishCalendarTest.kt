package app.kurdishcalendar.core.date

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class KurdishCalendarTest {

    private fun kurdish(date: String) = KurdishCalendar.fromGregorian(LocalDate.parse(date))

    @Test
    fun newrozStartsTheYear() {
        assertEquals(KurdishDate(2726, 1, 1), kurdish("2026-03-21"))
        assertEquals(KurdishDate(2725, 1, 1), kurdish("2025-03-21"))
        // Arithmetic rules put Newroz on 20 March in 2024 and 2028.
        assertEquals(KurdishDate(2724, 1, 1), kurdish("2024-03-20"))
        assertEquals(KurdishDate(2728, 1, 1), kurdish("2028-03-20"))
        assertEquals(KurdishDate(2800, 1, 1), kurdish("2100-03-21"))
    }

    @Test
    fun lastDayOfYearDependsOnLeapYear() {
        assertEquals(KurdishDate(2725, 12, 29), kurdish("2026-03-20")) // 2725 is not leap
        assertEquals(KurdishDate(2724, 12, 30), kurdish("2025-03-20")) // 2724 is leap
        assertTrue(KurdishCalendar.isLeapYear(2724))
        assertFalse(KurdishCalendar.isLeapYear(2725))
    }

    @Test
    fun knownDates() {
        assertEquals(KurdishDate(2726, 9, 18), kurdish("2026-12-09"))
        assertEquals(KurdishDate(2699, 10, 11), kurdish("2000-01-01"))
        assertEquals(KurdishDate(2726, 3, 27), kurdish("2026-06-17"))
    }

    @Test
    fun monthLengths() {
        for (m in 1..6) assertEquals(31, KurdishCalendar.monthLength(2726, m))
        for (m in 7..11) assertEquals(30, KurdishCalendar.monthLength(2726, m))
        assertEquals(29, KurdishCalendar.monthLength(2725, 12))
        assertEquals(30, KurdishCalendar.monthLength(2724, 12))
    }

    @Test
    fun roundTripAndContinuityOver200Years() {
        var date = LocalDate.of(1900, 1, 1)
        val end = LocalDate.of(2100, 12, 31)
        var previous = KurdishCalendar.fromGregorian(date)
        assertEquals(date, KurdishCalendar.toGregorian(previous))
        date = date.plusDays(1)
        while (!date.isAfter(end)) {
            val current = KurdishCalendar.fromGregorian(date)
            assertEquals(date, KurdishCalendar.toGregorian(current))
            val nextDay = current.day == previous.day + 1 && current.month == previous.month &&
                current.year == previous.year
            val nextMonth = current.day == 1 && current.month == previous.month + 1 &&
                previous.day == KurdishCalendar.monthLength(previous.year, previous.month)
            val nextYear = current == KurdishDate(previous.year + 1, 1, 1) && previous.month == 12 &&
                previous.day == KurdishCalendar.monthLength(previous.year, 12)
            assertTrue("Gap at $date: $previous -> $current", nextDay || nextMonth || nextYear)
            previous = current
            date = date.plusDays(1)
        }
    }

    @Test
    fun invalidDayIsRejected() {
        try {
            KurdishCalendar.toGregorian(KurdishDate(2725, 12, 30))
            fail("2725 is not a leap year, day 30 must be rejected")
        } catch (expected: IllegalArgumentException) {
            // expected
        }
    }
}
