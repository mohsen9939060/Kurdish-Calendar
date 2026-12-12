package app.kurdishcalendar.data.update

import app.kurdishcalendar.BuildConfig
import app.kurdishcalendar.core.update.UpdateCheck
import app.kurdishcalendar.core.update.UpdateException
import app.kurdishcalendar.core.update.UpdateProblem
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Asks GitHub for the latest release of this project. This is the ONLY network access in the app and it
 * runs only when the user taps "check for updates".
 */
class UpdateRepository(private val dispatcher: CoroutineDispatcher = Dispatchers.IO) {

    /** Returns the JSON text of the latest release. Throws [UpdateException] with the reason. */
    suspend fun fetchLatestJson(repo: String): String = withContext(dispatcher) {
        val connection = URL(UpdateCheck.apiUrl(repo)).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "Kurdish-Calendar/${BuildConfig.VERSION_NAME}")
            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> readLimited(connection)
                HttpURLConnection.HTTP_NOT_FOUND -> throw UpdateException(UpdateProblem.NO_RELEASE, "No release found")
                HttpURLConnection.HTTP_FORBIDDEN, 429 -> throw UpdateException(UpdateProblem.RATE_LIMIT, "HTTP $code")
                else -> throw UpdateException(UpdateProblem.BAD_RESPONSE, "HTTP $code")
            }
        } catch (e: IOException) {
            throw UpdateException(UpdateProblem.NETWORK, "Network error: ${e.message}")
        } finally {
            connection.disconnect()
        }
    }

    private fun readLimited(connection: HttpURLConnection): String {
        connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
            val out = StringBuilder()
            val buffer = CharArray(4096)
            while (true) {
                val count = reader.read(buffer)
                if (count < 0) break
                if (out.length + count > MAX_CHARS) throw UpdateException(UpdateProblem.BAD_RESPONSE, "Answer too large")
                out.append(buffer, 0, count)
            }
            return out.toString()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 10_000
        const val MAX_CHARS = 256_000
    }
}
