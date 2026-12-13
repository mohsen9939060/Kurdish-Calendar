package app.kurdishcalendar.ui.theme

import androidx.compose.ui.graphics.toArgb
import app.kurdishcalendar.core.color.contrastRatio
import app.kurdishcalendar.core.settings.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteContrastTest {

    private fun check(theme: AppTheme, name: String, foreground: Int, background: Int, minimum: Double) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$theme $name contrast $ratio < $minimum", ratio >= minimum)
    }

    @Test
    fun everyThemeMeetsWcagContrast() {
        AppTheme.entries.forEach { theme ->
            val p = paletteFor(theme)
            // Text pairs: WCAG AA for normal text.
            check(theme, "onPrimary/primary", p.onPrimary.toArgb(), p.primary.toArgb(), 4.5)
            check(theme, "onSecondary/secondary", p.onSecondary.toArgb(), p.secondary.toArgb(), 4.5)
            check(theme, "onTertiary/tertiary", p.onTertiary.toArgb(), p.tertiary.toArgb(), 4.5)
            check(theme, "onBackground/background", p.onBackground.toArgb(), p.background.toArgb(), 4.5)
            check(theme, "onSurface/surface", p.onSurface.toArgb(), p.surface.toArgb(), 4.5)
            check(theme, "onSurface/surfaceVariant", p.onSurface.toArgb(), p.surfaceVariant.toArgb(), 4.5)
            check(theme, "primary/background text", p.primary.toArgb(), p.background.toArgb(), 4.5)
            check(theme, "primary/surface text", p.primary.toArgb(), p.surface.toArgb(), 4.5)
            check(theme, "primary/surfaceVariant", p.primary.toArgb(), p.surfaceVariant.toArgb(), 4.5)
            check(theme, "secondary/background", p.secondary.toArgb(), p.background.toArgb(), 4.5)
            check(theme, "onSurfaceVariant/background", p.onSurfaceVariant.toArgb(), p.background.toArgb(), 4.5)
            check(theme, "error/background", p.error.toArgb(), p.background.toArgb(), 4.5)
            check(theme, "error/surface", p.error.toArgb(), p.surface.toArgb(), 4.5)
            check(theme, "error/surfaceVariant", p.error.toArgb(), p.surfaceVariant.toArgb(), 4.5)
            check(theme, "secondary/surface", p.secondary.toArgb(), p.surface.toArgb(), 4.5)
            check(theme, "onSurfaceVariant/surface", p.onSurfaceVariant.toArgb(), p.surface.toArgb(), 4.5)
            check(theme, "onError/error", p.onError.toArgb(), p.error.toArgb(), 4.5)
            // Non-text elements: WCAG 3:1.
            check(theme, "primary/background", p.primary.toArgb(), p.background.toArgb(), 3.0)
            check(theme, "outline/background", p.outline.toArgb(), p.background.toArgb(), 3.0)
        }
    }

    @Test
    fun threeLightAndTwoDarkThemes() {
        val dark = AppTheme.entries.count { paletteFor(it).isDark }
        assertEquals(2, dark)
        assertEquals(3, AppTheme.entries.size - dark)
    }
}
