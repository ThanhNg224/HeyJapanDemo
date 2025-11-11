package com.example.testapp.core.di

import com.example.testapp.feature.lessons.data.repositories.LessonsRepositoryImpl
import com.example.testapp.feature.lessons.domain.repositories.LessonsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLessonsRepository(
        lessonsRepositoryImpl: LessonsRepositoryImpl
    ): LessonsRepository
}

