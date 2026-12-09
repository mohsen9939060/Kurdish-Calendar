package app.kurdishcalendar.core.settings

/** All user preferences persisted on the device. */
data class AppSettings(
    val language: AppLanguage = AppLanguage.Default,
    val theme: AppTheme = AppTheme.Default,
) {
    companion object {
        val Default = AppSettings()
    }
}
