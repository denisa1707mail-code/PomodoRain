package com.example.pomodorain.data.repository.mappers

import com.example.pomodorain.data.remote.dto.CurrentWeatherDto
import com.example.pomodorain.domain.model.WeatherSnapshot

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