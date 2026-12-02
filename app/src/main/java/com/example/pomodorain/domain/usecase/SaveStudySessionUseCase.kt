package com.example.pomodorain.domain.usecase

import com.example.pomodorain.domain.model.StudySession
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.repository.SessionRepository
import kotlinx.coroutines.CancellationException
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
    ): Result<Unit> {
        if (startedAtMillis <= 0L || durationSeconds < MIN_SESSION_DURATION_SECONDS) {
            return Result.success(Unit)
        }

        return try {
            val session = StudySession(
                startedAtMillis = startedAtMillis,
                durationSeconds = durationSeconds,
                isCompleted = isCompleted,
                startWeather = startWeather,
                endWeather = endWeather,
            )
            sessionRepository.saveSession(session)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        const val MIN_SESSION_DURATION_SECONDS = 5
    }
}