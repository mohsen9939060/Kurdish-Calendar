package app.kurdishcalendar.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.kurdishcalendar.R
import app.kurdishcalendar.core.date.DayInfo
import app.kurdishcalendar.core.date.KurdishMonth
import app.kurdishcalendar.core.date.MonthGrid
import app.kurdishcalendar.core.settings.AppLanguage
import app.kurdishcalendar.core.settings.WeekStart
import app.kurdishcalendar.ui.calendar.MonthView
import app.kurdishcalendar.ui.events.EventsSection
import app.kurdishcalendar.ui.events.EventsState
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.delay

/**
 * Home screen: month grid, selected-day card and events. The selected day and the shown month are
 * owned by the caller so that other screens (search) can move the calendar.
 */
@Composable
fun HomeScreen(
    language: AppLanguage,
    hijriOffset: Int,
    weekStart: WeekStart,
    eventsState: EventsState,
    favorites: Set<String>,
    selectedEpoch: Long,
    shownIndex: Int,
    onSelectedEpochChange: (Long) -> Unit,
    onShownIndexChange: (Int) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRetryEvents: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val today = rememberToday()
    val currentMonth = KurdishMonth.containing(today)

    val selected = LocalDate.ofEpochDay(selectedEpoch)
    val shown = KurdishMonth.fromIndex(shownIndex.coerceIn(KurdishMonth.MIN.index, KurdishMonth.MAX.index))
    val grid = remember(shown, weekStart) { MonthGrid.create(shown, weekStart.day) }
    val info = remember(selected, hijriOffset) { DayInfo.of(selected, hijriOffset) }
    val showTodayButton = selected != today || shown != currentMonth

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
            Row {
                IconButton(onClick = onOpenSearch, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search_title))
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings_title))
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp),
        ) {
            MonthView(
                grid = grid,
                today = today,
                selected = selected,
                language = language,
                weekStart = weekStart.day,
                eventCount = { date -> (eventsState as? EventsState.Ready)?.index?.eventsOn(date)?.size ?: 0 },
                canGoPrevious = shown.index > KurdishMonth.MIN.index,
                canGoNext = shown.index < KurdishMonth.MAX.index,
                onPrevious = { onShownIndexChange(shown.index - 1) },
                onNext = { onShownIndexChange(shown.index + 1) },
                onSelect = { onSelectedEpochChange(it.toEpochDay()) },
            )
            if (showTodayButton) {
                TextButton(
                    onClick = {
                        onSelectedEpochChange(today.toEpochDay())
                        onShownIndexChange(currentMonth.index)
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.today_title))
                }
            }
            TodayCard(
                info = info,
                language = language,
                isToday = selected == today,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            EventsSection(
                state = eventsState,
                date = selected,
                language = language,
                favorites = favorites,
                onToggleFavorite = onToggleFavorite,
                onRetry = onRetryEvents,
                modifier = Modifier.padding(bottom = 24.dp),
            )
        }
    }
}

/** Today's date; refreshed when the app returns to the foreground and at midnight. */
@Composable
private fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    var tick by remember { mutableIntStateOf(0) }

    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose { }
    }
    LaunchedEffect(tick) {
        val now = LocalDateTime.now()
        val untilMidnight = Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay()).toMillis()
        delay(untilMidnight.coerceAtLeast(1_000L) + 500L)
        today = LocalDate.now()
        tick++ // restart the timer even if the date did not change (clock changes)
    }
    return today
}
