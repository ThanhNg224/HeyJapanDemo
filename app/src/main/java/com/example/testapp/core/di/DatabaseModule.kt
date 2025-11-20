package com.example.testapp.core.di

import android.content.Context
import androidx.room.Room
import com.example.testapp.core.data.local.AppDatabase
import com.example.testapp.feature.lessons.data.datasources.local.LessonsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "testapp_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideLessonsDao(appDatabase: AppDatabase): LessonsDao {
        return appDatabase.lessonsDao()
    }
}

