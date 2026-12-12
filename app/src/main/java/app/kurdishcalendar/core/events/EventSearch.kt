package app.kurdishcalendar.core.events

import java.text.Normalizer

/** User-selected filter for the events list. */
data class EventFilter(
    val query: String = "",
    val types: Set<EventType> = EventType.entries.toSet(),
    val onlyFavorites: Boolean = false,
)

/** Text search and filtering of events. Pure Kotlin, no Android classes. */
object EventSearch {

    /**
     * Makes text comparable: lower case, Latin accents removed (ê -> e), Arabic marks removed,
     * Arabic-Indic digits turned into ASCII digits and similar Kurdish/Arabic letters unified,
     * so a query typed with a different keyboard still finds the entry.
     */
    fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
        val out = StringBuilder(decomposed.length)
        for (original in decomposed) {
            val c = when (original) {
                in '\u0660'..'\u0669' -> '0' + (original - '\u0660')
                in '\u06F0'..'\u06F9' -> '0' + (original - '\u06F0')
                else -> original
            }
            if (c == '\u200C' || c == '\u200D' || c == '\u0640') continue // joiners and kashida
            if (Character.getType(c) == Character.NON_SPACING_MARK.toInt()) continue // accents, harakat
            out.append(unifyLetter(c))
        }
        return out.toString().lowercase().trim()
    }

    private fun unifyLetter(c: Char): Char = when (c) {
        '\u064A', '\u06CC', '\u06CE', '\u0649' -> '\u06CC' // ي ی ێ ى -> ی
        '\u0643', '\u06A9' -> '\u06A9' // ك ک -> ک
        '\u0647', '\u06D5', '\u06BE' -> '\u0647' // ه ە ھ -> ه
        '\u06C6' -> '\u0648' // ۆ -> و
        '\u06B5' -> '\u0644' // ڵ -> ل
        '\u0695' -> '\u0631' // ڕ -> ر
        else -> c
    }

    private fun haystack(event: KurdishEvent): String = normalize(
        listOfNotNull(
            event.title.ckb, event.title.kmr, event.description.ckb, event.description.kmr, event.year?.toString(),
        ).joinToString(" "),
    )

    /** Events that match [filter], ordered by calendar month and day, then year. Every query word must match. */
    fun filter(events: List<KurdishEvent>, filter: EventFilter, favorites: Set<String>): List<KurdishEvent> {
        val words = normalize(filter.query).split(' ').filter { it.isNotBlank() }
        return events
            .asSequence()
            .filter { it.type in filter.types }
            .filter { !filter.onlyFavorites || it.id in favorites }
            .filter { event ->
                if (words.isEmpty()) true else haystack(event).let { text -> words.all { text.contains(it) } }
            }
            .sortedWith(compareBy({ it.calendar.ordinal }, { it.month }, { it.day }, { it.year ?: 0 }, { it.id }))
            .toList()
    }
}
