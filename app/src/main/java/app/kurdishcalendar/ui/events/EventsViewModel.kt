package app.kurdishcalendar.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kurdishcalendar.KurdishCalendarApp
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.events.EventDataException
import app.kurdishcalendar.core.events.EventIndex
import app.kurdishcalendar.data.events.EventRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Loads the events once and exposes the result; [retry] reloads after an error. */
class EventsViewModel(private val repository: EventRepository) : ViewModel() {
    private val _state = MutableStateFlow<EventsState>(EventsState.Loading)
    val state: StateFlow<EventsState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        _state.value = EventsState.Loading
        viewModelScope.launch {
            _state.value = try {
                val result = repository.load()
                AppLog.i("Events", "Loaded ${result.events.size} entries, ${result.errors.size} skipped")
                EventsState.Ready(EventIndex(result.events), result.errors.size)
            } catch (e: IOException) {
                AppLog.e("Events", "Cannot read events file", e)
                EventsState.Error("Cannot read events file: ${e.message}")
            } catch (e: EventDataException) {
                AppLog.e("Events", "Events file is unusable", e)
                EventsState.Error(e.message ?: "Invalid events file")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KurdishCalendarApp
                EventsViewModel(app.eventRepository)
            }
        }
    }
}
