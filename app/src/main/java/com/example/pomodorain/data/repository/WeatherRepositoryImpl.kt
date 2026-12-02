package com.example.pomodorain.data.repository

import com.example.pomodorain.data.remote.api.OpenMeteoApi
import com.example.pomodorain.data.repository.mappers.findClosestToTime
import com.example.pomodorain.data.repository.mappers.toDomain
import com.example.pomodorain.data.repository.mappers.toWeatherErrorType
import com.example.pomodorain.domain.common.TimeProvider
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.repository.WeatherRepository
import com.example.pomodorain.domain.util.WeatherException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class WeatherRepositoryImpl @Inject constructor(
    private val api: OpenMeteoApi,
    private val timeProvider: TimeProvider,
) : WeatherRepository {

    override suspend fun getCurrentWeather(): Result<WeatherSnapshot> = safeWeatherCall {
        val response = api.getCurrentWeather(
            latitude = DEFAULT_LATITUDE,
            longitude = DEFAULT_LONGITUDE,
        )
        response.currentWeather.toDomain(
            cityName = DEFAULT_CITY_NAME,
            latitude = DEFAULT_LATITUDE,
            longitude = DEFAULT_LONGITUDE,
            fetchedAtMillis = timeProvider.currentTimeMillis(),
        )
    }

    override suspend fun getForecast(endTimestampMillis: Long): Result<WeatherSnapshot> =
        safeWeatherCall {
            val response = api.getHourlyForecast(
                latitude = DEFAULT_LATITUDE,
                longitude = DEFAULT_LONGITUDE,
            )
            response.hourly.findClosestToTime(
                cityName = DEFAULT_CITY_NAME,
                latitude = DEFAULT_LATITUDE,
                longitude = DEFAULT_LONGITUDE,
                targetTimeMillis = endTimestampMillis,
                fetchedAtMillis = timeProvider.currentTimeMillis(),
            )
        }

    private inline fun safeWeatherCall(
        block: () -> WeatherSnapshot,
    ): Result<WeatherSnapshot> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: WeatherException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(WeatherException(e.toWeatherErrorType(), e))
    }

    private companion object {
        const val DEFAULT_LATITUDE = 43.180272
        const val DEFAULT_LONGITUDE = 131.916881
        const val DEFAULT_CITY_NAME = "Владивосток"
    }
}