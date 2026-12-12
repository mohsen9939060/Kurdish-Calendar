package app.kurdishcalendar.ui.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kurdishcalendar.BuildConfig
import app.kurdishcalendar.KurdishCalendarApp
import app.kurdishcalendar.core.diagnostics.AppLog
import app.kurdishcalendar.core.update.UpdateCheck
import app.kurdishcalendar.core.update.UpdateException
import app.kurdishcalendar.core.update.UpdateProblem
import app.kurdishcalendar.core.update.UpdateResult
import app.kurdishcalendar.data.update.UpdateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val latest: String) : UpdateState
    data class Available(val version: String, val url: String) : UpdateState
    data class Failure(val problem: UpdateProblem) : UpdateState
}

/** Runs the manual update check. Disabled when the build has no GitHub repository configured. */
class UpdateViewModel(private val repository: UpdateRepository) : ViewModel() {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    /** "owner/name" this build was made for; empty for local builds. */
    val repo: String = BuildConfig.GITHUB_REPO
    val isAvailable: Boolean get() = UpdateCheck.isValidRepo(repo)

    fun check() {
        if (!isAvailable || _state.value == UpdateState.Checking) return
        _state.value = UpdateState.Checking
        viewModelScope.launch {
            _state.value = try {
                when (val result = UpdateCheck.evaluate(BuildConfig.VERSION_NAME, repository.fetchLatestJson(repo), repo)) {
                    is UpdateResult.UpToDate -> UpdateState.UpToDate(result.latest)
                    is UpdateResult.Available -> UpdateState.Available(result.version, result.url)
                }
            } catch (e: UpdateException) {
                AppLog.w("Update", "Update check failed: ${e.problem}", e)
                UpdateState.Failure(e.problem)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KurdishCalendarApp
                UpdateViewModel(app.updateRepository)
            }
        }
    }
}
