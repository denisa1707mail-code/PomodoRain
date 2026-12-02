package com.example.pomodorain.domain.usecase

import com.example.pomodorain.domain.model.StudySession
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.repository.SessionRepository
import javax.inject.Inject

class SaveStudySessionUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(
        startedAtMillis: Long,
        durationSeconds: Int,
        isCompleted: Boolean,
        startWeather: WeatherSnapshot?,
        endWeather: WeatherSnapshot?,
    ): Result<Unit> = runCatching {
        if (durationSeconds < MIN_SESSION_DURATION_SECONDS) return@runCatching

        val session = StudySession(
            startedAtMillis = startedAtMillis,
            durationSeconds = durationSeconds,
            isCompleted = isCompleted,
            startWeather = startWeather,
            endWeather = endWeather,
        )
        sessionRepository.saveSession(session)
    }

    private companion object {
        const val MIN_SESSION_DURATION_SECONDS = 5
    }
}
