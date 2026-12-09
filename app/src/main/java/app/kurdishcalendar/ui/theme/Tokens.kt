package app.kurdishcalendar.ui.theme

import androidx.compose.ui.graphics.Color
import app.kurdishcalendar.core.color.hslToArgb
import app.kurdishcalendar.core.settings.AppTheme

/** Builds a Compose Color from HSL values (hue 0..360, saturation 0..1, lightness 0..1). */
private fun hsl(h: Float, s: Float, l: Float): Color = Color(hslToArgb(h, s, l))

/** Every color a theme must define. All UI colors come from here (central tokens). */
data class ThemePalette(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val error: Color,
    val onError: Color,
)

private val White = hsl(0f, 0f, 1f)

/** Light, green and red from the flag on warm cream. */
private val Newroz = ThemePalette(
    isDark = false,
    primary = hsl(145f, 0.60f, 0.24f), onPrimary = White,
    secondary = hsl(355f, 0.70f, 0.42f), onSecondary = White,
    tertiary = hsl(45f, 0.95f, 0.52f), onTertiary = hsl(45f, 0.90f, 0.10f),
    background = hsl(45f, 0.40f, 0.97f), onBackground = hsl(200f, 0.15f, 0.12f),
    surface = hsl(45f, 0.30f, 0.99f), onSurface = hsl(200f, 0.15f, 0.12f),
    surfaceVariant = hsl(45f, 0.25f, 0.91f), onSurfaceVariant = hsl(200f, 0.10f, 0.30f),
    outline = hsl(200f, 0.08f, 0.45f),
    error = hsl(0f, 0.70f, 0.40f), onError = White,
)

/** Light, warm amber and sun tones. */
private val Xor = ThemePalette(
    isDark = false,
    primary = hsl(32f, 0.90f, 0.30f), onPrimary = White,
    secondary = hsl(12f, 0.70f, 0.40f), onSecondary = White,
    tertiary = hsl(48f, 0.90f, 0.50f), onTertiary = hsl(30f, 0.90f, 0.10f),
    background = hsl(48f, 0.70f, 0.95f), onBackground = hsl(30f, 0.30f, 0.12f),
    surface = hsl(48f, 0.60f, 0.98f), onSurface = hsl(30f, 0.30f, 0.12f),
    surfaceVariant = hsl(45f, 0.45f, 0.88f), onSurfaceVariant = hsl(30f, 0.15f, 0.30f),
    outline = hsl(30f, 0.12f, 0.42f),
    error = hsl(0f, 0.70f, 0.40f), onError = White,
)

/** Light, clear sky blue with teal accent. */
private val Ezman = ThemePalette(
    isDark = false,
    primary = hsl(205f, 0.80f, 0.30f), onPrimary = White,
    secondary = hsl(170f, 0.70f, 0.26f), onSecondary = White,
    tertiary = hsl(45f, 0.95f, 0.52f), onTertiary = hsl(45f, 0.90f, 0.10f),
    background = hsl(200f, 0.45f, 0.96f), onBackground = hsl(205f, 0.30f, 0.12f),
    surface = hsl(200f, 0.40f, 0.99f), onSurface = hsl(205f, 0.30f, 0.12f),
    surfaceVariant = hsl(200f, 0.30f, 0.90f), onSurfaceVariant = hsl(205f, 0.15f, 0.30f),
    outline = hsl(205f, 0.12f, 0.42f),
    error = hsl(0f, 0.70f, 0.40f), onError = White,
)

/** Dark, calm neutral gray that is easy on the eyes. */
private val Shaw = ThemePalette(
    isDark = true,
    primary = hsl(145f, 0.45f, 0.62f), onPrimary = hsl(210f, 0.10f, 0.10f),
    secondary = hsl(355f, 0.65f, 0.70f), onSecondary = hsl(210f, 0.10f, 0.10f),
    tertiary = hsl(45f, 0.80f, 0.62f), onTertiary = hsl(45f, 0.80f, 0.10f),
    background = hsl(210f, 0.10f, 0.15f), onBackground = hsl(210f, 0.10f, 0.88f),
    surface = hsl(210f, 0.10f, 0.19f), onSurface = hsl(210f, 0.10f, 0.88f),
    surfaceVariant = hsl(210f, 0.10f, 0.24f), onSurfaceVariant = hsl(210f, 0.08f, 0.74f),
    outline = hsl(210f, 0.08f, 0.50f),
    error = hsl(0f, 0.70f, 0.70f), onError = hsl(0f, 0.50f, 0.10f),
)

/** Custom theme: Zagros mountains at dusk, deep indigo with saffron accent. */
private val Zagros = ThemePalette(
    isDark = true,
    primary = hsl(42f, 0.90f, 0.60f), onPrimary = hsl(235f, 0.40f, 0.12f),
    secondary = hsl(340f, 0.70f, 0.72f), onSecondary = hsl(235f, 0.40f, 0.12f),
    tertiary = hsl(170f, 0.55f, 0.55f), onTertiary = hsl(235f, 0.40f, 0.10f),
    background = hsl(235f, 0.30f, 0.14f), onBackground = hsl(235f, 0.30f, 0.92f),
    surface = hsl(235f, 0.28f, 0.18f), onSurface = hsl(235f, 0.30f, 0.92f),
    surfaceVariant = hsl(235f, 0.25f, 0.23f), onSurfaceVariant = hsl(235f, 0.20f, 0.76f),
    outline = hsl(235f, 0.15f, 0.52f),
    error = hsl(0f, 0.75f, 0.72f), onError = hsl(0f, 0.50f, 0.10f),
)

/** Returns the palette for [theme]. */
fun paletteFor(theme: AppTheme): ThemePalette = when (theme) {
    AppTheme.NEWROZ -> Newroz
    AppTheme.XOR -> Xor
    AppTheme.EZMAN -> Ezman
    AppTheme.SHAW -> Shaw
    AppTheme.ZAGROS -> Zagros
}
