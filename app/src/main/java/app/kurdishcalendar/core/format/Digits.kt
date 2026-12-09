package app.kurdishcalendar.core.format

import app.kurdishcalendar.core.settings.AppLanguage

/** Formats a number with the digits of [language]: Arabic-Indic for Sorani, Latin for Kurmanji. */
fun formatNumber(value: Int, language: AppLanguage): String = localizeDigits(value.toString(), language)

/** Replaces ASCII digits in [text] with the digits of [language]. */
fun localizeDigits(text: String, language: AppLanguage): String {
    if (language != AppLanguage.CKB) return text
    return buildString(text.length) {
        for (c in text) append(if (c in '0'..'9') '\u0660' + (c - '0') else c)
    }
}
