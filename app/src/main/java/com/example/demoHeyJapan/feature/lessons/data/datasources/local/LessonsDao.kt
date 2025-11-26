package com.example.demoHeyJapan.feature.lessons.data.datasources.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LessonsDao {
    @Query("SELECT * FROM lessons WHERE language = :language ORDER BY rowIndex ASC")
    suspend fun getLessonsByLanguage(language: String): List<LessonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Query("DELETE FROM lessons WHERE language = :language")
    suspend fun deleteLessonsByLanguage(language: String)

}

