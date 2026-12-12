package app.kurdishcalendar.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.kurdishcalendar.core.settings.AppLanguage
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.core.settings.AppTheme
import app.kurdishcalendar.core.settings.WeekStart
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Reads and writes user settings. Data never leaves the device. */
class SettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsDataStore

    private object Keys {
        val language = stringPreferencesKey("language")
        val theme = stringPreferencesKey("theme")
        val hijriOffset = intPreferencesKey("hijri_offset")
        val weekStart = stringPreferencesKey("week_start")
        val favorites = stringSetPreferencesKey("favorite_events")
    }

    /** Emits settings on every change. Unreadable storage yields defaults instead of crashing. */
    val settings: Flow<AppSettings> = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            AppSettings(
                language = AppLanguage.fromTag(prefs[Keys.language]),
                theme = AppTheme.fromId(prefs[Keys.theme]),
                hijriOffset = AppSettings.clampHijriOffset(prefs[Keys.hijriOffset] ?: 0),
                weekStart = WeekStart.fromId(prefs[Keys.weekStart]),
                favorites = prefs[Keys.favorites] ?: emptySet(),
            )
        }

    /** Persists the language. Throws [IOException] if the write fails. */
    suspend fun setLanguage(language: AppLanguage) {
        store.edit { it[Keys.language] = language.tag }
    }

    /** Replaces every stored setting in one atomic write (used by restore). Throws [IOException] if it fails. */
    suspend fun restore(settings: AppSettings) {
        store.edit { prefs ->
            prefs[Keys.language] = settings.language.tag
            prefs[Keys.theme] = settings.theme.id
            prefs[Keys.hijriOffset] = AppSettings.clampHijriOffset(settings.hijriOffset)
            prefs[Keys.weekStart] = settings.weekStart.id
            prefs[Keys.favorites] = settings.favorites
        }
    }

    /** Adds or removes an event from the favorites. Throws [IOException] if the write fails. */
    suspend fun toggleFavorite(eventId: String) {
        store.edit { prefs ->
            prefs[Keys.favorites] = AppSettings.toggleFavorite(prefs[Keys.favorites] ?: emptySet(), eventId)
        }
    }

    /** Persists the first day of the week. Throws [IOException] if the write fails. */
    suspend fun setWeekStart(weekStart: WeekStart) {
        store.edit { it[Keys.weekStart] = weekStart.id }
    }

    /** Persists the Hijri day offset (clamped to the allowed range). Throws [IOException] if the write fails. */
    suspend fun setHijriOffset(offset: Int) {
        store.edit { it[Keys.hijriOffset] = AppSettings.clampHijriOffset(offset) }
    }

    /** Persists the theme. Throws [IOException] if the write fails. */
    suspend fun setTheme(theme: AppTheme) {
        store.edit { it[Keys.theme] = theme.id }
    }
}
