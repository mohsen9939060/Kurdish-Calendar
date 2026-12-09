package app.kurdishcalendar.core.date

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonPhaseTest {

    private fun moon(date: String) = MoonCalendar.phaseOn(LocalDate.parse(date))

    @Test
    fun knownNewAndFullMoons() {
        // Real new moon: 2025-01-29, real full moons: 2024-12-15 and 2025-01-13.
        assertTrue(moon("2025-01-29").illumination < 0.05)
        assertEquals(MoonPhaseKind.NEW, moon("2025-01-29").kind)
        assertTrue(moon("2025-01-13").illumination > 0.95)
        assertEquals(MoonPhaseKind.FULL, moon("2025-01-13").kind)
        assertTrue(moon("2024-12-15").illumination > 0.95)
    }

    @Test
    fun valuesStayInRangeAndCycleIsAboutOneMonth() {
        var date = LocalDate.of(2026, 1, 1)
        var newMoons = 0
        repeat(365) {
            val m = MoonCalendar.phaseOn(date)
            assertTrue(m.cycleFraction in 0.0..1.0)
            assertTrue(m.illumination in 0.0..1.0)
            if (m.kind == MoonPhaseKind.NEW && MoonCalendar.phaseOn(date.minusDays(1)).kind != MoonPhaseKind.NEW) {
                newMoons++
            }
            date = date.plusDays(1)
        }
        assertTrue("new moons in a year: $newMoons", newMoons in 12..13)
    }
}
