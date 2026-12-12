package app.kurdishcalendar.data.diagnostics

import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.diagnostics.ReportBuilder
import java.time.Instant

/** Saves uncaught exceptions to disk, then lets Android handle the crash as usual. */
object CrashReporter {
    fun install(repository: DiagnosticsRepository) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                AppLog.e("Crash", "Uncaught exception", error)
                val text = ReportBuilder.formatCrash(
                    time = Instant.now().toString(),
                    threadName = thread.name,
                    stackTrace = error.stackTraceToString(),
                    recent = AppLog.snapshot(),
                )
                repository.saveCrashBlocking(text)
            } catch (ignored: Throwable) {
                // Never fail inside the crash handler.
            }
            previous?.uncaughtException(thread, error)
        }
    }
}
