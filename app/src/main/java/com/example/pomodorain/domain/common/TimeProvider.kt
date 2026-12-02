package com.example.pomodorain.domain.common

interface TimeProvider {
    fun currentTimeMillis(): Long
    fun elapsedRealtime(): Long
}