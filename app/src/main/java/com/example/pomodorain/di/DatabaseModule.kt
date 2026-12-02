package com.example.pomodorain.di

import android.content.Context
import androidx.room.Room
import com.example.pomodorain.data.local.dao.StudySessionDao
import com.example.pomodorain.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "pomodorain_database"

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            DATABASE_NAME,
        ).build()

    @Provides
    fun provideStudySessionDao(database: AppDatabase): StudySessionDao =
        database.studySessionDao()
}