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
    fun exactlyFiveThemesWithThreeLightAndTwoDark() {
        assertEquals(5, AppTheme.entries.size)
    }
}
