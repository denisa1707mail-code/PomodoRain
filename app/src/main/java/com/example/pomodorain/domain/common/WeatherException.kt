package com.example.pomodorain.domain.util

import com.example.pomodorain.domain.common.WeatherErrorType

class WeatherException(
    val errorType: WeatherErrorType,
    cause: Throwable? = null,
) : Exception(cause)
