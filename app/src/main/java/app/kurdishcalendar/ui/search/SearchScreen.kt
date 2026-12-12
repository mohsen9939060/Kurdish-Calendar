package app.kurdishcalendar.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.kurdishcalendar.R
import app.kurdishcalendar.core.events.EventCalendar
import app.kurdishcalendar.core.events.EventDates
import app.kurdishcalendar.core.events.EventFilter
import app.kurdishcalendar.core.events.EventSearch
import app.kurdishcalendar.core.events.EventType
import app.kurdishcalendar.core.events.KurdishEvent
import app.kurdishcalendar.core.format.formatNumber
import app.kurdishcalendar.core.settings.AppLanguage
import app.kurdishcalendar.ui.events.EventCard
import app.kurdishcalendar.ui.events.EventsState
import app.kurdishcalendar.ui.events.labelRes
import java.time.LocalDate

private const val ALL_TYPES_MASK = 0b1111

/** Search and filter screen for events, with favorites and "show on calendar". */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(
    eventsState: EventsState,
    language: AppLanguage,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onRetryEvents: () -> Unit,
    onShowOnCalendar: (LocalDate) -> Unit,
    onBack: () -> Unit,
) {
    // Saved across rotation: plain String, Int bit mask (one bit per EventType) and Boolean.
    var query by rememberSaveable { mutableStateOf("") }
    var typeMask by rememberSaveable { mutableStateOf(ALL_TYPES_MASK) }
    var onlyFavorites by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val today = remember { LocalDate.now() }

    val filter = EventFilter(
        query = query,
        types = EventType.entries.filter { (typeMask shr it.ordinal) and 1 == 1 }.toSet(),
        onlyFavorites = onlyFavorites,
    )
    val results: List<KurdishEvent> = (eventsState as? EventsState.Ready)
        ?.let { EventSearch.filter(it.index.events, filter, favorites) }
        .orEmpty()

    val gregorianMonths = stringArrayResource(R.array.months_gregorian)
    val kurdishMonths = stringArrayResource(R.array.months_kurdish)
    fun n(value: Int) = formatNumber(value, language)
    fun dateLabel(event: KurdishEvent): String {
        val monthName = if (event.calendar == EventCalendar.GREGORIAN) gregorianMonths[event.month - 1] else kurdishMonths[event.month - 1]
        val year = event.year
        return if (year != null) "${n(event.day)} $monthName ${n(year)}" else "${n(event.day)} $monthName"
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Text(
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            label = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.search_clear))
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EventType.entries.forEach { type ->
                val selected = (typeMask shr type.ordinal) and 1 == 1
                FilterChip(
                    selected = selected,
                    onClick = { typeMask = typeMask xor (1 shl type.ordinal) },
                    label = { Text(stringResource(type.labelRes())) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else {
                        null
                    },
                )
            }
            FilterChip(
                selected = onlyFavorites,
                onClick = { onlyFavorites = !onlyFavorites },
                label = { Text(stringResource(R.string.filter_favorites)) },
                leadingIcon = if (onlyFavorites) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else {
                    null
                },
            )
        }

        when (eventsState) {
            EventsState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is EventsState.Error -> Column(Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.events_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = onRetryEvents, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.events_retry))
                }
            }
            is EventsState.Ready -> {
                Text(
                    text = stringResource(R.string.results_count, n(results.size)),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
                if (results.isEmpty()) {
                    Text(
                        text = stringResource(if (onlyFavorites && favorites.isEmpty()) R.string.results_empty_favorites else R.string.results_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(results, key = { it.id }) { event ->
                            Column {
                                Text(
                                    text = dateLabel(event),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(bottom = 4.dp),
                                )
                                EventCard(event, language, event.id in favorites, onToggleFavorite)
                                val next = EventDates.nextOccurrence(event, today)
                                if (next != null) {
                                    TextButton(
                                        onClick = { onShowOnCalendar(next) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(stringResource(R.string.show_on_calendar))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
