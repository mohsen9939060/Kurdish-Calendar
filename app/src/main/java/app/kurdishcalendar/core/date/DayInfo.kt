package app.kurdishcalendar.core.date

import java.time.DayOfWeek
import java.time.LocalDate

/** Everything the app shows about one day, in all calendars. */
data class DayInfo(
    val gregorian: LocalDate,
    val kurdish: KurdishDate,
    val hijri: HijriDate,
    val moon: MoonPhase,
) {
    val weekday: DayOfWeek get() = gregorian.dayOfWeek

    companion object {
        fun of(date: LocalDate): DayInfo = DayInfo(
            gregorian = date,
            kurdish = KurdishCalendar.fromGregorian(date),
            hijri = HijriCalendar.fromGregorian(date),
            moon = MoonCalendar.phaseOn(date),
        )
    }
}
