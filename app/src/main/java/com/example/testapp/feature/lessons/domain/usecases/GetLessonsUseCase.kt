package com.example.testapp.feature.lessons.domain.usecases

import android.util.Log
import com.example.testapp.feature.lessons.domain.entities.LessonRow
import com.example.testapp.feature.lessons.domain.repositories.LessonsRepository
import javax.inject.Inject

class GetLessonsUseCase @Inject constructor(
    private val repository: LessonsRepository
) {
    suspend operator fun invoke(language: String = "en"): Result<List<LessonRow>> {
        return repository.getLessons(language)
    }
}

