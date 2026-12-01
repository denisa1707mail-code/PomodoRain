package com.example.pomodorain.ui.common

import android.net.http.HttpException
import androidx.annotation.StringRes
import com.example.pomodorain.R
import com.example.pomodorain.domain.util.WeatherErrorType
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toWeatherErrorType(): WeatherErrorType = when (this) {
    is UnknownHostException -> WeatherErrorType.NO_INTERNET
    is SocketTimeoutException -> WeatherErrorType.TIMEOUT
    is IOException -> WeatherErrorType.NO_INTERNET
    is HttpException -> WeatherErrorType.SERVER_ERROR
    else -> WeatherErrorType.UNKNOWN
}

@StringRes
fun WeatherErrorType.toMessageRes(): Int = when (this) {
    WeatherErrorType.NO_INTERNET -> R.string.error_no_internet
    WeatherErrorType.TIMEOUT -> R.string.error_timeout
    WeatherErrorType.SERVER_ERROR -> R.string.error_server
    WeatherErrorType.UNKNOWN -> R.string.error_unknown
}