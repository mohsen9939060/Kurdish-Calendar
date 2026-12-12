package app.kurdishcalendar.data.events

import android.content.Context
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.events.EventParser
import app.kurdishcalendar.core.events.ParseResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Loads the bundled events file (assets/events/events.json). Works fully offline. */
class EventRepository(
    private val context: Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    /**
     * Reads and parses the file. Throws [java.io.IOException] if it cannot be read and
     * [app.kurdishcalendar.core.events.EventDataException] if it is unusable. Single bad entries are
     * skipped and listed in [ParseResult.errors].
     */
    suspend fun load(): ParseResult = withContext(dispatcher) {
        val text = context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val result = EventParser.parse(text)
        result.errors.forEach { AppLog.w(TAG, it) }
        result
    }

    private companion object {
        const val ASSET_PATH = "events/events.json"
        const val TAG = "EventRepository"
    }
}
