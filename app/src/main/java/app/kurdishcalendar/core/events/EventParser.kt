package app.kurdishcalendar.core.events

import app.kurdishcalendar.core.json.JsonException
import app.kurdishcalendar.core.json.MiniJson
import java.time.YearMonth

/** The whole events file is unusable (not JSON, wrong schema version, no event list). */
class EventDataException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** [events] are the valid entries; [errors] describe every entry that was skipped. */
data class ParseResult(val events: List<KurdishEvent>, val errors: List<String>)

/**
 * Parses and validates the events JSON (schemaVersion 1). Bad entries are skipped and reported, so
 * one typo never hides all other events.
 */
object EventParser {
    const val SUPPORTED_SCHEMA_VERSION = 1
    private const val MAX_YEAR = 2200

    fun parse(text: String): ParseResult {
        val root = try {
            MiniJson.parse(text)
        } catch (e: JsonException) {
            throw EventDataException("Events file is not valid JSON: ${e.message}", e)
        }
        val obj = root as? Map<*, *> ?: throw EventDataException("Events file root must be an object")
        val version = (obj["schemaVersion"] as? Long)?.toInt()
        if (version != SUPPORTED_SCHEMA_VERSION) {
            throw EventDataException("Unsupported schemaVersion: ${obj["schemaVersion"]}")
        }
        val list = obj["events"] as? List<*> ?: throw EventDataException("Missing 'events' list")

        val events = ArrayList<KurdishEvent>()
        val errors = ArrayList<String>()
        val seenIds = HashSet<String>()
        list.forEachIndexed { index, item ->
            val label = "events[$index]"
            try {
                val map = item as? Map<*, *> ?: throw IllegalArgumentException("not an object")
                val event = parseEvent(map)
                require(seenIds.add(event.id)) { "duplicate id '${event.id}'" }
                events.add(event)
            } catch (e: IllegalArgumentException) {
                errors.add("$label: ${e.message}")
            }
        }
        return ParseResult(events, errors)
    }

    private fun parseEvent(map: Map<*, *>): KurdishEvent {
        val id = text(map, "id")
        require(Regex("[a-z0-9_]+").matches(id)) { "id must use a-z, 0-9 and _ only: '$id'" }
        val type = EventType.fromId(text(map, "type")) ?: throw IllegalArgumentException("unknown type")
        val calendar = EventCalendar.fromId(text(map, "calendar")) ?: throw IllegalArgumentException("unknown calendar")
        val month = int(map, "month")
        val day = int(map, "day")
        require(month in 1..12) { "month out of range: $month" }
        val maxDay = when (calendar) {
            // 2024 is a leap year, so 29 February is accepted.
            EventCalendar.GREGORIAN -> YearMonth.of(2024, month).lengthOfMonth()
            EventCalendar.KURDISH -> if (month <= 6) 31 else 30
        }
        require(day in 1..maxDay) { "day $day invalid for month $month" }

        val year = if (map["year"] == null) null else int(map, "year")
        if (year != null) require(year in 1..MAX_YEAR) { "year out of range: $year" }
        if (type != EventType.OCCASION) require(year != null) { "year is required for type ${type.id}" }

        val source = text(map, "source")
        val confidence = Confidence.fromId(text(map, "confidence")) ?: throw IllegalArgumentException("unknown confidence")
        if (confidence == Confidence.HIGH) {
            require(source.startsWith("http://") || source.startsWith("https://")) { "HIGH confidence needs a URL source" }
        }
        return KurdishEvent(
            id = id,
            type = type,
            calendar = calendar,
            month = month,
            day = day,
            year = year,
            title = localized(map, "title"),
            description = localized(map, "description"),
            source = source,
            confidence = confidence,
        )
    }

    private fun text(map: Map<*, *>, key: String): String {
        val value = map[key] as? String ?: throw IllegalArgumentException("missing text field '$key'")
        require(value.isNotBlank()) { "'$key' is blank" }
        return value
    }

    private fun int(map: Map<*, *>, key: String): Int {
        val value = map[key] as? Long ?: throw IllegalArgumentException("missing integer field '$key'")
        require(value in Int.MIN_VALUE..Int.MAX_VALUE) { "'$key' too large" }
        return value.toInt()
    }

    private fun localized(map: Map<*, *>, key: String): LocalizedText {
        val obj = map[key] as? Map<*, *> ?: throw IllegalArgumentException("missing object '$key'")
        val ckb = obj["ckb"] as? String
        require(!ckb.isNullOrBlank()) { "'$key.ckb' is required" }
        val kmr = obj["kmr"]
        require(kmr == null || kmr is String) { "'$key.kmr' must be text" }
        return LocalizedText(ckb, (kmr as String?)?.takeIf { it.isNotBlank() })
    }
}
