package app.kurdishcalendar.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kurdishcalendar.BuildConfig
import app.kurdishcalendar.R
import app.kurdishcalendar.core.format.formatNumber
import app.kurdishcalendar.core.settings.AppLanguage
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.core.settings.AppTheme
import app.kurdishcalendar.core.settings.WeekStart
import app.kurdishcalendar.core.update.UpdateProblem
import app.kurdishcalendar.ui.backup.BackupAction
import app.kurdishcalendar.ui.backup.BackupProblem
import app.kurdishcalendar.ui.backup.BackupState
import app.kurdishcalendar.ui.update.UpdateState
import app.kurdishcalendar.ui.theme.ThemePalette
import app.kurdishcalendar.ui.theme.paletteFor

@StringRes
private fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.CKB -> R.string.language_ckb
    AppLanguage.KMR -> R.string.language_kmr
}

@StringRes
private fun AppTheme.labelRes(): Int = when (this) {
    AppTheme.NEWROZ -> R.string.theme_newroz
    AppTheme.XOR -> R.string.theme_xor
    AppTheme.EZMAN -> R.string.theme_ezman
    AppTheme.SHAW -> R.string.theme_shaw
    AppTheme.ZAGROS -> R.string.theme_zagros
}

/** Settings screen: language and theme pickers. */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    saveFailed: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppTheme) -> Unit,
    onSelectWeekStart: (WeekStart) -> Unit,
    onSelectHijriOffset: (Int) -> Unit,
    backupState: BackupState,
    onExportBackup: () -> Unit,
    onRestoreConfirmed: () -> Unit,
    onDismissBackupMessage: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    updatesAvailable: Boolean,
    updateState: UpdateState,
    onCheckUpdate: () -> Unit,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
            )
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        ) {
            if (saveFailed) {
                Text(
                    text = stringResource(R.string.save_failed),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            SectionTitle(R.string.language_title)
            AppLanguage.entries.forEach { language ->
                OptionRow(
                    selected = language == settings.language,
                    label = stringResource(language.labelRes()),
                    onClick = { onSelectLanguage(language) },
                )
            }
            SectionTitle(R.string.theme_title)
            AppTheme.entries.forEach { theme ->
                OptionRow(
                    selected = theme == settings.theme,
                    label = stringResource(theme.labelRes()),
                    onClick = { onSelectTheme(theme) },
                    leading = { ThemeSwatch(paletteFor(theme)) },
                )
            }
            SectionTitle(R.string.week_start_title)
            val weekdayNames = stringArrayResource(R.array.weekdays)
            WeekStart.entries.forEach { option ->
                OptionRow(
                    selected = option == settings.weekStart,
                    label = weekdayNames[option.day.value - 1],
                    onClick = { onSelectWeekStart(option) },
                )
            }
            HijriOffsetSection(
                offset = settings.hijriOffset,
                language = settings.language,
                onChange = onSelectHijriOffset,
            )
            BackupSection(
                state = backupState,
                onExport = onExportBackup,
                onRestoreConfirmed = onRestoreConfirmed,
                onDismissMessage = onDismissBackupMessage,
            )
            UpdateSection(
                enabled = updatesAvailable,
                state = updateState,
                onCheck = onCheckUpdate,
            )
            SectionTitle(R.string.diagnostics_title)
            OutlinedButton(
                onClick = onOpenDiagnostics,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text(stringResource(R.string.diagnostics_open)) }
            Spacer(Modifier.size(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp).semantics { heading() },
    )
}

/** One selectable row (radio semantics, at least 56dp tall, whole row is the touch target). */
@Composable
private fun OptionRow(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
) {
    val selectedText = stringResource(R.string.state_selected)
    val rowColor = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.background
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(rowColor)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .semantics { if (selected) stateDescription = selectedText }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Small preview circle: theme background with the primary color inside. */
@Composable
private fun ThemeSwatch(palette: ThemePalette) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(palette.background)
            .border(2.dp, palette.outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(14.dp).clip(CircleShape).background(palette.primary))
    }
}

/** Stepper that shifts the computed Hijri date by -2..+2 days to match local moon sighting. */
@Composable
private fun HijriOffsetSection(offset: Int, language: AppLanguage, onChange: (Int) -> Unit) {
    val decreaseText = stringResource(R.string.hijri_adjust_decrease)
    val increaseText = stringResource(R.string.hijri_adjust_increase)
    val sign = when {
        offset > 0 -> "+"
        offset < 0 -> "\u2212"
        else -> ""
    }
    val number = sign + formatNumber(kotlin.math.abs(offset), language)
    val valueText = stringResource(R.string.hijri_adjust_value, number)

    SectionTitle(R.string.hijri_adjust_title)
    Text(
        text = stringResource(R.string.hijri_adjust_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        OutlinedButton(
            onClick = { onChange(offset - 1) },
            enabled = offset > AppSettings.MIN_HIJRI_OFFSET,
            modifier = Modifier.size(width = 56.dp, height = 48.dp).semantics { contentDescription = decreaseText },
            contentPadding = PaddingValues(0.dp),
        ) { Text("\u2212") }
        Text(
            text = valueText,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
        OutlinedButton(
            onClick = { onChange(offset + 1) },
            enabled = offset < AppSettings.MAX_HIJRI_OFFSET,
            modifier = Modifier.size(width = 56.dp, height = 48.dp).semantics { contentDescription = increaseText },
            contentPadding = PaddingValues(0.dp),
        ) { Text("+") }
    }
}

/** Export and restore buttons with a confirmation before restore and a status message. */
@Composable
private fun BackupSection(
    state: BackupState,
    onExport: () -> Unit,
    onRestoreConfirmed: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    var confirming by remember { mutableStateOf(false) }
    val working = state is BackupState.Working

    // Clear an old status message when the user leaves the screen.
    DisposableEffect(Unit) { onDispose { onDismissMessage() } }

    SectionTitle(R.string.backup_title)
    Text(
        text = stringResource(R.string.backup_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    OutlinedButton(
        onClick = onExport,
        enabled = !working,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 12.dp),
    ) { Text(stringResource(R.string.backup_export)) }
    OutlinedButton(
        onClick = { confirming = true },
        enabled = !working,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 8.dp),
    ) { Text(stringResource(R.string.backup_restore)) }

    val statusModifier = Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite }
    when (state) {
        BackupState.Idle -> Unit
        BackupState.Working -> Row(statusModifier, verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
        }
        is BackupState.Success -> Text(
            text = stringResource(if (state.action == BackupAction.EXPORT) R.string.backup_export_done else R.string.backup_restore_done),
            style = MaterialTheme.typography.bodyMedium,
            modifier = statusModifier,
        )
        is BackupState.Failure -> Text(
            text = stringResource(
                when (state.problem) {
                    BackupProblem.IO -> R.string.backup_error_io
                    BackupProblem.NOT_A_BACKUP -> R.string.backup_error_not_backup
                    BackupProblem.NEWER_VERSION -> R.string.backup_error_newer
                    BackupProblem.INVALID_CONTENT -> R.string.backup_error_invalid
                    BackupProblem.TOO_LARGE -> R.string.backup_error_too_large
                },
            ),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = statusModifier,
        )
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.backup_confirm_title)) },
            text = { Text(stringResource(R.string.backup_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onRestoreConfirmed()
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(stringResource(R.string.backup_confirm_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.backup_cancel))
                }
            },
        )
    }
}

