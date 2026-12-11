package app.kurdishcalendar.core.events

import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Validates the real data file that ships in the APK. */
class EventDataFileTest {
    // Gradle runs unit tests with the module directory (app/) as working directory.
    private val file = File("src/main/assets/events/events.json")

    private fun result(): ParseResult {
        assertTrue("events.json not found at ${file.absolutePath}", file.exists())
        return EventParser.parse(file.readText(Charsets.UTF_8))
    }

    @Test
    fun fileIsValidWithoutAnyError() {
        val r = result()
        assertEquals("invalid entries: ${r.errors}", emptyList<String>(), r.errors)
        assertTrue("expected at least 30 entries, got ${r.events.size}", r.events.size >= 30)
    }

    @Test
    fun newrozIsRecordedOnTwentyFirstOfMarch() {
        val newroz = result().events.single { it.id == "newroz" }
        assertEquals(EventType.OCCASION, newroz.type)
        assertEquals(EventCalendar.GREGORIAN, newroz.calendar)
        assertEquals(3, newroz.month)
        assertEquals(21, newroz.day)
    }

    @Test
    fun everyTypeIsRepresentedAndLookupWorks() {
        val events = result().events
        EventType.entries.forEach { type -> assertTrue("no $type", events.any { it.type == type }) }
        val index = EventIndex(events)
        assertTrue(index.eventsOn(LocalDate.of(2026, 3, 21)).any { it.id == "newroz" })
        assertTrue(index.eventsOn(LocalDate.of(2026, 3, 16)).any { it.id == "halabja_chemical_attack" })
    }
}
