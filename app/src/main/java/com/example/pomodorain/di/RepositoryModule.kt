package com.example.pomodorain.di

import com.example.pomodorain.data.local.dao.StudySessionDao
import com.example.pomodorain.data.remote.api.OpenMeteoApi
import com.example.pomodorain.data.repository.SessionRepositoryImp
import com.example.pomodorain.data.repository.WeatherRepositoryImpl
import com.example.pomodorain.domain.repository.SessionRepository
import com.example.pomodorain.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    @Singleton
    fun provideSessionRepository(impl: SessionRepositoryImp): SessionRepository

    @Binds
    @Singleton
    fun provideWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository
}