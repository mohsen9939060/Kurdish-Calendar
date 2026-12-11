package app.kurdishcalendar.core.events

import app.kurdishcalendar.core.settings.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class EventParserTest {

    private fun event(
        id: String = "e1", type: String = "event", calendar: String = "gregorian",
        month: Int = 3, day: Int = 21, year: String = "1946", source: String = "\"ref\"",
        confidence: String = "medium", title: String = "{\"ckb\":\"A\"}",
    ) = """{"id":"$id","type":"$type","calendar":"$calendar","month":$month,"day":$day,"year":$year,
        "title":$title,"description":{"ckb":"D","kmr":"Dk"},"source":$source,"confidence":"$confidence"}"""

    private fun file(vararg events: String, version: Int = 1) =
        """{"schemaVersion":$version,"events":[${events.joinToString(",")}]}"""

    @Test
    fun parsesValidEvent() {
        val r = EventParser.parse(file(event()))
        assertEquals(emptyList<String>(), r.errors)
        val e = r.events.single()
        assertEquals("e1", e.id)
        assertEquals(EventType.EVENT, e.type)
        assertEquals(1946, e.year)
        assertEquals("Dk", e.description.forLanguage(AppLanguage.KMR))
        assertEquals("D", e.description.forLanguage(AppLanguage.CKB))
        // Missing Kurmanji text falls back to Sorani.
        assertEquals("A", e.title.forLanguage(AppLanguage.KMR))
    }

    @Test
    fun occasionMayHaveNoYear() {
        val r = EventParser.parse(file(event(type = "occasion", year = "null")))
        assertEquals(emptyList<String>(), r.errors)
        assertEquals(null, r.events.single().year)
    }

    @Test
    fun skipsBadEntriesButKeepsGoodOnes() {
        val r = EventParser.parse(
            file(
                event(id = "ok1"),
                event(id = "bad_month", month = 13),
                event(id = "bad_day", month = 4, day = 31),
                event(id = "bad_type", type = "party"),
                event(id = "no_year", year = "null"),
                event(id = "ok1"),
                event(id = "BadId"),
                event(id = "blank_source", source = "\"  \""),
                event(id = "high_no_url", confidence = "high"),
                event(id = "no_title", title = "{\"kmr\":\"x\"}"),
                event(id = "ok2", day = 29, month = 2),
                event(id = "ok3", calendar = "kurdish", month = 12, day = 30, year = "null", type = "occasion"),
                event(id = "bad_kurdish", calendar = "kurdish", month = 12, day = 31, year = "null", type = "occasion"),
                "42",
            ),
        )
        assertEquals(listOf("ok1", "ok2", "ok3"), r.events.map { it.id })
        assertEquals(11, r.errors.size)
        assertTrue(r.errors.any { it.contains("duplicate id") })
    }

    @Test
    fun highConfidenceWithUrlIsAccepted() {
        val r = EventParser.parse(file(event(confidence = "high", source = "\"https://example.org/x\"")))
        assertEquals(emptyList<String>(), r.errors)
    }

    @Test
    fun fatalProblemsThrow() {
        val broken = listOf("not json", "[]", "{\"events\":[]}", file(version = 2), "{\"schemaVersion\":1}")
        broken.forEach {
            try {
                EventParser.parse(it)
                fail("should throw for: $it")
            } catch (expected: EventDataException) {
                // expected
            }
        }
    }
}
