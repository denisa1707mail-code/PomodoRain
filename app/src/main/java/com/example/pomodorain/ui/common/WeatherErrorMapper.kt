package com.example.pomodorain.ui.common

import androidx.annotation.StringRes
import com.example.pomodorain.R
import com.example.pomodorain.domain.common.WeatherErrorType

@StringRes
fun WeatherErrorType.toMessageRes(): Int = when (this) {
    WeatherErrorType.NO_INTERNET -> R.string.error_no_internet
    WeatherErrorType.TIMEOUT -> R.string.error_timeout
    WeatherErrorType.SERVER_ERROR -> R.string.error_server
    WeatherErrorType.UNKNOWN -> R.string.error_unknown
}