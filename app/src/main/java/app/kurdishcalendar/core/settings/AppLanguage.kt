package app.kurdishcalendar.core.settings

/** Languages supported by the app UI. [tag] is the BCP-47 code stored in settings. */
enum class AppLanguage(val tag: String, val isRtl: Boolean) {
    /** Sorani Kurdish, Arabic script, right-to-left. */
    CKB("ckb", true),

    /** Kurmanji Kurdish, Latin script, left-to-right. */
    KMR("kmr", false);

    companion object {
        val Default = CKB

        /** Parses a stored tag; unknown or missing values fall back to [Default]. */
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: Default
    }
}
