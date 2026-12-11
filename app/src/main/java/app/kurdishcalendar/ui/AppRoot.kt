package app.kurdishcalendar.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kurdishcalendar.R
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.ui.events.EventsViewModel
import app.kurdishcalendar.ui.home.HomeScreen
import app.kurdishcalendar.ui.i18n.ProvideAppLanguage
import app.kurdishcalendar.ui.settings.SettingsScreen
import app.kurdishcalendar.ui.settings.SettingsViewModel
import app.kurdishcalendar.ui.theme.KurdishCalendarTheme
import app.kurdishcalendar.ui.theme.paletteFor

private enum class Screen { HOME, SETTINGS }

/**
 * App root: applies the saved theme and language, shows a loading state until settings are read,
 * and switches between screens. [onSystemBarsDark] lets the activity restyle the system bars.
 */
@Composable
fun AppRoot(onSystemBarsDark: (Boolean) -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
    val loaded by viewModel.settings.collectAsStateWithLifecycle()
    val saveFailed by viewModel.saveFailed.collectAsStateWithLifecycle()
    val eventsViewModel: EventsViewModel = viewModel(factory = EventsViewModel.Factory)
    val eventsState by eventsViewModel.state.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }

    // While loading, use defaults so the first frame already has valid colors and strings.
    val current = loaded ?: AppSettings.Default
    val dark = paletteFor(current.theme).isDark
    LaunchedEffect(dark) { onSystemBarsDark(dark) }

    // Registered outside the localized context: BackHandler needs the original activity context.
    BackHandler(enabled = loaded != null && screen == Screen.SETTINGS) { screen = Screen.HOME }

    KurdishCalendarTheme(current.theme) {
        ProvideAppLanguage(current.language) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground,
            ) {
                if (loaded == null) {
                    val loadingText = stringResource(R.string.loading)
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.semantics { contentDescription = loadingText })
                    }
                } else {
                    when (screen) {
                        Screen.HOME -> HomeScreen(
                            language = current.language,
                            hijriOffset = current.hijriOffset,
                            weekStart = current.weekStart,
                            eventsState = eventsState,
                            onRetryEvents = eventsViewModel::retry,
                            onOpenSettings = { screen = Screen.SETTINGS },
                        )
                        Screen.SETTINGS -> SettingsScreen(
                            settings = current,
                            saveFailed = saveFailed,
                            onSelectLanguage = viewModel::selectLanguage,
                            onSelectTheme = viewModel::selectTheme,
                            onSelectWeekStart = viewModel::selectWeekStart,
                            onSelectHijriOffset = viewModel::selectHijriOffset,
                            onBack = { screen = Screen.HOME },
                        )
                    }
                }
            }
        }
    }
}
