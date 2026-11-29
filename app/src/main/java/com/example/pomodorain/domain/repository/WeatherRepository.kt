package com.example.pomodorain.domain.repository

import com.example.pomodorain.domain.model.WeatherSnapshot

interface WeatherRepository {
    suspend fun getCurrentWeather(): Result<WeatherSnapshot>
    suspend fun getForecast(endTimeStampLillis: Long): Result<WeatherSnapshot>
}