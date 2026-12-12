package app.kurdishcalendar.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import app.kurdishcalendar.core.date.KurdishMonth
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.ui.backup.BackupViewModel
import app.kurdishcalendar.ui.diagnostics.DiagnosticsScreen
import app.kurdishcalendar.ui.diagnostics.DiagnosticsViewModel
import app.kurdishcalendar.ui.events.EventsViewModel
import app.kurdishcalendar.ui.home.HomeScreen
import app.kurdishcalendar.ui.i18n.ProvideAppLanguage
import app.kurdishcalendar.ui.search.SearchScreen
import app.kurdishcalendar.ui.settings.SettingsScreen
import app.kurdishcalendar.ui.settings.SettingsViewModel
import app.kurdishcalendar.ui.theme.KurdishCalendarTheme
import app.kurdishcalendar.ui.theme.paletteFor
import app.kurdishcalendar.ui.update.UpdateViewModel
import java.time.LocalDate

private enum class Screen { HOME, SETTINGS, SEARCH, DIAGNOSTICS }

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
    val backupViewModel: BackupViewModel = viewModel(factory = BackupViewModel.Factory)
    val backupState by backupViewModel.state.collectAsStateWithLifecycle()
    val updateViewModel: UpdateViewModel = viewModel(factory = UpdateViewModel.Factory)
    val updateState by updateViewModel.state.collectAsStateWithLifecycle()
    val diagnosticsViewModel: DiagnosticsViewModel = viewModel(factory = DiagnosticsViewModel.Factory)
    val lastCrash by diagnosticsViewModel.lastCrash.collectAsStateWithLifecycle()
    val eventsState by eventsViewModel.state.collectAsStateWithLifecycle()

    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    // Calendar position lives here so the search screen can move it. Plain Long/Int: saved across rotation.
    var selectedEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var shownIndex by rememberSaveable { mutableStateOf(KurdishMonth.containing(LocalDate.now()).index) }

    // File pickers are registered here, outside the localized context: they need the real activity.
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val settings = loaded
        if (uri != null && settings != null) backupViewModel.exportTo(uri, settings)
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) backupViewModel.restoreFrom(uri)
    }

    // While loading, use defaults so the first frame already has valid colors and strings.
    val current = loaded ?: AppSettings.Default
    val dark = paletteFor(current.theme).isDark
    LaunchedEffect(dark) { onSystemBarsDark(dark) }

    // Registered outside the localized context: BackHandler needs the original activity context.
    BackHandler(enabled = loaded != null && screen != Screen.HOME) {
        screen = if (screen == Screen.DIAGNOSTICS) Screen.SETTINGS else Screen.HOME
    }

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
                            favorites = current.favorites,
                            selectedEpoch = selectedEpoch,
                            shownIndex = shownIndex,
                            onSelectedEpochChange = { selectedEpoch = it },
                            onShownIndexChange = { shownIndex = it },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onRetryEvents = eventsViewModel::retry,
                            onOpenSearch = { screen = Screen.SEARCH },
                            onOpenSettings = { screen = Screen.SETTINGS },
                        )
                        Screen.SEARCH -> SearchScreen(
                            eventsState = eventsState,
                            language = current.language,
                            favorites = current.favorites,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onRetryEvents = eventsViewModel::retry,
                            onShowOnCalendar = { date ->
                                selectedEpoch = date.toEpochDay()
                                shownIndex = KurdishMonth.containing(date).index
                                screen = Screen.HOME
                            },
                            onBack = { screen = Screen.HOME },
                        )
                        Screen.DIAGNOSTICS -> DiagnosticsScreen(
                            settings = current,
                            eventsState = eventsState,
                            lastCrash = lastCrash,
                            onClear = diagnosticsViewModel::clearAll,
                            onBack = { screen = Screen.SETTINGS },
                        )
                        Screen.SETTINGS -> SettingsScreen(
                            settings = current,
                            saveFailed = saveFailed,
                            onSelectLanguage = viewModel::selectLanguage,
                            onSelectTheme = viewModel::selectTheme,
                            onSelectWeekStart = viewModel::selectWeekStart,
                            onSelectHijriOffset = viewModel::selectHijriOffset,
                            backupState = backupState,
                            onExportBackup = { exportLauncher.launch("kurdish-calendar-backup-${LocalDate.now()}.json") },
                            onRestoreConfirmed = { restoreLauncher.launch(arrayOf("*/*")) },
                            onDismissBackupMessage = backupViewModel::dismiss,
                            onOpenDiagnostics = { screen = Screen.DIAGNOSTICS },
                            updatesAvailable = updateViewModel.isAvailable,
                            updateState = updateState,
                            onCheckUpdate = updateViewModel::check,
                            onBack = { screen = Screen.HOME },
                        )
                    }
                }
            }
        }
    }
}
