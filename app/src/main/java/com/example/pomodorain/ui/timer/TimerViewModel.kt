package com.example.pomodorain.ui.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pomodorain.domain.model.StudySession
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.repository.SessionRepository
import com.example.pomodorain.domain.repository.WeatherRepository
import com.example.pomodorain.domain.util.TimeProvider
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
    private val sessionRepository: SessionRepository,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState = _uiState.asStateFlow()

    val currentWeatherState: StateFlow<CurrentWeatherUiState> = flow {
        emit(CurrentWeatherUiState.Loading)
        val result = weatherRepository.getCurrentWeather()

        val state = result.fold(
            onSuccess = { weather -> CurrentWeatherUiState.Success(weather) },
            onFailure = { _ -> CurrentWeatherUiState.Error },
        )
        emit(state)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CurrentWeatherUiState.Loading,
    )

    private val _endWeatherState = MutableStateFlow<EndWeatherUiState>(EndWeatherUiState.Idle)
    val endWeatherState: StateFlow<EndWeatherUiState> = _endWeatherState.asStateFlow()

    private var timerJob: Job? = null
    private var endWeatherJob: Job? = null

    private var sessionStartedAtMillis: Long = 0L
    private var startWeatherSnapshot: WeatherSnapshot? = null

    fun onDurationSelected(index: Int) {
        if (_uiState.value.isRunning) return
        val newDuration = DURATIONS_MINUTES.getOrNull(index) ?: return

        if (newDuration == _uiState.value.selectedDurationMinutes && !_uiState.value.isPaused) return

        resetJobsAndSessionData()

        _uiState.update {
            it.copy(
                selectedDurationMinutes = newDuration,
                isRunning = false,
                isPaused = false,
                remainingSeconds = newDuration * SECONDS_IN_MINUTE,
            )
        }
    }

    fun onStart() {
        val currentState = _uiState.value
        if (currentState.isRunning) return

        if (!currentState.isPaused) {
            sessionStartedAtMillis = timeProvider.currentTimeMillis()
            startWeatherSnapshot = (currentWeatherState.value as? CurrentWeatherUiState.Success)?.weather
        }

        val remainingSeconds = if (currentState.remainingSeconds > 0) {
            currentState.remainingSeconds
        } else {
            currentState.selectedDurationMinutes * SECONDS_IN_MINUTE
        }

        _uiState.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                remainingSeconds = remainingSeconds,
            )
        }

        initTimer()
        loadEndWeather(remainingSeconds)
    }

    private fun initTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0) {
                val initialRemainingMillis = _uiState.value.remainingSeconds * ONE_SECOND_TICK_MILLIS
                val endTimeElapsedRealtime = timeProvider.elapsedRealtime() + initialRemainingMillis

                var remainingMillis = endTimeElapsedRealtime - timeProvider.elapsedRealtime()

                while (remainingMillis  > 0L) {
                    remainingMillis = endTimeElapsedRealtime - timeProvider.elapsedRealtime()
                    if (remainingMillis <= 0L) {
                        _uiState.update { it.copy(remainingSeconds = 0) }
                        break
                    }

                    val remainingSeconds = ((remainingMillis + 999L) / ONE_SECOND_TICK_MILLIS).toInt()

                    _uiState.update { state ->
                        if (state.remainingSeconds != remainingSeconds) {
                            state.copy(remainingSeconds = remainingSeconds)
                        } else {
                            state
                        }
                    }

                    val delayMillis = (remainingMillis % ONE_SECOND_TICK_MILLIS).let {
                        if (it == 0L) ONE_SECOND_TICK_MILLIS else it
                    }.coerceAtMost(200L)

                    delay(delayMillis)
                }
            }

            onTimerFinished()
        }
    }

    private fun loadEndWeather(remainingSeconds: Int) {
        endWeatherJob?.cancel()
        endWeatherJob = viewModelScope.launch {
            _endWeatherState.value = EndWeatherUiState.Loading

            val endTime = timeProvider.currentTimeMillis() + remainingSeconds * ONE_SECOND_TICK_MILLIS
            val result = weatherRepository.getForecast(endTime)

            _endWeatherState.value = result.fold(
                onSuccess = { weather -> EndWeatherUiState.Success(weather) },
                onFailure = { _ -> EndWeatherUiState.Error }
            )
        }
    }

    fun onStop() {
        if (!_uiState.value.isRunning) return

        timerJob?.cancel()
        timerJob = null
        _uiState.update {
            it.copy(
                isRunning = false,
                isPaused = true,
            )
        }
    }

    fun onSave() {
        val state = _uiState.value
        if (!state.isPaused) return

        val plannedSeconds = state.selectedDurationMinutes * SECONDS_IN_MINUTE
        val elapsedSeconds = plannedSeconds - state.remainingSeconds

        if (elapsedSeconds >= MIN_SESSION_DURATION_SECONDS) {
            saveSession(
                isCompleted = false,
                durationSeconds = elapsedSeconds,
                endWeather = (currentWeatherState.value as? CurrentWeatherUiState.Success)?.weather
            )
        }
        resetToIdle()
    }

    private fun onTimerFinished() {
        saveSession(
            isCompleted = true,
            durationSeconds = _uiState.value.selectedDurationMinutes * SECONDS_IN_MINUTE,
            endWeather = (_endWeatherState.value as? EndWeatherUiState.Success)?.weather
        )
        resetToIdle()
    }

    private fun saveSession(
        isCompleted: Boolean,
        durationSeconds: Int,
        endWeather: WeatherSnapshot?
    ) {
        val session = StudySession(
            startedAtMillis = sessionStartedAtMillis,
            durationSeconds = durationSeconds,
            isCompleted = isCompleted,
            startWeather = startWeatherSnapshot,
            endWeather = endWeather
        )

        viewModelScope.launch {
            runCatching {
                sessionRepository.saveSession(session)
            }
        }
    }

    private fun resetToIdle() {
        resetJobsAndSessionData()
        val currentDuration = _uiState.value.selectedDurationMinutes
        _uiState.value = TimerUiState(
            selectedDurationMinutes = currentDuration,
            remainingSeconds = currentDuration * SECONDS_IN_MINUTE
        )
    }

    private fun resetJobsAndSessionData() {
        timerJob?.cancel()
        timerJob = null
        endWeatherJob?.cancel()
        endWeatherJob = null
        _endWeatherState.value = EndWeatherUiState.Idle
        sessionStartedAtMillis = 0L
        startWeatherSnapshot = null
    }

    private companion object {
        val DURATIONS_MINUTES = listOf(25, 50, 90)
        const val SECONDS_IN_MINUTE = 60
        const val ONE_SECOND_TICK_MILLIS = 1000L
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val MIN_SESSION_DURATION_SECONDS = 5
    }
}