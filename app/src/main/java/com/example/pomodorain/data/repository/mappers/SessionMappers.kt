package com.example.pomodorain.data.repository.mappers

import com.example.pomodorain.data.local.entity.StudySessionEntity
import com.example.pomodorain.data.local.entity.WeatherSnapshotEmbedded
import com.example.pomodorain.domain.model.StudySession
import com.example.pomodorain.domain.model.WeatherSnapshot

fun StudySessionEntity.toDomain(): StudySession = StudySession(
    id = id,
    startedAtMillis = startedAtMillis,
    durationSeconds = durationSeconds,
    isCompleted = isCompleted,
    startWeather = startWeather?.toDomain(),
    endWeather = endWeather?.toDomain(),
)

fun StudySession.toEntity(): StudySessionEntity = StudySessionEntity(
    id = id,
    startedAtMillis = startedAtMillis,
    durationSeconds = durationSeconds,
    isCompleted = isCompleted,
    startWeather = startWeather?.toEmbedded(),
    endWeather = endWeather?.toEmbedded(),
)

private fun WeatherSnapshotEmbedded.toDomain(): WeatherSnapshot = WeatherSnapshot(
    cityName = cityName,
    latitude = latitude,
    longitude = longitude,
    temperature = temperature,
    weatherCode = weatherCode,
    windSpeed = windSpeed,
    fetchedAtMillis = fetchedAtMillis,
    isForecast = isForecast,
)

private fun WeatherSnapshot.toEmbedded(): WeatherSnapshotEmbedded = WeatherSnapshotEmbedded(
    cityName = cityName,
    latitude = latitude,
    longitude = longitude,
    temperature = temperature,
    weatherCode = weatherCode,
    windSpeed = windSpeed,
    fetchedAtMillis = fetchedAtMillis,
    isForecast = isForecast,
)