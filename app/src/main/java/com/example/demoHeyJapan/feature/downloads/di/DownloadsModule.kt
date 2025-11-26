package com.example.demoHeyJapan.feature.downloads.di

import com.example.demoHeyJapan.core.data.local.AppDatabase
import com.example.demoHeyJapan.core.di.DownloadRetrofit
import com.example.demoHeyJapan.feature.downloads.data.local.LessonDownloadsDao
import com.example.demoHeyJapan.feature.downloads.data.remote.LessonDownloadApiService
import com.example.demoHeyJapan.feature.downloads.data.repositories.LessonDownloadsRepositoryImpl
import com.example.demoHeyJapan.feature.downloads.domain.repositories.LessonDownloadsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * DI module for downloads feature.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DownloadsModule {

    @Binds
    @Singleton
    abstract fun bindLessonDownloadsRepository(
        impl: LessonDownloadsRepositoryImpl
    ): LessonDownloadsRepository

    companion object {
        @Provides
        @Singleton
        fun provideLessonDownloadsDao(database: AppDatabase): LessonDownloadsDao {
            return database.lessonDownloadsDao()
        }

        @Provides
        @Singleton
        fun provideLessonDownloadApiService(@DownloadRetrofit retrofit: Retrofit): LessonDownloadApiService {
            return retrofit.create(LessonDownloadApiService::class.java)
        }
    }
}

