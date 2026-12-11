package app.kurdishcalendar.ui.events

import app.kurdishcalendar.core.events.EventIndex

/** What the events section can show. */
sealed interface EventsState {
    data object Loading : EventsState

    /** [skipped] counts entries that were invalid and left out (see step 9 diagnostics). */
    data class Ready(val index: EventIndex, val skipped: Int) : EventsState

    /** [reason] is a technical English message for the diagnostics page. */
    data class Error(val reason: String) : EventsState
}
