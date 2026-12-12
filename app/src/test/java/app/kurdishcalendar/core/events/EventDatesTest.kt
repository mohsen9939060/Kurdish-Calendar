package app.kurdishcalendar.core.events

import app.kurdishcalendar.core.date.KurdishCalendar
import app.kurdishcalendar.core.date.KurdishDate
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EventDatesTest {
    private fun e(month: Int, day: Int, calendar: EventCalendar = EventCalendar.GREGORIAN) =
        KurdishEvent("x", EventType.EVENT, calendar, month, day, 1900, LocalizedText("t"), LocalizedText("d"), "s", Confidence.HIGH)

    @Test
    fun gregorianNextOccurrence() {
        val newroz = e(3, 21)
        assertEquals(LocalDate.of(2027, 3, 21), EventDates.nextOccurrence(newroz, LocalDate.of(2026, 12, 11)))
        assertEquals(LocalDate.of(2026, 3, 21), EventDates.nextOccurrence(newroz, LocalDate.of(2026, 3, 21)))
        assertEquals(LocalDate.of(2026, 3, 21), EventDates.nextOccurrence(newroz, LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun leapDayWaitsForALeapYear() {
        assertEquals(LocalDate.of(2028, 2, 29), EventDates.nextOccurrence(e(2, 29), LocalDate.of(2026, 1, 1)))
        assertEquals(LocalDate.of(2032, 2, 29), EventDates.nextOccurrence(e(2, 29), LocalDate.of(2028, 3, 1)))
    }

    @Test
    fun kurdishCalendarEvent() {
        val first = e(1, 1, EventCalendar.KURDISH)
        val expected = KurdishCalendar.toGregorian(KurdishDate(2727, 1, 1))
        assertEquals(expected, EventDates.nextOccurrence(first, LocalDate.of(2026, 12, 11)))
        assertEquals(LocalDate.of(2026, 3, 21), EventDates.nextOccurrence(first, LocalDate.of(2026, 3, 21)))
        // 30 Reşeme exists only in leap years, which can be up to 5 years apart.
        val leapDay = EventDates.nextOccurrence(e(12, 30, EventCalendar.KURDISH), LocalDate.of(2026, 12, 11))!!
        assertEquals(30, KurdishCalendar.fromGregorian(leapDay).day)
    }
}
