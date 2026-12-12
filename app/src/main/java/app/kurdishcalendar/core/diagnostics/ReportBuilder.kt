package app.kurdishcalendar.core.diagnostics

import app.kurdishcalendar.core.settings.AppSettings
import java.time.Instant

data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val androidRelease: String,
    val sdkInt: Int,
    val locale: String,
)

/** Everything that goes into the report. [eventsStatus] is a short technical sentence. */
data class ReportInput(
    val versionName: String,
    val versionCode: Int,
    val device: DeviceInfo,
    val settings: AppSettings,
    val eventsStatus: String,
    val log: List<LogEntry>,
    val lastCrash: String?,
    val generatedAt: String,
)

/** Builds the plain-text report that the user copies and sends. English on purpose (for developers). */
object ReportBuilder {
    const val MAX_CHARS = 30_000
    const val MAX_CRASH_CHARS = 8_000

    fun build(input: ReportInput): String {
        val crash = input.lastCrash?.let { if (it.length > MAX_CRASH_CHARS) it.take(MAX_CRASH_CHARS) + "\n[crash text truncated]" else it }
        val head = buildString {
            appendLine("# Kurdish-Calendar error report")
            appendLine("Generated: ${input.generatedAt}")
            appendLine()
            appendLine("## App")
            appendLine("Version: ${input.versionName} (code ${input.versionCode})")
            appendLine()
            appendLine("## Device")
            appendLine("Android ${input.device.androidRelease} (SDK ${input.device.sdkInt}), ${input.device.manufacturer} ${input.device.model}")
            appendLine("System locale: ${input.device.locale}")
            appendLine()
            appendLine("## Settings")
            // Favorites are reported as a count only (no personal choices in the report).
            appendLine(
                "language=${input.settings.language.tag} theme=${input.settings.theme.id} " +
                    "weekStart=${input.settings.weekStart.id} hijriOffset=${input.settings.hijriOffset} " +
                    "favorites=${input.settings.favorites.size}",
            )
            appendLine()
            appendLine("## Events")
            appendLine(input.eventsStatus)
            appendLine()
            appendLine("## Last crash")
            appendLine(crash ?: "(none)")
            appendLine()
            appendLine("## Recent log (oldest first)")
        }

        // Drop the oldest log lines until the report fits.
        val lines = input.log.map(::formatLine)
        var start = 0
        while (start < lines.size && head.length + lines.drop(start).sumOf { it.length + 1 } > MAX_CHARS) start++
        val kept = lines.drop(start)
        val body = buildString {
            if (start > 0) appendLine("[$start older lines omitted]")
            if (kept.isEmpty() && start == 0) appendLine("(empty)")
            kept.forEach { appendLine(it) }
        }
        val report = head + body
        return if (report.length > MAX_CHARS) report.take(MAX_CHARS) + "\n[report truncated]" else report
    }

    private fun formatLine(entry: LogEntry): String =
        "${Instant.ofEpochMilli(entry.timeMillis)} ${entry.level.letter}/${entry.tag}: ${entry.message}"

    /** Text saved to disk when the app crashes: time, thread, stack trace and the last log lines. */
    fun formatCrash(time: String, threadName: String, stackTrace: String, recent: List<LogEntry>): String = buildString {
        appendLine("Time: $time")
        appendLine("Thread: $threadName")
        appendLine(stackTrace.take(MAX_CRASH_CHARS))
        if (recent.isNotEmpty()) {
            appendLine("Last log lines:")
            recent.takeLast(30).forEach { appendLine(formatLine(it)) }
        }
    }
}
