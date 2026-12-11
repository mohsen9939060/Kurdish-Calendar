package app.kurdishcalendar.core.settings

import java.time.DayOfWeek

/** First column of the week in the month grid. [id] is stored in settings. */
enum class WeekStart(val id: String, val day: DayOfWeek) {
    SATURDAY("saturday", DayOfWeek.SATURDAY),
    SUNDAY("sunday", DayOfWeek.SUNDAY),
    MONDAY("monday", DayOfWeek.MONDAY);

    companion object {
        val Default = SATURDAY

        fun fromId(id: String?): WeekStart = entries.firstOrNull { it.id == id } ?: Default
    }
}
