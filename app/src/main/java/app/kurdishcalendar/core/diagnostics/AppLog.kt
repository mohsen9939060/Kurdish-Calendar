package app.kurdishcalendar.core.diagnostics

enum class LogLevel(val letter: Char) { DEBUG('D'), INFO('I'), WARN('W'), ERROR('E') }

data class LogEntry(val timeMillis: Long, val level: LogLevel, val tag: String, val message: String)

/**
 * Small in-memory log (the last [MAX_ENTRIES] lines) used by the error report. It never stores
 * personal data: callers log technical facts only. [sink] lets the Android layer mirror lines to Logcat.
 */
object AppLog {
    const val MAX_ENTRIES = 200
    const val MAX_MESSAGE_CHARS = 500

    private val lock = Any()
    private val entries = ArrayDeque<LogEntry>()

    @Volatile
    var sink: ((LogEntry) -> Unit)? = null

    @Volatile
    var clock: () -> Long = { System.currentTimeMillis() }

    fun log(level: LogLevel, tag: String, message: String, error: Throwable? = null) {
        val text = if (error == null) message else "$message | ${error::class.java.name}: ${error.message}"
        val entry = LogEntry(clock(), level, tag, text.take(MAX_MESSAGE_CHARS))
        synchronized(lock) {
            entries.addLast(entry)
            while (entries.size > MAX_ENTRIES) entries.removeFirst()
        }
        sink?.invoke(entry)
    }

    fun d(tag: String, message: String) = log(LogLevel.DEBUG, tag, message)
    fun i(tag: String, message: String) = log(LogLevel.INFO, tag, message)
    fun w(tag: String, message: String, error: Throwable? = null) = log(LogLevel.WARN, tag, message, error)
    fun e(tag: String, message: String, error: Throwable? = null) = log(LogLevel.ERROR, tag, message, error)

    /** Copy of the current lines, oldest first. */
    fun snapshot(): List<LogEntry> = synchronized(lock) { entries.toList() }

    fun clear() = synchronized(lock) { entries.clear() }
}
