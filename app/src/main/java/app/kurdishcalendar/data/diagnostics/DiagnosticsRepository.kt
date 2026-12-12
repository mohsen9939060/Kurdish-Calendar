package app.kurdishcalendar.data.diagnostics

import android.content.Context
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Keeps the text of the last crash in the app's private storage (never leaves the device by itself). */
class DiagnosticsRepository(
    context: Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val file = File(context.applicationContext.filesDir, "last_crash.txt")

    /** Called from the crash handler: must be fast and must never throw. */
    fun saveCrashBlocking(text: String) {
        try {
            file.writeText(text.take(MAX_CHARS), Charsets.UTF_8)
        } catch (ignored: IOException) {
            // Nothing else can be done while the app is crashing.
        }
    }

    /** The last saved crash text, or null if there is none or it cannot be read. */
    suspend fun lastCrash(): String? = withContext(dispatcher) {
        try {
            if (file.exists()) file.readText(Charsets.UTF_8).ifBlank { null } else null
        } catch (e: IOException) {
            null
        }
    }

    suspend fun clearCrash() = withContext(dispatcher) {
        file.delete()
        Unit
    }

    private companion object {
        const val MAX_CHARS = 20_000
    }
}
