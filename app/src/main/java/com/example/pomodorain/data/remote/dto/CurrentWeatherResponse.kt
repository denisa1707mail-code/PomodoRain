package com.example.pomodorain.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CurrentWeatherResponse(
    @SerialName("current_weather")
    val currentWeather: CurrentWeatherDto,
)

@Serializable
data class CurrentWeatherDto(
    @SerialName("time")
    val time: String,

    @SerialName("temperature")
    val temperature: Double,

    @SerialName("windspeed")
    val windSpeed: Double,

    @SerialName("weathercode")
    val weatherCode: Int,
)