package com.example.pomodorain.data.local.entity

data class WeatherSnapshotEmbedded(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val weatherCode: Int,
    val windSpeed: Double,
    val fetchedAtMillis: Long,
    val isForecast: Boolean,
)
