package com.example.pomodorain.ui.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pomodorain.domain.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState = _uiState.asStateFlow()

    private var timerJob: Job? = null

    val currentWeatherState: StateFlow<CurrentWeatherUiState> = flow {
        emit(CurrentWeatherUiState.Loading)
        val result = weatherRepository.getCurrentWeather()

        val state = result.fold(
            onSuccess = { weather -> CurrentWeatherUiState.Success(weather) },
            onFailure = { exception -> CurrentWeatherUiState.Error(exception.message.orEmpty()) },
        )
        emit(state)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CurrentWeatherUiState.Loading,
    )

    fun onDurationSelected(index: Int) {
        val newDuration = DURATIONS_MINUTES.getOrNull(index) ?: return

        timerJob?.cancel()
        timerJob = null

        _uiState.update {
            it.copy(
                selectedDurationMinutes = newDuration,
                isRunning = false,
                isFinished = false,
                remainingSeconds = newDuration * SECONDS_IN_MINUTE,
            )
        }
    }

    fun onStart() {
        val currentState = _uiState.value
        if (currentState.isRunning) return

        val seconds = if (currentState.remainingSeconds > 0) {
            currentState.remainingSeconds
        } else {
            currentState.selectedDurationMinutes * SECONDS_IN_MINUTE
        }

        _uiState.update {
            it.copy(
                isRunning = true,
                isFinished = false,
                remainingSeconds = seconds,
            )
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0) {
                delay(ONE_SECOND_TICK_MILLIS)

                _uiState.update {
                    it.copy(remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(0))
                }
            }

            _uiState.update {
                it.copy(isRunning = false, isFinished = true)
            }
        }
    }

    fun onStop() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update {
            it.copy(isRunning = false)
        }
    }

    private companion object {
        val DURATIONS_MINUTES = listOf(25, 50, 90)
        const val SECONDS_IN_MINUTE = 60
        const val ONE_SECOND_TICK_MILLIS = 1000L
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}