package app.kurdishcalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = lightColorScheme(
    primary = Tokens.primary,
    onPrimary = Tokens.onPrimary,
    secondary = Tokens.secondary,
    onSecondary = Tokens.onSecondary,
    tertiary = Tokens.tertiary,
    onTertiary = Tokens.onTertiary,
    background = Tokens.background,
    onBackground = Tokens.onBackground,
    surface = Tokens.surface,
    onSurface = Tokens.onSurface,
)

/** Applies the app Material theme built from [Tokens]. */
@Composable
fun KurdishCalendarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColorScheme, content = content)
}
