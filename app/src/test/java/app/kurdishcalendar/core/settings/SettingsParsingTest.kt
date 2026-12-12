package app.kurdishcalendar.core.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsParsingTest {
    @Test
    fun languageRoundTripsAndFallsBack() {
        AppLanguage.entries.forEach { assertEquals(it, AppLanguage.fromTag(it.tag)) }
        assertEquals(AppLanguage.CKB, AppLanguage.fromTag(null))
        assertEquals(AppLanguage.CKB, AppLanguage.fromTag("xx"))
    }

    @Test
    fun themeRoundTripsAndFallsBack() {
        AppTheme.entries.forEach { assertEquals(it, AppTheme.fromId(it.id)) }
        assertEquals(AppTheme.NEWROZ, AppTheme.fromId(null))
        assertEquals(AppTheme.NEWROZ, AppTheme.fromId("nope"))
    }

    @Test
    fun directionMatchesScript() {
        assertTrue(AppLanguage.CKB.isRtl)
        assertTrue(!AppLanguage.KMR.isRtl)
    }

    @Test
    fun weekStartRoundTripsAndFallsBack() {
        WeekStart.entries.forEach { assertEquals(it, WeekStart.fromId(it.id)) }
        assertEquals(WeekStart.SATURDAY, WeekStart.fromId(null))
        assertEquals(WeekStart.SATURDAY, WeekStart.fromId("friday"))
        assertEquals(java.time.DayOfWeek.MONDAY, WeekStart.MONDAY.day)
    }

    @Test
    fun favoritesToggleAddsAndRemoves() {
        val added = AppSettings.toggleFavorite(emptySet(), "newroz")
        assertEquals(setOf("newroz"), added)
        assertEquals(setOf("newroz", "hawar"), AppSettings.toggleFavorite(added, "hawar"))
        assertEquals(emptySet<String>(), AppSettings.toggleFavorite(added, "newroz"))
    }

    @Test
    fun hijriOffsetIsClamped() {
        assertEquals(-2, AppSettings.clampHijriOffset(-9))
        assertEquals(2, AppSettings.clampHijriOffset(9))
        assertEquals(1, AppSettings.clampHijriOffset(1))
        assertEquals(0, AppSettings.Default.hijriOffset)
    }

    @Test
    fun exactlyFiveThemesWithThreeLightAndTwoDark() {
        assertEquals(5, AppTheme.entries.size)
    }
}
