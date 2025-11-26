package com.example.demoHeyJapan.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.demoHeyJapan.core.data.local.AppDatabase
import com.example.demoHeyJapan.feature.lessons.data.datasources.local.LessonsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `lesson_downloads` (
                    `lessonId` TEXT NOT NULL,
                    `status` TEXT NOT NULL,
                    `progress` INTEGER NOT NULL,
                    `detailJsonPath` TEXT,
                    `contentDirPath` TEXT,
                    `zipPath` TEXT,
                    `version` INTEGER NOT NULL,
                    `lastUpdated` INTEGER NOT NULL,
                    PRIMARY KEY(`lessonId`)
                )
            """.trimIndent())
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "testapp_database"
        )
        .addMigrations(MIGRATION_1_2)
        .build()
    }

    @Provides
    @Singleton
    fun provideLessonsDao(appDatabase: AppDatabase): LessonsDao {
        return appDatabase.lessonsDao()
    }
}

