package com.example.pomodorain.data.common

import android.os.SystemClock
import com.example.pomodorain.domain.common.TimeProvider
import javax.inject.Inject

class AndroidTimeProvider @Inject constructor() : TimeProvider {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
    override fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()
}