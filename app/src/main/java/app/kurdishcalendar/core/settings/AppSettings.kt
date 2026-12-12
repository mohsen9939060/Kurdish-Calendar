package app.kurdishcalendar.core.settings

/** All user preferences persisted on the device. */
data class AppSettings(
    val language: AppLanguage = AppLanguage.Default,
    val theme: AppTheme = AppTheme.Default,
    /** Days added to the computed Hijri date (moon sighting differs by region), within the allowed range. */
    val hijriOffset: Int = 0,
    val weekStart: WeekStart = WeekStart.Default,
    /** Ids of favorite events (ids of removed events are kept harmlessly). */
    val favorites: Set<String> = emptySet(),
) {
    companion object {
        const val MIN_HIJRI_OFFSET = -2
        const val MAX_HIJRI_OFFSET = 2
        val Default = AppSettings()

        /** Keeps a stored or requested offset inside the allowed range. */
        fun clampHijriOffset(value: Int): Int = value.coerceIn(MIN_HIJRI_OFFSET, MAX_HIJRI_OFFSET)

        /** Returns [current] with [eventId] added, or removed if it is already there. */
        fun toggleFavorite(current: Set<String>, eventId: String): Set<String> =
            if (eventId in current) current - eventId else current + eventId
    }
}
