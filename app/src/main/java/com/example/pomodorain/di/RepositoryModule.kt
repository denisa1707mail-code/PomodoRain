package com.example.pomodorain.di

import com.example.pomodorain.data.repository.SessionRepositoryImpl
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
    fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository
}