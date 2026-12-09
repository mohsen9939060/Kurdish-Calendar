package app.kurdishcalendar.ui.theme

import androidx.compose.ui.graphics.Color
import app.kurdishcalendar.core.color.hslToArgb

/** Builds a Compose Color from HSL values (hue 0..360, saturation 0..1, lightness 0..1). */
private fun hsl(h: Float, s: Float, l: Float): Color = Color(hslToArgb(h, s, l))

/**
 * Central design tokens. Every color in the app must come from here.
 * Step 1 ships a single palette; step 2 turns this into five switchable themes.
 */
object Tokens {
    // Brand: green and red from the Kurdish flag, sun yellow as accent.
    val primary = hsl(145f, 0.60f, 0.24f)
    val onPrimary = hsl(0f, 0f, 1f)
    val secondary = hsl(355f, 0.70f, 0.42f)
    val onSecondary = hsl(0f, 0f, 1f)
    val tertiary = hsl(45f, 0.95f, 0.52f)
    val onTertiary = hsl(45f, 0.90f, 0.10f)

    // Surfaces and text.
    val background = hsl(45f, 0.40f, 0.97f)
    val onBackground = hsl(200f, 0.15f, 0.12f)
    val surface = hsl(45f, 0.30f, 0.99f)
    val onSurface = hsl(200f, 0.15f, 0.12f)
    val onSurfaceMuted = hsl(200f, 0.10f, 0.35f)
}