/** App version and the manual "check for updates" button (only when this build knows its GitHub repository). */
@Composable
private fun UpdateSection(enabled: Boolean, state: UpdateState, onCheck: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    SectionTitle(R.string.update_title)
    Text(
        text = stringResource(R.string.update_current_version, BuildConfig.VERSION_NAME),
        style = MaterialTheme.typography.bodyLarge,
    )
    if (!enabled) return

    Text(
        text = stringResource(R.string.update_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp),
    )
    OutlinedButton(
        onClick = onCheck,
        enabled = state != UpdateState.Checking,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 12.dp),
    ) { Text(stringResource(R.string.update_check)) }

    val statusModifier = Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite }
    when (state) {
        UpdateState.Idle -> Unit
        UpdateState.Checking -> Row(statusModifier, verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
        }
        is UpdateState.UpToDate -> Text(
            text = stringResource(R.string.update_up_to_date),
            style = MaterialTheme.typography.bodyMedium,
            modifier = statusModifier,
        )
        is UpdateState.Available -> Column(statusModifier) {
            Text(
                text = stringResource(R.string.update_available, state.version),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = { uriHandler.openUri(state.url) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 8.dp),
            ) { Text(stringResource(R.string.update_open)) }
        }
        is UpdateState.Failure -> Text(
            text = stringResource(
                when (state.problem) {
                    UpdateProblem.NETWORK -> R.string.update_error_network
                    UpdateProblem.NO_RELEASE -> R.string.update_error_no_release
                    UpdateProblem.RATE_LIMIT -> R.string.update_error_rate_limit
                    UpdateProblem.BAD_RESPONSE -> R.string.update_error_bad_response
                },
            ),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = statusModifier,
        )
    }
}
