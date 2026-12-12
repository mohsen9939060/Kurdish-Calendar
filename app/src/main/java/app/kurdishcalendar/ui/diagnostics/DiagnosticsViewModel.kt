package app.kurdishcalendar.ui.diagnostics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kurdishcalendar.KurdishCalendarApp
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.data.diagnostics.DiagnosticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Holds the saved crash text (if any) and clears diagnostics data. */
class DiagnosticsViewModel(private val repository: DiagnosticsRepository) : ViewModel() {
    private val _lastCrash = MutableStateFlow<String?>(null)
    val lastCrash: StateFlow<String?> = _lastCrash.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch { _lastCrash.value = repository.lastCrash() }
    }

    /** Removes the in-memory log and the saved crash. */
    fun clearAll() {
        AppLog.clear()
        viewModelScope.launch {
            repository.clearCrash()
            _lastCrash.value = null
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KurdishCalendarApp
                DiagnosticsViewModel(app.diagnosticsRepository)
            }
        }
    }
}
