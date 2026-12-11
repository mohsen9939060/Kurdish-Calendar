package app.kurdishcalendar.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.kurdishcalendar.R
import app.kurdishcalendar.core.date.KurdishCalendar
import app.kurdishcalendar.core.date.MonthGrid
import app.kurdishcalendar.core.format.formatNumber
import app.kurdishcalendar.core.settings.AppLanguage
import java.time.DayOfWeek
import java.time.LocalDate

/** Month grid with a header (month name, Gregorian span, previous/next buttons). */
@Composable
fun MonthView(
    grid: MonthGrid,
    today: LocalDate,
    selected: LocalDate,
    language: AppLanguage,
    weekStart: DayOfWeek,
    eventCount: (LocalDate) -> Int,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val weekdays = stringArrayResource(R.array.weekdays)
    val weekdaysShort = stringArrayResource(R.array.weekdays_short)
    val kurdishMonths = stringArrayResource(R.array.months_kurdish)
    val gregorianMonths = stringArrayResource(R.array.months_gregorian)
    val todayLabel = stringResource(R.string.today_title)
    val eventsTemplate = stringResource(R.string.events_count_description)

    fun n(value: Int) = formatNumber(value, language)

    val first = grid.firstDate
    val last = grid.lastDate
    val title = "${kurdishMonths[grid.month.month - 1]} ${n(grid.month.year)}"
    val span = when {
        first.year != last.year ->
            "${gregorianMonths[first.monthValue - 1]} ${n(first.year)} \u2013 ${gregorianMonths[last.monthValue - 1]} ${n(last.year)}"
        first.monthValue != last.monthValue ->
            "${gregorianMonths[first.monthValue - 1]} \u2013 ${gregorianMonths[last.monthValue - 1]} ${n(first.year)}"
        else -> "${gregorianMonths[first.monthValue - 1]} ${n(first.year)}"
    }

    // Swipe sideways to change month. In right-to-left layouts the directions are mirrored.
    val layoutDirection = LocalLayoutDirection.current
    val thresholdPx = with(LocalDensity.current) { 64.dp.toPx() }
    val latestPrevious by rememberUpdatedState(onPrevious)
    val latestNext by rememberUpdatedState(onNext)
    val latestCanPrevious by rememberUpdatedState(canGoPrevious)
    val latestCanNext by rememberUpdatedState(canGoNext)
    val swipeModifier = Modifier.pointerInput(layoutDirection, thresholdPx) {
        var total = 0f
        detectHorizontalDragGestures(
            onDragStart = { total = 0f },
            onDragCancel = { total = 0f },
            onDragEnd = {
                val rtl = layoutDirection == LayoutDirection.Rtl
                val towardNext = if (rtl) total > thresholdPx else total < -thresholdPx
                val towardPrevious = if (rtl) total < -thresholdPx else total > thresholdPx
                if (towardNext && latestCanNext) latestNext() else if (towardPrevious && latestCanPrevious) latestPrevious()
            },
            onHorizontalDrag = { change, amount ->
                change.consume()
                total += amount
            },
        )
    }

    Column(modifier.then(swipeModifier)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious, enabled = canGoPrevious, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.month_previous))
            }
            Column(
                Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = span,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            IconButton(onClick = onNext, enabled = canGoNext, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = stringResource(R.string.month_next))
            }
        }
        Spacer(Modifier.height(8.dp))

        // Weekday header: columns follow WeekStart; arrays are Monday-first (DayOfWeek.value - 1).
        val columns = List(7) { weekStart.plus(it.toLong()) }
        Row(Modifier.fillMaxWidth()) {
            columns.forEach { day ->
                val index = day.value - 1
                Text(
                    text = weekdaysShort[index],
                    style = MaterialTheme.typography.labelMedium,
                    color = if (day == DayOfWeek.FRIDAY) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp).semantics { contentDescription = weekdays[index] },
                )
            }
        }

        for (row in 0 until grid.rowCount) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                for (column in 0 until 7) {
                    val dayNumber = row * 7 + column - grid.leadingBlanks + 1
                    if (dayNumber !in 1..grid.length) {
                        Spacer(Modifier.weight(1f).heightIn(min = 52.dp))
                    } else {
                        val date = grid.dateOf(dayNumber)
                        val isToday = date == today
                        val weekday = weekdays[date.dayOfWeek.value - 1]
                        val events = eventCount(date)
                        val kurdish = KurdishCalendar.fromGregorian(date)
                        val description = buildString {
                            append(weekday).append(", ")
                            append(n(kurdish.day)).append(' ').append(kurdishMonths[kurdish.month - 1]).append(' ').append(n(kurdish.year))
                            append(", ")
                            append(n(date.dayOfMonth)).append(' ').append(gregorianMonths[date.monthValue - 1]).append(' ').append(n(date.year))
                            if (isToday) append(", ").append(todayLabel)
                            if (events > 0) append(", ").append(eventsTemplate.format(n(events)))
                        }
                        DayCell(
                            modifier = Modifier.weight(1f),
                            kurdishDay = n(dayNumber),
                            gregorianDay = n(date.dayOfMonth),
                            isToday = isToday,
                            isSelected = date == selected,
                            isFriday = date.dayOfWeek == DayOfWeek.FRIDAY,
                            hasEvents = events > 0,
                            description = description,
                            onClick = { onSelect(date) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * One day cell: big Kurdish day number, small Gregorian number. Today = filled, selected = outlined
 * (shape and fill, not only hue, tell them apart). At least 52dp tall; the whole cell is the touch target.
 */
@Composable
private fun DayCell(
    modifier: Modifier,
    kurdishDay: String,
    gregorianDay: String,
    isToday: Boolean,
    isSelected: Boolean,
    isFriday: Boolean,
    hasEvents: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val numberColor = when {
        isToday -> scheme.onPrimary
        isFriday -> scheme.secondary
        else -> scheme.onBackground
    }
    val smallColor = if (isToday) scheme.onPrimary else scheme.onSurfaceVariant

    Box(
        modifier = modifier
            .padding(2.dp)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (isToday) scheme.primary else Color.Transparent)
            .then(if (isSelected) Modifier.border(2.dp, scheme.onBackground, shape) else Modifier)
            .semantics {
                contentDescription = description
                selected = isSelected
            }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Inner texts are hidden from screen readers; the cell reads the full description instead.
        Column(Modifier.clearAndSetSemantics { }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = kurdishDay, style = MaterialTheme.typography.bodyLarge, color = numberColor)
            Text(text = gregorianDay, style = MaterialTheme.typography.labelSmall, color = smallColor)
            // Dot = this day has entries (shape marker, not only color).
            Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(5.dp)
                    .background(if (hasEvents) (if (isToday) scheme.onPrimary else scheme.primary) else Color.Transparent, CircleShape),
            )
        }
    }
}
