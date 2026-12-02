package com.example.pomodorain.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `study_sessions_new` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `startedAtMillis` INTEGER NOT NULL,
                    `durationSeconds` INTEGER NOT NULL,
                    `isCompleted` INTEGER NOT NULL,
                    `start_cityName` TEXT,
                    `start_latitude` REAL,
                    `start_longitude` REAL,
                    `start_temperature` REAL,
                    `start_weatherCode` INTEGER,
                    `start_windSpeed` REAL,
                    `start_fetchedAtMillis` INTEGER,
                    `start_isForecast` INTEGER,
                    `end_cityName` TEXT,
                    `end_latitude` REAL,
                    `end_longitude` REAL,
                    `end_temperature` REAL,
                    `end_weatherCode` INTEGER,
                    `end_windSpeed` REAL,
                    `end_fetchedAtMillis` INTEGER,
                    `end_isForecast` INTEGER
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                INSERT INTO `study_sessions_new` (
                    `id`, `startedAtMillis`, `durationSeconds`, `isCompleted`,
                    `start_cityName`, `start_latitude`, `start_longitude`, `start_temperature`,
                    `start_weatherCode`, `start_windSpeed`, `start_fetchedAtMillis`, `start_isForecast`,
                    `end_cityName`, `end_latitude`, `end_longitude`, `end_temperature`,
                    `end_weatherCode`, `end_windSpeed`, `end_fetchedAtMillis`, `end_isForecast`
                )
                SELECT
                    `id`, `startedAtMillis`, `durationSeconds`, `isCompleted`,
                    `startCityName`, `startLatitude`, `startLongitude`, `startTemperature`,
                    `startWeatherCode`, `startWindSpeed`, `startWeatherFetchedAtMillis`,
                    CASE WHEN `startCityName` IS NOT NULL THEN 0 ELSE NULL END,
                    `endCityName`, `endLatitude`, `endLongitude`, `endTemperature`,
                    `endWeatherCode`, `endWindSpeed`, `endWeatherFetchedAtMillis`,
                    `endWeatherIsForecast`
                FROM `study_sessions`
                """.trimIndent()
            )

            db.execSQL("DROP TABLE `study_sessions`")
            db.execSQL("ALTER TABLE `study_sessions_new` RENAME TO `study_sessions`")
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            DATABASE_NAME,
        )
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideStudySessionDao(database: AppDatabase): StudySessionDao =
        database.studySessionDao()
}