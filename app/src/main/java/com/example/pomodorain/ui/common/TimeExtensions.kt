package com.example.pomodorain.ui.common

import java.util.Locale

private const val SECONDS_IN_MINUTE = 60

fun Int.toFormattedDuration(): String {
    val safeSeconds = this.coerceAtLeast(0)
    val minutes = safeSeconds / SECONDS_IN_MINUTE
    val seconds = safeSeconds % SECONDS_IN_MINUTE
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}