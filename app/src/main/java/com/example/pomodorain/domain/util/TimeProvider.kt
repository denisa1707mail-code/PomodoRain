package com.example.pomodorain.domain.util

import android.os.SystemClock
import javax.inject.Inject

interface TimeProvider {
    fun currentTimeMillis(): Long
    fun elapsedRealtime(): Long
}

class AndroidTimeProvider @Inject constructor() : TimeProvider {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
    override fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()
}