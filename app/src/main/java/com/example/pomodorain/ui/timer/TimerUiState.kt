package com.example.pomodorain.ui.timer

data class TimerUiState(
    val selectedDurationMinutes: Int = DURATION_SHORT_MINUTES,
    val remainingSeconds: Int = selectedDurationMinutes * SECONDS_IN_MINUTE,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
) {
    companion object {
        const val DURATION_SHORT_MINUTES = 25
        const val DURATION_MEDIUM_MINUTES = 50
        const val DURATION_LONG_MINUTES = 90
        const val SECONDS_IN_MINUTE = 60

        val ALLOWED_DURATIONS_MINUTES = setOf(
            DURATION_SHORT_MINUTES,
            DURATION_MEDIUM_MINUTES,
            DURATION_LONG_MINUTES,
        )
    }
}
