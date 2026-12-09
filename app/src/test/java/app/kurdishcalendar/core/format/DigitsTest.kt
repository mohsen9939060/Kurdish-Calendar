package app.kurdishcalendar.core.format

import app.kurdishcalendar.core.settings.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class DigitsTest {
    @Test
    fun ssoraniUsesArabicIndicDigits() {
        assertEquals("\u0662\u0667\u0662\u0666", formatNumber(2726, AppLanguage.CKB))
        assertEquals("\u0660", formatNumber(0, AppLanguage.CKB))
    }

    @Test
    fun kurmanjiKeepsLatinDigits() {
        assertEquals("2726", formatNumber(2726, AppLanguage.KMR))
    }

    @Test
    fun nonDigitsAreKept() {
        assertEquals("\u0665%", localizeDigits("5%", AppLanguage.CKB))
    }
}
