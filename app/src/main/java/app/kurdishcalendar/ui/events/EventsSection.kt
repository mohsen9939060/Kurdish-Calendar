package app.kurdishcalendar.ui.events

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import app.kurdishcalendar.core.events.Confidence
import app.kurdishcalendar.core.events.EventType
import app.kurdishcalendar.core.events.KurdishEvent
import app.kurdishcalendar.core.format.formatNumber
import app.kurdishcalendar.core.settings.AppLanguage
import java.time.LocalDate

@StringRes
private fun EventType.labelRes(): Int = when (this) {
    EventType.OCCASION -> R.string.event_type_occasion
    EventType.EVENT -> R.string.event_type_event
    EventType.BIRTH -> R.string.event_type_birth
    EventType.DEATH -> R.string.event_type_death
}

/** Lists the entries of [date], or a loading, error or empty message. */
@Composable
fun EventsSection(
    state: EventsState,
    date: LocalDate,
    language: AppLanguage,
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
                        EventItem(event, language)
                        Spacer(Modifier.size(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EventItem(event: KurdishEvent, language: AppLanguage) {
    val typeLabel = stringResource(event.type.labelRes())
    val year = event.year
    val header = if (year != null) "$typeLabel \u00B7 ${formatNumber(year, language)}" else typeLabel
    val source = stringResource(R.string.event_source, displaySource(event.source))
    val confidenceText = when (event.confidence) {
        Confidence.HIGH -> null
        Confidence.MEDIUM -> stringResource(R.string.confidence_medium)
        Confidence.LOW -> stringResource(R.string.confidence_low)
    }

    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(header, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(event.title.forLanguage(language), style = MaterialTheme.typography.titleMedium)
            Text(
                text = event.description.forLanguage(language),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                text = source,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (confidenceText != null) {
                Text(
                    text = confidenceText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Shows only the host of a URL source; other sources are shown as written. */
private fun displaySource(source: String): String =
    if (source.startsWith("http://") || source.startsWith("https://")) {
        source.substringAfter("://").substringBefore('/')
    } else {
        source
    }
