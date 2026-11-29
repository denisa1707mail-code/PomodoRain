package com.example.pomodorain.di

import com.example.pomodorain.data.local.dao.StudySessionDao
import com.example.pomodorain.data.remote.api.OpenMeteoApi
import com.example.pomodorain.data.repository.SessionRepositoryImp
import com.example.pomodorain.data.repository.WeatherRepositoryImpl
import com.example.pomodorain.domain.repository.SessionRepository
import com.example.pomodorain.domain.repository.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSessionRepository(dao: StudySessionDao): SessionRepository =
        SessionRepositoryImp(dao)

    @Provides
    @Singleton
    fun provideWeatherRepository(api: OpenMeteoApi): WeatherRepository =
        WeatherRepositoryImpl(api)
}