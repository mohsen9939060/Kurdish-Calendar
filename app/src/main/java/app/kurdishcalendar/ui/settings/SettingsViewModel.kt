package app.kurdishcalendar.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kurdishcalendar.KurdishCalendarApp
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.settings.AppLanguage
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.core.settings.AppTheme
import app.kurdishcalendar.core.settings.WeekStart
import app.kurdishcalendar.data.settings.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Holds settings state for the UI. */
class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    /** Current settings, or null while the first read is still loading. */
    val settings: StateFlow<AppSettings?> = repository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _saveFailed = MutableStateFlow(false)

    /** True after a failed write; cleared by the next successful write. */
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    fun selectLanguage(language: AppLanguage) = save { repository.setLanguage(language) }

    fun selectTheme(theme: AppTheme) = save { repository.setTheme(theme) }

    fun toggleFavorite(eventId: String) = save { repository.toggleFavorite(eventId) }

    fun selectWeekStart(weekStart: WeekStart) = save { repository.setWeekStart(weekStart) }

    fun selectHijriOffset(offset: Int) = save { repository.setHijriOffset(offset) }

    private fun save(write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
                _saveFailed.value = false
            } catch (e: IOException) {
                AppLog.e("Settings", "Saving a setting failed", e)
                _saveFailed.value = true
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KurdishCalendarApp
                SettingsViewModel(app.settingsRepository)
            }
        }
    }
}
