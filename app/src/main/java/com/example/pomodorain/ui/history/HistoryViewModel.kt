package com.example.pomodorain.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pomodorain.domain.model.StudySession
import com.example.pomodorain.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: SessionRepository,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = repository
        .observeSessions()
        .map<List<StudySession>, HistoryUiState> { sessions ->
            if (sessions.isEmpty()) {
                HistoryUiState.Empty
            } else {
                HistoryUiState.Success(sessions)
            }
        }
        .catch { throwable ->
            emit(HistoryUiState.Error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HistoryUiState.Loading,
        )


    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
