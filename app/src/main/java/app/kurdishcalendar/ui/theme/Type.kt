package app.kurdishcalendar.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.kurdishcalendar.R

/** Vazirmatn (SIL OFL) covers Sorani letters and the Latin letters used by Kurmanji. */
val AppFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private val Base = Typography()

/** Material typography scale using [AppFontFamily] for every style. */
val AppTypography = Typography(
    displayLarge = Base.displayLarge.copy(fontFamily = AppFontFamily),
    displayMedium = Base.displayMedium.copy(fontFamily = AppFontFamily),
    displaySmall = Base.displaySmall.copy(fontFamily = AppFontFamily),
    headlineLarge = Base.headlineLarge.copy(fontFamily = AppFontFamily),
    headlineMedium = Base.headlineMedium.copy(fontFamily = AppFontFamily),
    headlineSmall = Base.headlineSmall.copy(fontFamily = AppFontFamily),
    titleLarge = Base.titleLarge.copy(fontFamily = AppFontFamily),
    titleMedium = Base.titleMedium.copy(fontFamily = AppFontFamily),
    titleSmall = Base.titleSmall.copy(fontFamily = AppFontFamily),
    bodyLarge = Base.bodyLarge.copy(fontFamily = AppFontFamily),
    bodyMedium = Base.bodyMedium.copy(fontFamily = AppFontFamily),
    bodySmall = Base.bodySmall.copy(fontFamily = AppFontFamily),
    labelLarge = Base.labelLarge.copy(fontFamily = AppFontFamily),
    labelMedium = Base.labelMedium.copy(fontFamily = AppFontFamily),
    labelSmall = Base.labelSmall.copy(fontFamily = AppFontFamily),
)
