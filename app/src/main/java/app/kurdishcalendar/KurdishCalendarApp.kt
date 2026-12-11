package app.kurdishcalendar

import android.app.Application
import app.kurdishcalendar.data.events.EventRepository
import app.kurdishcalendar.data.settings.SettingsRepository

/** Application class: owns app-wide singletons (no DI framework needed at this size). */
class KurdishCalendarApp : Application() {
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val eventRepository: EventRepository by lazy { EventRepository(this) }
}
