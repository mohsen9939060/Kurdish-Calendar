package app.kurdishcalendar.core.events

import app.kurdishcalendar.core.date.KurdishCalendar
import app.kurdishcalendar.core.date.KurdishDate
import java.time.LocalDate
import java.time.Year

/** Date helpers for recurring events. */
object EventDates {

    /** First date on or after [from] on which [event] is celebrated, or null if none is found nearby. */
    fun nextOccurrence(event: KurdishEvent, from: LocalDate): LocalDate? = when (event.calendar) {
        EventCalendar.GREGORIAN -> (0..8).firstNotNullOfOrNull { offset ->
            val year = from.year + offset
            if (event.month == 2 && event.day == 29 && !Year.isLeap(year.toLong())) {
                null
            } else {
                LocalDate.of(year, event.month, event.day).takeIf { !it.isBefore(from) }
            }
        }
        EventCalendar.KURDISH -> {
            val start = KurdishCalendar.fromGregorian(from)
            (0..8).firstNotNullOfOrNull { offset ->
                val year = start.year + offset
                if (event.day > KurdishCalendar.monthLength(year, event.month)) {
                    null
                } else {
                    KurdishCalendar.toGregorian(KurdishDate(year, event.month, event.day)).takeIf { !it.isBefore(from) }
                }
            }
        }
    }
}
