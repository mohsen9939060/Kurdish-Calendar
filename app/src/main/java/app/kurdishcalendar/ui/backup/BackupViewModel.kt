package app.kurdishcalendar.ui.backup

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kurdishcalendar.BuildConfig
import app.kurdishcalendar.KurdishCalendarApp
import app.kurdishcalendar.core.backup.BackupCodec
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.backup.BackupError
import app.kurdishcalendar.core.backup.BackupException
import app.kurdishcalendar.core.settings.AppSettings
import app.kurdishcalendar.data.backup.BackupFileRepository
import app.kurdishcalendar.data.settings.SettingsRepository
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BackupAction { EXPORT, RESTORE }

/** Why a backup action failed. [IO] = file could not be read or written; the rest mirror [BackupError]. */
enum class BackupProblem { IO, NOT_A_BACKUP, NEWER_VERSION, INVALID_CONTENT, TOO_LARGE }

sealed interface BackupState {
    data object Idle : BackupState
    data object Working : BackupState
    data class Success(val action: BackupAction) : BackupState
    data class Failure(val action: BackupAction, val problem: BackupProblem) : BackupState
}

/** Runs backup (export) and restore, and exposes the progress for the settings screen. */
class BackupViewModel(
    private val files: BackupFileRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<BackupState>(BackupState.Idle)
    val state: StateFlow<BackupState> = _state.asStateFlow()

    /** Writes [current] to the file chosen by the user. */
    fun exportTo(uri: Uri, current: AppSettings) {
        _state.value = BackupState.Working
        viewModelScope.launch {
            _state.value = try {
                val text = BackupCodec.encode(current, BuildConfig.VERSION_NAME, Instant.now().toString())
                files.write(uri, text)
                AppLog.i("Backup", "Export finished")
                BackupState.Success(BackupAction.EXPORT)
            } catch (e: IOException) {
                AppLog.e("Backup", "Export failed", e)
                BackupState.Failure(BackupAction.EXPORT, BackupProblem.IO)
            }
        }
    }

    /** Reads, validates and applies a backup. Nothing is changed unless the whole file is valid. */
    fun restoreFrom(uri: Uri) {
        _state.value = BackupState.Working
        viewModelScope.launch {
            _state.value = try {
                val restored = BackupCodec.decode(files.read(uri))
                settings.restore(restored)
                AppLog.i("Backup", "Restore finished")
                BackupState.Success(BackupAction.RESTORE)
            } catch (e: BackupException) {
                AppLog.w("Backup", "Restore rejected: ${e.error}", e)
                BackupState.Failure(BackupAction.RESTORE, e.error.toProblem())
            } catch (e: IOException) {
                AppLog.e("Backup", "Restore could not read the file", e)
                BackupState.Failure(BackupAction.RESTORE, BackupProblem.IO)
            }
        }
    }

    fun dismiss() {
        if (_state.value !is BackupState.Working) _state.value = BackupState.Idle
    }

    private fun BackupError.toProblem(): BackupProblem = when (this) {
        BackupError.NOT_A_BACKUP -> BackupProblem.NOT_A_BACKUP
        BackupError.NEWER_VERSION -> BackupProblem.NEWER_VERSION
        BackupError.INVALID_CONTENT -> BackupProblem.INVALID_CONTENT
        BackupError.TOO_LARGE -> BackupProblem.TOO_LARGE
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KurdishCalendarApp
                BackupViewModel(app.backupFileRepository, app.settingsRepository)
            }
        }
    }
}
