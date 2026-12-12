package app.kurdishcalendar.core.events

import org.junit.Assert.assertEquals
import org.junit.Test

class EventSearchTest {
    private fun e(id: String, type: EventType, month: Int, day: Int, year: Int?, title: String, desc: String = "d", kmr: String? = null) =
        KurdishEvent(id, type, EventCalendar.GREGORIAN, month, day, year, LocalizedText(title, kmr), LocalizedText(desc), "s", Confidence.HIGH)

    private val events = listOf(
        e("newroz", EventType.OCCASION, 3, 21, null, "نەورۆز", "جەژنی بەهار"),
        e("hawar", EventType.EVENT, 5, 15, 1932, "یەکەم ژمارەی گۆڤاری هاوار", "گۆڤاری هاوار", kmr = "Hejmara yekem a Hawarê"),
        e("halabja", EventType.EVENT, 3, 16, 1988, "کیمیابارانی هەڵەبجە"),
        e("barzani_birth", EventType.BIRTH, 3, 14, 1903, "لەدایکبوونی مستەفا بارزانی"),
        e("barzani_death", EventType.DEATH, 3, 1, 1979, "کۆچی دوایی مستەفا بارزانی"),
    )

    private fun ids(filter: EventFilter, favorites: Set<String> = emptySet()) =
        EventSearch.filter(events, filter, favorites).map { it.id }

    @Test
    fun emptyQueryReturnsAllSortedByMonthAndDay() {
        assertEquals(listOf("barzani_death", "barzani_birth", "halabja", "newroz", "hawar"), ids(EventFilter()))
    }

    @Test
    fun findsWithDifferentKeyboardVariants() {
        assertEquals(listOf("newroz"), ids(EventFilter("نەورۆز")))
        assertEquals(listOf("newroz"), ids(EventFilter("نهوروز"))) // ه instead of ە, و instead of ۆ
        assertEquals(listOf("halabja"), ids(EventFilter("هەڵەبجە")))
        assertEquals(listOf("halabja"), ids(EventFilter("هه‌له‌بجه"))) // with ZWNJ and plain letters
    }

    @Test
    fun findsByYearWithAnyDigits() {
        assertEquals(listOf("halabja"), ids(EventFilter("1988")))
        assertEquals(listOf("halabja"), ids(EventFilter("١٩٨٨")))
        assertEquals(listOf("hawar"), ids(EventFilter("۱۹۳۲")))
    }

    @Test
    fun findsLatinTextIgnoringAccentsAndCase() {
        assertEquals(listOf("hawar"), ids(EventFilter("HAWARE")))
        assertEquals(listOf("hawar"), ids(EventFilter("hawarê")))
    }

    @Test
    fun allWordsMustMatch() {
        assertEquals(listOf("barzani_death", "barzani_birth"), ids(EventFilter("مستەفا بارزانی")))
        assertEquals(listOf("barzani_birth"), ids(EventFilter("مستەفا لەدایکبوونی")))
        assertEquals(emptyList<String>(), ids(EventFilter("مستەفا هاوار")))
    }

    @Test
    fun filtersByTypeAndFavorites() {
        assertEquals(listOf("barzani_birth"), ids(EventFilter(types = setOf(EventType.BIRTH))))
        assertEquals(emptyList<String>(), ids(EventFilter(types = emptySet())))
        assertEquals(listOf("hawar"), ids(EventFilter(onlyFavorites = true), setOf("hawar", "gone")))
        assertEquals(emptyList<String>(), ids(EventFilter("نەورۆز", onlyFavorites = true), setOf("hawar")))
    }

    @Test
    fun normalizeIsStable() {
        assertEquals("1988", EventSearch.normalize(" ١٩٨٨ "))
        assertEquals("e", EventSearch.normalize("Ê"))
        assertEquals(EventSearch.normalize("نەورۆز"), EventSearch.normalize(EventSearch.normalize("نەورۆز")))
    }
}
