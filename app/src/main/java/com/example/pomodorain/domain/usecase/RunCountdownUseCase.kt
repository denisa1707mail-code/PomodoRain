package com.example.pomodorain.domain.usecase

import com.example.pomodorain.domain.common.TimeProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class RunCountdownUseCase @Inject constructor(
    private val timeProvider: TimeProvider,
) {
    operator fun invoke(durationSeconds: Int): Flow<Int> = flow {
        if (durationSeconds <= 0) {
            emit(0)
            return@flow
        }

        val totalMillis = durationSeconds * MILLIS_IN_SECOND
        val endTimeElapsedRealtime = timeProvider.elapsedRealtime() + totalMillis

        emit(durationSeconds)

        while (true) {
            val remainingMillis = endTimeElapsedRealtime - timeProvider.elapsedRealtime()
            if (remainingMillis <= 0L) {
                emit(0)
                break
            }

            val remainingSeconds = ((remainingMillis + ROUND_UP_OFFSET_MILLIS) / MILLIS_IN_SECOND).toInt()
            emit(remainingSeconds)

            val delayMillis = calculateNextDelay(remainingMillis)
            delay(delayMillis.milliseconds)
        }
    }.distinctUntilChanged()

    private fun calculateNextDelay(remainingMillis: Long): Long {
        val remainder = remainingMillis % MILLIS_IN_SECOND
        val untilNextSecond = if (remainder == 0L) MILLIS_IN_SECOND else remainder
        return untilNextSecond.coerceAtMost(MAX_POLLING_INTERVAL_MILLIS)
    }

    private companion object {
        const val MILLIS_IN_SECOND = 1000L
        const val ROUND_UP_OFFSET_MILLIS = 999L
        const val MAX_POLLING_INTERVAL_MILLIS = 200L
    }
}
