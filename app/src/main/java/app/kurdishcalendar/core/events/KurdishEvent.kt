package app.kurdishcalendar.core.events

import app.kurdishcalendar.core.settings.AppLanguage

/** Kind of entry. The declaration order is also the display order within one day. */
enum class EventType(val id: String) {
    OCCASION("occasion"), // yearly observance (e.g. Newroz)
    EVENT("event"), // historical event
    BIRTH("birth"), // birth of a notable person
    DEATH("death"); // death of a notable person

    companion object {
        fun fromId(id: String?): EventType? = entries.firstOrNull { it.id == id }
    }
}

/** Calendar in which [KurdishEvent.month] and [KurdishEvent.day] are written. */
enum class EventCalendar(val id: String) {
    GREGORIAN("gregorian"),
    KURDISH("kurdish");

    companion object {
        fun fromId(id: String?): EventCalendar? = entries.firstOrNull { it.id == id }
    }
}

/**
 * How well the entry is verified. HIGH: checked against the cited source. MEDIUM: widely documented
 * but not re-checked against the cited source yet. LOW: uncertain, needs review.
 */
enum class Confidence(val id: String) {
    HIGH("high"), MEDIUM("medium"), LOW("low");

    companion object {
        fun fromId(id: String?): Confidence? = entries.firstOrNull { it.id == id }
    }
}

/** Text in Sorani ([ckb], required) and optionally Kurmanji ([kmr]); missing Kurmanji falls back to Sorani. */
data class LocalizedText(val ckb: String, val kmr: String? = null) {
    fun forLanguage(language: AppLanguage): String =
        if (language == AppLanguage.KMR && !kmr.isNullOrBlank()) kmr else ckb
}

/**
 * One recurring entry. It is shown every year on [month]/[day] of [calendar].
 * [year] is the Gregorian year it happened (null for pure observances).
 */
data class KurdishEvent(
    val id: String,
    val type: EventType,
    val calendar: EventCalendar,
    val month: Int,
    val day: Int,
    val year: Int?,
    val title: LocalizedText,
    val description: LocalizedText,
    val source: String,
    val confidence: Confidence,
)
