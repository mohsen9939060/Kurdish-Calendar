package app.kurdishcalendar.core.events

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EventIndexTest {
    private fun e(id: String, type: EventType, month: Int, day: Int, year: Int?, calendar: EventCalendar = EventCalendar.GREGORIAN) =
        KurdishEvent(id, type, calendar, month, day, year, LocalizedText("t"), LocalizedText("d"), "s", Confidence.MEDIUM)

    @Test
    fun findsGregorianEventsEveryYearSortedByTypeThenYear() {
        val index = EventIndex(
            listOf(
                e("death", EventType.DEATH, 3, 21, 1990),
                e("old_event", EventType.EVENT, 3, 21, 1900),
                e("newer_event", EventType.EVENT, 3, 21, 1950),
                e("occasion", EventType.OCCASION, 3, 21, null),
                e("other_day", EventType.EVENT, 3, 22, 1900),
            ),
        )
        val ids = index.eventsOn(LocalDate.of(2031, 3, 21)).map { it.id }
        assertEquals(listOf("occasion", "old_event", "newer_event", "death"), ids)
        assertEquals(emptyList<String>(), index.eventsOn(LocalDate.of(2031, 3, 23)).map { it.id })
    }

    @Test
    fun findsKurdishCalendarEventsByKurdishDate() {
        // 2026-03-21 is 1 Xakelêwe; 2024-03-20 is also 1 Xakelêwe.
        val index = EventIndex(listOf(e("k", EventType.OCCASION, 1, 1, null, EventCalendar.KURDISH)))
        assertEquals(1, index.eventsOn(LocalDate.of(2026, 3, 21)).size)
        assertEquals(1, index.eventsOn(LocalDate.of(2024, 3, 20)).size)
        assertEquals(0, index.eventsOn(LocalDate.of(2024, 3, 21)).size)
    }

    @Test
    fun leapDayEventOnlyOnLeapDays() {
        val index = EventIndex(listOf(e("leap", EventType.EVENT, 2, 29, 2000)))
        assertEquals(1, index.eventsOn(LocalDate.of(2024, 2, 29)).size)
        assertEquals(0, index.eventsOn(LocalDate.of(2025, 2, 28)).size)
    }
}
