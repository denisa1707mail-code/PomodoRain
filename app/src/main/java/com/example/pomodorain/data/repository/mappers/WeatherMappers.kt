package com.example.pomodorain.data.repository.mappers

import com.example.pomodorain.data.remote.dto.CurrentWeatherDto
import com.example.pomodorain.data.remote.dto.HourlyForecastDto
import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.common.WeatherErrorType
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.abs

fun CurrentWeatherDto.toDomain(
    cityName: String,
    latitude: Double,
    longitude: Double,
): WeatherSnapshot {
    return WeatherSnapshot(
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        weatherCode = weathercode,
        windSpeed = windspeed,
        fetchedAtMillis = System.currentTimeMillis(),
        isForecast = false
    )
}

fun Throwable.toWeatherErrorType(): WeatherErrorType = when (this) {
    is UnknownHostException -> WeatherErrorType.NO_INTERNET
    is SocketTimeoutException -> WeatherErrorType.TIMEOUT
    is IOException -> WeatherErrorType.NO_INTERNET
    is HttpException -> WeatherErrorType.SERVER_ERROR
    else -> WeatherErrorType.UNKNOWN
}

fun HourlyForecastDto.findClosestToTime(
    cityName: String,
    latitude: Double,
    longitude: Double,
    targetTimeMillis: Long,
): WeatherSnapshot {
    val index = findClosestHour(time, targetTimeMillis)

    val temperature = temperature.getOrNull(index)
        ?: throw IllegalStateException("missing temperature, index: $index")
    val weather = weatherCode.getOrNull(index)
        ?: throw IllegalStateException("missing weatherCode, index: $index")
    val wind = windSpeed.getOrNull(index)
        ?: throw IllegalStateException("missing windSpeed, index: $index")

    return WeatherSnapshot(
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        weatherCode = weather,
        windSpeed = wind,
        fetchedAtMillis = System.currentTimeMillis(),
        isForecast = true,
    )
}

private fun findClosestHour(
    times: List<String>,
    targetTimeMillis: Long,
): Int {
    if (times.isEmpty()) {
        throw IllegalStateException("Hourly forecast list should not be empty")
    }

    val timezone = ZoneId.systemDefault()

    return times.indices.minByOrNull { index ->
        val forecastMillis = LocalDateTime.parse(times[index])
            .atZone(timezone)
            .toInstant()
            .toEpochMilli()

        abs(forecastMillis - targetTimeMillis)
    } ?: 0
}