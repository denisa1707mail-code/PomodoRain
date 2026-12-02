package com.example.pomodorain.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = StudySessionEntity.TABLE_NAME)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startedAtMillis: Long,
    val durationSeconds: Int,
    val isCompleted: Boolean,
    @Embedded(prefix = "start_")
    val startWeather: WeatherSnapshotEmbedded?,
    @Embedded(prefix = "end_")
    val endWeather: WeatherSnapshotEmbedded?,
) {
    companion object {
        const val TABLE_NAME = "study_sessions"
    }
}