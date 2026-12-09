package app.kurdishcalendar.core.date

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DayInfoTest {
    @Test
    fun combinesAllCalendars() {
        val info = DayInfo.of(LocalDate.of(2026, 12, 9))
        assertEquals(DayOfWeek.WEDNESDAY, info.weekday)
        assertEquals(KurdishDate(2726, 9, 18), info.kurdish)
        assertEquals(HijriDate(1448, 6, 28), info.hijri)
    }

    @Test
    fun hijriOffsetAffectsOnlyHijri() {
        val shifted = DayInfo.of(LocalDate.of(2026, 12, 9), hijriOffset = 1)
        assertEquals(HijriDate(1448, 6, 29), shifted.hijri)
        assertEquals(KurdishDate(2726, 9, 18), shifted.kurdish)
    }
}
