package com.example.pomodorain.data.repository.mappers

import com.example.pomodorain.data.remote.dto.CurrentWeatherDto
import com.example.pomodorain.data.remote.dto.HourlyForecastDto
import com.example.pomodorain.domain.common.WeatherErrorType
import com.example.pomodorain.domain.model.WeatherSnapshot
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.abs

fun CurrentWeatherDto.toDomain(
    cityName: String,
    latitude: Double,
    longitude: Double,
    fetchedAtMillis: Long,
): WeatherSnapshot = WeatherSnapshot(
    cityName = cityName,
    latitude = latitude,
    longitude = longitude,
    temperature = temperature,
    weatherCode = weatherCode,
    windSpeed = windSpeed,
    fetchedAtMillis = fetchedAtMillis,
    isForecast = false,
)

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
    fetchedAtMillis: Long,
    zoneId: ZoneId = ZoneOffset.UTC,
): WeatherSnapshot {
    val index = findClosestHourIndex(time, targetTimeMillis, zoneId)

    val temperature = temperature.getOrNull(index)
        ?: throw IllegalStateException("Missing temperature at index $index")
    val weather = weatherCode.getOrNull(index)
        ?: throw IllegalStateException("Missing weatherCode at index $index")
    val wind = windSpeed.getOrNull(index)
        ?: throw IllegalStateException("Missing windSpeed at index $index")

    return WeatherSnapshot(
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        weatherCode = weather,
        windSpeed = wind,
        fetchedAtMillis = fetchedAtMillis,
        isForecast = true,
    )
}

private fun findClosestHourIndex(
    times: List<String>,
    targetTimeMillis: Long,
    zoneId: ZoneId,
): Int {
    require(times.isNotEmpty()) { "Hourly forecast list must not be empty" }

    return times.indices.minBy { index ->
        val forecastMillis =
            LocalDateTime.parse(times[index]).atZone(zoneId).toInstant().toEpochMilli()

        abs(forecastMillis - targetTimeMillis)
    }
}