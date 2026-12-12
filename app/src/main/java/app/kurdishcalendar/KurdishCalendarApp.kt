package app.kurdishcalendar

import android.app.Application
import android.util.Log
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.diagnostics.LogLevel
import app.kurdishcalendar.data.backup.BackupFileRepository
import app.kurdishcalendar.data.diagnostics.CrashReporter
import app.kurdishcalendar.data.diagnostics.DiagnosticsRepository
import app.kurdishcalendar.data.events.EventRepository
import app.kurdishcalendar.data.settings.SettingsRepository
import app.kurdishcalendar.data.update.UpdateRepository

/** Application class: owns app-wide singletons (no DI framework needed at this size). */
class KurdishCalendarApp : Application() {
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val eventRepository: EventRepository by lazy { EventRepository(this) }
    val backupFileRepository: BackupFileRepository by lazy { BackupFileRepository(this) }
    val diagnosticsRepository: DiagnosticsRepository by lazy { DiagnosticsRepository(this) }
    val updateRepository: UpdateRepository by lazy { UpdateRepository() }

    override fun onCreate() {
        super.onCreate()
        // Mirror the in-memory log to Logcat and save crashes for the error report.
        AppLog.sink = { entry ->
            val priority = when (entry.level) {
                LogLevel.DEBUG -> Log.DEBUG
                LogLevel.INFO -> Log.INFO
                LogLevel.WARN -> Log.WARN
                LogLevel.ERROR -> Log.ERROR
            }
            Log.println(priority, entry.tag, entry.message)
        }
        CrashReporter.install(diagnosticsRepository)
        AppLog.i("App", "Started version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
    }
}
