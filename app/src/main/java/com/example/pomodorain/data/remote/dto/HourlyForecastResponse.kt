package com.example.pomodorain.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HourlyForecastResponse(
    @SerialName("hourly")
    val hourly: HourlyForecastDto,
)

@Serializable
data class HourlyForecastDto(
    @SerialName("time")
    val time: List<String>,

    @SerialName("temperature_2m")
    val temperature: List<Double>,

    @SerialName("weather_code")
    val weatherCode: List<Int>,

    @SerialName("wind_speed_10m")
    val windSpeed: List<Double>,
)