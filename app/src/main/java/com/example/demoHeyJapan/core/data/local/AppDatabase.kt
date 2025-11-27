package com.example.demoHeyJapan.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.demoHeyJapan.feature.downloads.data.local.LessonDownloadEntity
import com.example.demoHeyJapan.feature.downloads.data.local.LessonDownloadsDao
import com.example.demoHeyJapan.feature.lessons.data.datasources.local.LessonEntity
import com.example.demoHeyJapan.feature.lessons.data.datasources.local.LessonsDao

@Database(
    entities = [
        LessonEntity::class,
        LessonDownloadEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonsDao(): LessonsDao
    abstract fun lessonDownloadsDao(): LessonDownloadsDao
}

