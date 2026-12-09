package app.kurdishcalendar.core.settings

/** The five app themes. [id] is stored in settings and must never change once released. */
enum class AppTheme(val id: String) {
    NEWROZ("newroz"), // light, green/red
    XOR("xor"), // light, warm sun
    EZMAN("ezman"), // light, sky blue
    SHAW("shaw"), // dark, calm dark gray
    ZAGROS("zagros"); // dark, indigo mountain dusk

    companion object {
        val Default = NEWROZ

        /** Parses a stored id; unknown or missing values fall back to [Default]. */
        fun fromId(id: String?): AppTheme = entries.firstOrNull { it.id == id } ?: Default
    }
}
