package com.example.pomodorain.di

import com.example.pomodorain.domain.util.AndroidTimeProvider
import com.example.pomodorain.domain.util.TimeProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface UtilModule {

    @Binds
    @Singleton
    fun bindTimeProvider(impl: AndroidTimeProvider): TimeProvider
}