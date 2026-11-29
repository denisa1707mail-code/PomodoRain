package com.example.pomodorain.ui.timer

import com.example.pomodorain.domain.model.WeatherSnapshot

sealed class CurrentWeatherUiState {
    object Loading : CurrentWeatherUiState()
    data class Success(val weather: WeatherSnapshot) : CurrentWeatherUiState()
    data class Error(val message: String) : CurrentWeatherUiState()
}