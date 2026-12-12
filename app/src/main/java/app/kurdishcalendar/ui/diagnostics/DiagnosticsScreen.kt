package app.kurdishcalendar.ui.diagnostics

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.kurdishcalendar.BuildConfig
import app.kurdishcalendar.R
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.diagnostics.DeviceInfo
import app.kurdishcalendar.core.diagnostics.ReportBuilder
import app.kurdishcalendar.core.diagnostics.ReportInput
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.ui.events.EventsState
import java.time.Instant
import java.util.Locale

/** Error report screen: shows a plain-text report that the user can copy and send to the developer. */
@Composable
fun DiagnosticsScreen(
    settings: AppSettings,
    eventsState: EventsState,
    lastCrash: String?,
    onClear: () -> Unit,
    onBack: () -> Unit,
) {
    // The log lives in memory and does not notify Compose, so a counter forces a rebuild on demand.
    var refresh by remember { mutableIntStateOf(0) }
    var copied by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val eventsStatus = when (eventsState) {
        EventsState.Loading -> "loading"
        is EventsState.Ready -> "ready: ${eventsState.index.size} entries, ${eventsState.skipped} skipped"
        is EventsState.Error -> "error: ${eventsState.reason}"
    }
    val report = remember(refresh, settings, eventsStatus, lastCrash) {
        ReportBuilder.build(
            ReportInput(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                device = DeviceInfo(Build.MANUFACTURER, Build.MODEL, Build.VERSION.RELEASE, Build.VERSION.SDK_INT, Locale.getDefault().toLanguageTag()),
                settings = settings,
                eventsStatus = eventsStatus,
                log = AppLog.snapshot(),
                lastCrash = lastCrash,
                generatedAt = Instant.now().toString(),
            ),
        )
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Text(
                text = stringResource(R.string.diagnostics_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
            )
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text(
                text = stringResource(R.string.diagnostics_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (lastCrash != null) {
                Text(
                    text = stringResource(R.string.diagnostics_crash_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(report))
                    copied = true
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 16.dp),
            ) { Text(stringResource(R.string.diagnostics_copy)) }
            if (copied) {
                Text(
                    text = stringResource(R.string.diagnostics_copied),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            OutlinedButton(
                onClick = {
                    copied = false
                    refresh++
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 8.dp),
            ) { Text(stringResource(R.string.diagnostics_refresh)) }
            OutlinedButton(
                onClick = {
                    onClear()
                    copied = false
                    refresh++
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = 8.dp),
            ) { Text(stringResource(R.string.diagnostics_clear)) }

            // The report is English text, so it is always shown left-to-right in a monospace font.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp),
                ) {
                    SelectionContainer {
                        Text(
                            text = report,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}
