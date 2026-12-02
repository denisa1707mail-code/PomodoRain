package com.example.pomodorain.ui.history

import com.example.pomodorain.domain.model.StudySession

sealed class HistoryUiState {
    data object Loading : HistoryUiState()
    data object Empty : HistoryUiState()
    data object Error : HistoryUiState()
    data class Success(val sessions: List<StudySession>) : HistoryUiState()
}