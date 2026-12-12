package app.kurdishcalendar.core.events

import app.kurdishcalendar.core.date.KurdishCalendar
import java.time.LocalDate

/** Fast lookup of the events that fall on a date. Build once, query for every grid cell. */
class EventIndex(val events: List<KurdishEvent>) {
    private val byGregorianDay: Map<Int, List<KurdishEvent>> =
        events.filter { it.calendar == EventCalendar.GREGORIAN }.groupBy { key(it.month, it.day) }
    private val byKurdishDay: Map<Int, List<KurdishEvent>> =
        events.filter { it.calendar == EventCalendar.KURDISH }.groupBy { key(it.month, it.day) }

    val size: Int get() = events.size

    /** Entries of [date], ordered by type (observances first), then year, then id. */
    fun eventsOn(date: LocalDate): List<KurdishEvent> {
        val gregorian = byGregorianDay[key(date.monthValue, date.dayOfMonth)].orEmpty()
        val kurdishDate = KurdishCalendar.fromGregorian(date)
        val kurdish = byKurdishDay[key(kurdishDate.month, kurdishDate.day)].orEmpty()
        if (gregorian.isEmpty() && kurdish.isEmpty()) return emptyList()
        return (gregorian + kurdish).sortedWith(
            compareBy<KurdishEvent>({ it.type.ordinal }, { it.year ?: Int.MAX_VALUE }, { it.id }),
        )
    }

    private fun key(month: Int, day: Int) = month * 100 + day
}
