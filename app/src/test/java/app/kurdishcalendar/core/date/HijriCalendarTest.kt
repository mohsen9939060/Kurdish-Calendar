package app.kurdishcalendar.core.date

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class HijriCalendarTest {

    private fun hijri(date: String, offset: Int = 0) =
        HijriCalendar.fromGregorian(LocalDate.parse(date), offset)

    @Test
    fun knownTabularDates() {
        assertEquals(HijriDate(1447, 9, 1), hijri("2026-02-18")) // start of Ramadan 1447 (tabular)
        assertEquals(HijriDate(1448, 1, 1), hijri("2026-06-17"))
        assertEquals(HijriDate(1447, 12, 30), hijri("2026-06-16"))
        assertEquals(HijriDate(1420, 9, 24), hijri("2000-01-01"))
        assertEquals(HijriDate(1448, 6, 28), hijri("2026-12-09"))
    }

    @Test
    fun offsetShiftsTheResult() {
        assertEquals(HijriDate(1447, 9, 2), hijri("2026-02-18", offset = 1))
        assertEquals(HijriDate(1447, 8, 29), hijri("2026-02-18", offset = -1))
    }

    @Test
    fun alwaysValidAndContinuous() {
        var date = LocalDate.of(1900, 1, 1)
        var previous = HijriCalendar.fromGregorian(date)
        date = date.plusDays(1)
        while (date.year <= 2100) {
            val h = HijriCalendar.fromGregorian(date)
            assertEquals("month range at $date", true, h.month in 1..12)
            assertEquals("day range at $date", true, h.day in 1..30)
            val sameMonth = h.year == previous.year && h.month == previous.month && h.day == previous.day + 1
            val newMonth = h.day == 1 && previous.day >= 29
            assertEquals("continuity at $date: $previous -> $h", true, sameMonth || newMonth)
            previous = h
            date = date.plusDays(1)
        }
    }
}
