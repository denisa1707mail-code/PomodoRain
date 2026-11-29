package com.example.pomodorain.data.remote.api


import com.example.pomodorain.data.remote.dto.CurrentWeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("timezone") timezone: String = "UTC"
    ): CurrentWeatherResponse
}