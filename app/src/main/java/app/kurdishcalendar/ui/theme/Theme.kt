package app.kurdishcalendar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import app.kurdishcalendar.core.settings.AppTheme

/** Maps a [ThemePalette] to a Material color scheme (container roles reuse surfaceVariant). */
private fun ThemePalette.toColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = surfaceVariant, onPrimaryContainer = onSurfaceVariant,
            secondary = secondary, onSecondary = onSecondary,
            secondaryContainer = surfaceVariant, onSecondaryContainer = onSurfaceVariant,
            tertiary = tertiary, onTertiary = onTertiary,
            tertiaryContainer = surfaceVariant, onTertiaryContainer = onSurfaceVariant,
            background = background, onBackground = onBackground,
            surface = surface, onSurface = onSurface,
            surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
            outline = outline, outlineVariant = outline,
            error = error, onError = onError,
            surfaceContainerLowest = background, surfaceContainerLow = surface,
            surfaceContainer = surface, surfaceContainerHigh = surfaceVariant,
            surfaceContainerHighest = surfaceVariant,
        )
    } else {
        lightColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = surfaceVariant, onPrimaryContainer = onSurfaceVariant,
            secondary = secondary, onSecondary = onSecondary,
            secondaryContainer = surfaceVariant, onSecondaryContainer = onSurfaceVariant,
            tertiary = tertiary, onTertiary = onTertiary,
            tertiaryContainer = surfaceVariant, onTertiaryContainer = onSurfaceVariant,
            background = background, onBackground = onBackground,
            surface = surface, onSurface = onSurface,
            surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
            outline = outline, outlineVariant = outline,
            error = error, onError = onError,
            surfaceContainerLowest = background, surfaceContainerLow = surface,
            surfaceContainer = surface, surfaceContainerHigh = surfaceVariant,
            surfaceContainerHighest = surfaceVariant,
        )
    }
}

/** Applies the Material theme for the chosen [AppTheme]. */
@Composable
fun KurdishCalendarTheme(theme: AppTheme, content: @Composable () -> Unit) {
    val scheme = remember(theme) { paletteFor(theme).toColorScheme() }
    MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
}
