package app.kurdishcalendar.core.backup

import app.kurdishcalendar.core.json.JsonException
import app.kurdishcalendar.core.json.MiniJson
import app.kurdishcalendar.core.settings.AppLanguage
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.core.settings.AppTheme
import app.kurdishcalendar.core.settings.WeekStart

/** Why a backup file was rejected. */
enum class BackupError { NOT_A_BACKUP, NEWER_VERSION, INVALID_CONTENT, TOO_LARGE }

class BackupException(val error: BackupError, message: String) : Exception(message)

/**
 * Backup file format: one JSON object with the format name, a schema version and the user data
 * (settings and favorites). Restoring replaces all stored settings.
 */
object BackupCodec {
    const val FORMAT = "kurdish-calendar-backup"
    const val SCHEMA_VERSION = 1
    const val MAX_CHARS = 1_000_000
    const val MAX_FAVORITES = 5000
    private val favoriteId = Regex("[a-z0-9_]{1,100}")

    fun encode(settings: AppSettings, appVersion: String, createdAt: String): String {
        val data = linkedMapOf<String, Any?>(
            "format" to FORMAT,
            "schemaVersion" to SCHEMA_VERSION,
            "appVersion" to appVersion,
            "createdAt" to createdAt,
            "settings" to linkedMapOf<String, Any?>(
                "language" to settings.language.tag,
                "theme" to settings.theme.id,
                "hijriOffset" to settings.hijriOffset,
                "weekStart" to settings.weekStart.id,
                "favorites" to settings.favorites.sorted(),
            ),
        )
        return MiniJson.stringify(data)
    }

    /** Parses and validates [text]. Missing settings keep their defaults; wrong values are rejected. */
    fun decode(text: String): AppSettings {
        if (text.length > MAX_CHARS) throw BackupException(BackupError.TOO_LARGE, "Backup is too large")
        val root = try {
            MiniJson.parse(text)
        } catch (e: JsonException) {
            throw BackupException(BackupError.NOT_A_BACKUP, "Not valid JSON: ${e.message}")
        }
        val obj = root as? Map<*, *> ?: throw BackupException(BackupError.NOT_A_BACKUP, "Root is not an object")
        if (obj["format"] != FORMAT) throw BackupException(BackupError.NOT_A_BACKUP, "Wrong format name")
        val version = obj["schemaVersion"] as? Long ?: throw BackupException(BackupError.NOT_A_BACKUP, "No schemaVersion")
        if (version > SCHEMA_VERSION) throw BackupException(BackupError.NEWER_VERSION, "Backup schema $version is newer")
        if (version < 1) throw BackupException(BackupError.NOT_A_BACKUP, "Invalid schemaVersion $version")

        val s = obj["settings"] as? Map<*, *> ?: throw invalid("missing 'settings' object")
        val defaults = AppSettings.Default
        return AppSettings(
            language = pick(s, "language", AppLanguage.entries, { it.tag }, defaults.language),
            theme = pick(s, "theme", AppTheme.entries, { it.id }, defaults.theme),
            hijriOffset = hijriOffset(s, defaults.hijriOffset),
            weekStart = pick(s, "weekStart", WeekStart.entries, { it.id }, defaults.weekStart),
            favorites = favorites(s),
        )
    }

    private fun invalid(message: String) = BackupException(BackupError.INVALID_CONTENT, message)

    private fun <T> pick(map: Map<*, *>, key: String, options: List<T>, id: (T) -> String, default: T): T {
        if (!map.containsKey(key)) return default
        val value = map[key] as? String ?: throw invalid("'$key' must be text")
        return options.firstOrNull { id(it) == value } ?: throw invalid("unknown $key '$value'")
    }

    private fun hijriOffset(map: Map<*, *>, default: Int): Int {
        if (!map.containsKey("hijriOffset")) return default
        val value = map["hijriOffset"] as? Long ?: throw invalid("'hijriOffset' must be an integer")
        if (value < AppSettings.MIN_HIJRI_OFFSET || value > AppSettings.MAX_HIJRI_OFFSET) {
            throw invalid("'hijriOffset' out of range: $value")
        }
        return value.toInt()
    }

    private fun favorites(map: Map<*, *>): Set<String> {
        if (!map.containsKey("favorites")) return emptySet()
        val list = map["favorites"] as? List<*> ?: throw invalid("'favorites' must be a list")
        if (list.size > MAX_FAVORITES) throw invalid("too many favorites: ${list.size}")
        val result = LinkedHashSet<String>()
        for (item in list) {
            val id = item as? String ?: throw invalid("favorite ids must be text")
            if (!favoriteId.matches(id)) throw invalid("invalid favorite id '$id'")
            result.add(id)
        }
        return result
    }
}
