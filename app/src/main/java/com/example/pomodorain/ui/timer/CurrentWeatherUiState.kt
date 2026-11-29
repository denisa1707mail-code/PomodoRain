package com.example.pomodorain.ui.timer

import com.example.pomodorain.domain.model.WeatherSnapshot

sealed class CurrentWeatherUiState {
    data object Loading : CurrentWeatherUiState()
    data class Success(val weather: WeatherSnapshot) : CurrentWeatherUiState()
    data object Error : CurrentWeatherUiState()
}