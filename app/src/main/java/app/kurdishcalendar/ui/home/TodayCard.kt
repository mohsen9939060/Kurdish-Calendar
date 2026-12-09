package app.kurdishcalendar.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kurdishcalendar.R
import app.kurdishcalendar.core.date.DayInfo
import app.kurdishcalendar.core.date.MoonPhaseKind
import app.kurdishcalendar.core.format.formatNumber
import app.kurdishcalendar.core.settings.AppLanguage

/** Card with the date of one day ([isToday] adds the "today" label) in the Kurdish, Gregorian and Hijri calendars plus the moon phase. */
@Composable
fun TodayCard(info: DayInfo, language: AppLanguage, isToday: Boolean, modifier: Modifier = Modifier) {
    val weekdays = stringArrayResource(R.array.weekdays)
    val kurdishMonths = stringArrayResource(R.array.months_kurdish)
    val gregorianMonths = stringArrayResource(R.array.months_gregorian)
    val hijriMonths = stringArrayResource(R.array.months_hijri)
    val moonNames = stringArrayResource(R.array.moon_phases)

    fun n(value: Int) = formatNumber(value, language)

    val kurdish = info.kurdish
    val gregorian = info.gregorian
    val hijri = info.hijri
    val weekdayText = weekdays[info.weekday.value - 1] // DayOfWeek: Monday = 1
    val kurdishText = "${n(kurdish.day)} ${kurdishMonths[kurdish.month - 1]} ${n(kurdish.year)}"
    val gregorianText = "${n(gregorian.dayOfMonth)} ${gregorianMonths[gregorian.monthValue - 1]} ${n(gregorian.year)}"
    val hijriText = "${n(hijri.day)} ${hijriMonths[hijri.month - 1]} ${n(hijri.year)}"
    val percent = stringResource(R.string.percent_format, n((info.moon.illumination * 100).toInt()))
    val moonText = "${moonNames[moonIndex(info.moon.kind)]} - ${stringResource(R.string.moon_illumination, percent)}"

    Surface(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(Modifier.padding(20.dp)) {
            if (isToday) {
                Text(
                    text = stringResource(R.string.today_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = weekdayText, style = MaterialTheme.typography.titleLarge)
            Text(
                text = kurdishText,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )
            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outline)
            LabeledValue(stringResource(R.string.gregorian_label), gregorianText)
            Spacer(Modifier.height(12.dp))
            LabeledValue(stringResource(R.string.hijri_label), hijriText)
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start) {
                MoonIcon(info.moon, Modifier.size(48.dp))
                Column(Modifier.padding(start = 16.dp)) {
                    Text(
                        text = stringResource(R.string.moon_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(text = moonText, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Text(
                text = stringResource(R.string.calculated_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun moonIndex(kind: MoonPhaseKind): Int = kind.ordinal
