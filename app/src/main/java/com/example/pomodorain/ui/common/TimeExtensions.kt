package com.example.pomodorain.ui.common

import android.content.Context
import androidx.annotation.StringRes
import java.util.Locale

private const val SECONDS_IN_MINUTE = 60

fun Int.toFormattedDuration(
    context: Context,
    @StringRes formatResId: Int,
): String {
    val safeSeconds = this.coerceAtLeast(0)
    val minutes = safeSeconds / SECONDS_IN_MINUTE
    val seconds = safeSeconds % SECONDS_IN_MINUTE
    return context.getString(formatResId, minutes, seconds)
}