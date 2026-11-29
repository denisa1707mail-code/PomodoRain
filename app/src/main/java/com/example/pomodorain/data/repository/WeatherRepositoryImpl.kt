package com.example.pomodorain.data.repository

import com.example.pomodorain.data.remote.api.OpenMeteoApi
import com.example.pomodorain.data.repository.mappers.findClosestToTime
import com.example.pomodorain.data.repository.mappers.toDomain
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.repository.WeatherRepository
import com.google.android.material.resources.CancelableFontCallback
import kotlin.coroutines.cancellation.CancellationException

class WeatherRepositoryImpl(
    private val api: OpenMeteoApi
) : WeatherRepository {

    override suspend fun getCurrentWeather(): Result<WeatherSnapshot> {
        return try {
            val response = api.getCurrentWeather(
                latitude = DEFAULT_LATITUDE,
                longitude = DEFAULT_LONGITUDE,
            )
            val weather = response.currentWeather.toDomain(
                cityName = DEFAULT_CITY_NAME,
                latitude = DEFAULT_LATITUDE,
                longitude = DEFAULT_LONGITUDE,
            )
            Result.success(weather)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getForecast(targetTimeMillis: Long): Result<WeatherSnapshot> {
        return try {
            val response = api.getHourlyForecast(
                latitude = DEFAULT_LATITUDE,
                longitude = DEFAULT_LONGITUDE,
            )
            val weather = response.hourly.findClosestToTime(
                cityName = DEFAULT_CITY_NAME,
                latitude = DEFAULT_LATITUDE,
                longitude = DEFAULT_LONGITUDE,
                targetTimeMillis = targetTimeMillis,
            )
            if (weather != null) {
                Result.success(weather)
            } else {
                Result.failure(IllegalStateException("Forecast not found"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        const val DEFAULT_LATITUDE = 43.180272
        const val DEFAULT_LONGITUDE = 131.916881
        const val DEFAULT_CITY_NAME = "Владивосток"
    }
}