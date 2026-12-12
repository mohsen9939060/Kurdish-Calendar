package app.kurdishcalendar.ui.events

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kurdishcalendar.R
import app.kurdishcalendar.core.settings.AppLanguage
import java.time.LocalDate

/** Lists the entries of [date], or a loading, error or empty message. */
@Composable
fun EventsSection(
    state: EventsState,
    date: LocalDate,
    language: AppLanguage,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.events_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp).semantics { heading() },
        )
        when (state) {
            EventsState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.events_loading), style = MaterialTheme.typography.bodyMedium)
            }
            is EventsState.Error -> {
                Text(
                    text = stringResource(R.string.events_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.events_retry))
                }
            }
            is EventsState.Ready -> {
                val events = remember(state.index, date) { state.index.eventsOn(date) }
                if (events.isEmpty()) {
                    Text(
                        text = stringResource(R.string.events_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    events.forEach { event ->
                        EventCard(event, language, event.id in favorites, onToggleFavorite)
                        Spacer(Modifier.size(8.dp))
                    }
                }
            }
        }
    }
}
