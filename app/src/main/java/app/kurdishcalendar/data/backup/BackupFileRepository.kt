package app.kurdishcalendar.data.backup

import android.content.Context
import android.net.Uri
import app.kurdishcalendar.core.backup.BackupCodec
import app.kurdishcalendar.core.backup.BackupError
import app.kurdishcalendar.core.backup.BackupException
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads and writes backup files chosen by the user through the system file picker (Storage Access
 * Framework), so the app needs no storage permission.
 */
class BackupFileRepository(
    private val context: Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    /** Writes [text] to [uri], replacing its content. Throws [IOException] on failure. */
    suspend fun write(uri: Uri, text: String) = withContext(dispatcher) {
        val stream = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open the file for writing")
        stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
    }

    /**
     * Reads the text of [uri]. Throws [IOException] if it cannot be read and [BackupException]
     * (TOO_LARGE) if it is bigger than [BackupCodec.MAX_CHARS], without loading the rest.
     */
    suspend fun read(uri: Uri): String = withContext(dispatcher) {
        val stream = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open the file for reading")
        stream.bufferedReader(Charsets.UTF_8).use { reader ->
            val out = StringBuilder()
            val buffer = CharArray(8192)
            while (true) {
                val count = reader.read(buffer)
                if (count < 0) break
                if (out.length + count > BackupCodec.MAX_CHARS) {
                    throw BackupException(BackupError.TOO_LARGE, "Backup is too large")
                }
                out.append(buffer, 0, count)
            }
            out.toString()
        }
    }
}
