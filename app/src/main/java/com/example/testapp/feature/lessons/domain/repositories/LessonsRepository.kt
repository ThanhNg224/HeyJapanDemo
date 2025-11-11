package com.example.testapp.feature.lessons.domain.repositories

import com.example.testapp.feature.lessons.domain.entities.LessonRow

interface LessonsRepository {
    suspend fun getLessons(language: String): Result<List<LessonRow>>
}

