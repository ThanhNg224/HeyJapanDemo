package com.example.testapp.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.testapp.feature.lessons.data.datasources.local.LessonEntity
import com.example.testapp.feature.lessons.data.datasources.local.LessonsDao

@Database(
    entities = [LessonEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonsDao(): LessonsDao
}

