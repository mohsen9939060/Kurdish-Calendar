package app.kurdishcalendar.ui.events

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kurdishcalendar.R
import app.kurdishcalendar.core.events.Confidence
import app.kurdishcalendar.core.events.EventType
import app.kurdishcalendar.core.events.KurdishEvent
import app.kurdishcalendar.core.format.formatNumber
import app.kurdishcalendar.core.settings.AppLanguage

@StringRes
fun EventType.labelRes(): Int = when (this) {
    EventType.OCCASION -> R.string.event_type_occasion
    EventType.EVENT -> R.string.event_type_event
    EventType.BIRTH -> R.string.event_type_birth
    EventType.DEATH -> R.string.event_type_death
}

/** One entry with a favorite toggle (48dp touch target). Shared by the day list and the search results. */
@Composable
fun EventCard(
    event: KurdishEvent,
    language: AppLanguage,
    isFavorite: Boolean,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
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
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = header,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                IconToggleButton(
                    checked = isFavorite,
                    onCheckedChange = { onToggleFavorite(event.id) },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.favorite_label),
                        tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(Modifier.padding(end = 8.dp)) {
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
}

/** Shows only the host of a URL source; other sources are shown as written. */
private fun displaySource(source: String): String =
    if (source.startsWith("http://") || source.startsWith("https://")) {
        source.substringAfter("://").substringBefore('/')
    } else {
        source
    }
