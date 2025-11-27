package com.example.demoHeyJapan.feature.lessons.domain.repositories

import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonRow

interface LessonsRepository {
    suspend fun getLessons(language: String): Result<List<LessonRow>>
}

