package com.example.pomodorain.ui.common

import androidx.annotation.StringRes
import com.example.pomodorain.R

@StringRes
fun Int.toWeatherDescription(): Int = when (this) {
    0 -> R.string.weather_clear
    1, 2 -> R.string.weather_partly_cloudy
    3 -> R.string.weather_overcast
    45, 48 -> R.string.weather_fog
    51, 53, 55, 56, 57 -> R.string.weather_drizzle
    61, 63, 65 -> R.string.weather_rain
    66, 67 -> R.string.weather_freezing_rain
    71, 73, 75, 77, 85, 86 -> R.string.weather_snow
    80, 81, 82 -> R.string.weather_rain_showers
    95, 96, 99 -> R.string.weather_thunderstorm
    else -> R.string.weather_unknown
}