package app.kurdishcalendar.core.backup

import app.kurdishcalendar.core.json.MiniJson
import app.kurdishcalendar.core.settings.AppLanguage
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.core.settings.AppTheme
import app.kurdishcalendar.core.settings.WeekStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class BackupCodecTest {
    private val full = AppSettings(AppLanguage.KMR, AppTheme.ZAGROS, -2, WeekStart.MONDAY, setOf("newroz", "hawar_first_issue"))

    private fun rejects(text: String, expected: BackupError) {
        try {
            BackupCodec.decode(text)
            fail("should reject: $text")
        } catch (e: BackupException) {
            assertEquals(e.message.orEmpty(), expected, e.error)
        }
    }

    private fun backup(settings: String, version: Int = 1, format: String = BackupCodec.FORMAT) =
        """{"format":"$format","schemaVersion":$version,"settings":$settings}"""

    @Test
    fun roundTripKeepsEverything() {
        val text = BackupCodec.encode(full, "0.9.0", "2026-12-12T10:00:00Z")
        assertEquals(full, BackupCodec.decode(text))
        assertTrue(text.contains("\"appVersion\": \"0.9.0\""))
    }

    @Test
    fun defaultsRoundTripAndEmptyFavorites() {
        val text = BackupCodec.encode(AppSettings.Default, "0.9.0", "x")
        assertEquals(AppSettings.Default, BackupCodec.decode(text))
    }

    @Test
    fun encodedFileIsValidJsonWithExpectedKeys() {
        val parsed = MiniJson.parse(BackupCodec.encode(full, "0.9.0", "t")) as Map<*, *>
        assertEquals(BackupCodec.FORMAT, parsed["format"])
        assertEquals(1L, parsed["schemaVersion"])
        val settings = parsed["settings"] as Map<*, *>
        assertEquals("kmr", settings["language"])
        assertEquals(listOf("hawar_first_issue", "newroz"), settings["favorites"]) // sorted
    }

    @Test
    fun missingSettingsKeepDefaults() {
        assertEquals(AppSettings.Default, BackupCodec.decode(backup("{}")))
        assertEquals(AppSettings.Default.copy(theme = AppTheme.SHAW), BackupCodec.decode(backup("""{"theme":"shaw"}""")))
    }

    @Test
    fun rejectsFilesThatAreNotBackups() {
        rejects("", BackupError.NOT_A_BACKUP)
        rejects("not json", BackupError.NOT_A_BACKUP)
        rejects("[]", BackupError.NOT_A_BACKUP)
        rejects("""{"schemaVersion":1,"settings":{}}""", BackupError.NOT_A_BACKUP)
        rejects(backup("{}", format = "other"), BackupError.NOT_A_BACKUP)
        rejects("""{"format":"${BackupCodec.FORMAT}","settings":{}}""", BackupError.NOT_A_BACKUP)
        rejects(backup("{}", version = 0), BackupError.NOT_A_BACKUP)
    }

    @Test
    fun rejectsNewerVersionAndOversizeFiles() {
        rejects(backup("{}", version = 2), BackupError.NEWER_VERSION)
        rejects(" ".repeat(BackupCodec.MAX_CHARS + 1), BackupError.TOO_LARGE)
    }

    @Test
    fun rejectsInvalidValues() {
        rejects("""{"format":"${BackupCodec.FORMAT}","schemaVersion":1}""", BackupError.INVALID_CONTENT)
        rejects(backup("""{"language":"xx"}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"language":5}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"theme":"purple"}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"weekStart":"friday"}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"hijriOffset":3}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"hijriOffset":"1"}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"hijriOffset":1.5}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"favorites":"newroz"}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"favorites":[1]}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"favorites":["Bad Id"]}"""), BackupError.INVALID_CONTENT)
        rejects(backup("""{"favorites":["${"a".repeat(101)}"]}"""), BackupError.INVALID_CONTENT)
    }

    @Test
    fun rejectsTooManyFavorites() {
        val ids = (0..BackupCodec.MAX_FAVORITES).joinToString(",") { "\"id$it\"" }
        rejects(backup("""{"favorites":[$ids]}"""), BackupError.INVALID_CONTENT)
    }

    @Test
    fun duplicateFavoritesCollapse() {
        val s = BackupCodec.decode(backup("""{"favorites":["a","a","b"]}"""))
        assertEquals(setOf("a", "b"), s.favorites)
    }
}
