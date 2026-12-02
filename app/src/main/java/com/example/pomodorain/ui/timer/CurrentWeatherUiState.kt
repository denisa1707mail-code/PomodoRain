package com.example.pomodorain.ui.timer

import com.example.pomodorain.domain.model.WeatherSnapshot
import com.example.pomodorain.domain.common.WeatherErrorType

sealed class CurrentWeatherUiState {
    data object Loading : CurrentWeatherUiState()
    data class Success(val weather: WeatherSnapshot) : CurrentWeatherUiState()
    data class Error(val errorType: WeatherErrorType) : CurrentWeatherUiState()
}