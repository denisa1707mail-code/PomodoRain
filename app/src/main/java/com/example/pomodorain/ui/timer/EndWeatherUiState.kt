package com.example.pomodorain.ui.timer

import com.example.pomodorain.domain.model.WeatherSnapshot

sealed class EndWeatherUiState {
    data object Idle : EndWeatherUiState()
    data object Loading : EndWeatherUiState()
    data class Success(val weather: WeatherSnapshot) : EndWeatherUiState()
    data object Error : EndWeatherUiState()
}