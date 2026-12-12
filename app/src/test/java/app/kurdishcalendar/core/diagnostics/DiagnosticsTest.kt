package app.kurdishcalendar.core.diagnostics

import app.kurdishcalendar.core.settings.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLogTest {
    private fun reset() {
        AppLog.clear()
        AppLog.sink = null
        AppLog.clock = { 1_000L }
    }

    @Test
    fun keepsOnlyTheNewestEntriesInOrder() {
        reset()
        repeat(AppLog.MAX_ENTRIES + 25) { AppLog.i("T", "line $it") }
        val lines = AppLog.snapshot()
        assertEquals(AppLog.MAX_ENTRIES, lines.size)
        assertEquals("line 25", lines.first().message)
        assertEquals("line ${AppLog.MAX_ENTRIES + 24}", lines.last().message)
        reset()
    }

    @Test
    fun truncatesLongMessagesAndDescribesErrors() {
        reset()
        AppLog.e("T", "x".repeat(2000))
        assertEquals(AppLog.MAX_MESSAGE_CHARS, AppLog.snapshot().single().message.length)
        AppLog.clear()
        AppLog.w("T", "failed", IllegalStateException("boom"))
        val message = AppLog.snapshot().single().message
        assertTrue(message, message.startsWith("failed | java.lang.IllegalStateException: boom"))
        reset()
    }

    @Test
    fun sinkReceivesEveryLineAndClearEmpties() {
        reset()
        val seen = mutableListOf<LogEntry>()
        AppLog.sink = { seen.add(it) }
        AppLog.d("A", "one")
        AppLog.e("B", "two")
        assertEquals(listOf("one", "two"), seen.map { it.message })
        assertEquals(listOf(LogLevel.DEBUG, LogLevel.ERROR), seen.map { it.level })
        AppLog.clear()
        assertEquals(0, AppLog.snapshot().size)
        reset()
    }
}

class ReportBuilderTest {
    private val device = DeviceInfo("Google", "Pixel 7", "14", 34, "en-US")

    private fun input(log: List<LogEntry> = emptyList(), crash: String? = null, favorites: Set<String> = emptySet()) = ReportInput(
        versionName = "0.10.0",
        versionCode = 11,
        device = device,
        settings = AppSettings.Default.copy(favorites = favorites),
        eventsStatus = "ready: 49 entries, 0 skipped",
        log = log,
        lastCrash = crash,
        generatedAt = "2026-12-12T10:00:00Z",
    )

    @Test
    fun containsAllSectionsAndFacts() {
        val report = ReportBuilder.build(input(listOf(LogEntry(0L, LogLevel.ERROR, "Events", "load failed"))))
        listOf("## App", "## Device", "## Settings", "## Events", "## Last crash", "## Recent log").forEach {
            assertTrue("missing $it", report.contains(it))
        }
        assertTrue(report.contains("Version: 0.10.0 (code 11)"))
        assertTrue(report.contains("Android 14 (SDK 34), Google Pixel 7"))
        assertTrue(report.contains("language=ckb theme=newroz weekStart=saturday hijriOffset=0 favorites=0"))
        assertTrue(report.contains("ready: 49 entries, 0 skipped"))
        assertTrue(report.contains("1970-01-01T00:00:00Z E/Events: load failed"))
        assertTrue(report.contains("(none)"))
    }

    @Test
    fun doesNotLeakFavoriteIds() {
        val report = ReportBuilder.build(input(favorites = setOf("secret_choice", "other")))
        assertTrue(report.contains("favorites=2"))
        assertTrue(!report.contains("secret_choice"))
    }

    @Test
    fun staysUnderTheSizeLimitByDroppingOldestLines() {
        val log = (0 until 200).map { LogEntry(it * 1000L, LogLevel.WARN, "T", "message number $it " + "y".repeat(400)) }
        val report = ReportBuilder.build(input(log, crash = "c".repeat(50_000)))
        assertTrue("size ${report.length}", report.length <= ReportBuilder.MAX_CHARS + 30)
        assertTrue(report.contains("[crash text truncated]"))
        assertTrue(report.contains("older lines omitted"))
        assertTrue(report.contains("message number 199"))
    }

    @Test
    fun crashTextHasStackAndRecentLogLines() {
        val recent = (1..40).map { LogEntry(0L, LogLevel.INFO, "T", "recent $it") }
        val text = ReportBuilder.formatCrash("2026-12-12T10:00:00Z", "main", "java.lang.RuntimeException: x\n\tat a.B.c(B.kt:1)", recent)
        assertTrue(text.contains("Thread: main"))
        assertTrue(text.contains("RuntimeException"))
        assertTrue(text.contains("recent 40"))
        assertTrue(!text.contains("recent 10\n")) // only the last 30 lines are kept
    }
}
