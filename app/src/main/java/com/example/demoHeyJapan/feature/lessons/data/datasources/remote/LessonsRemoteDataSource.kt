package com.example.demoHeyJapan.feature.lessons.data.datasources.remote

import com.example.demoHeyJapan.feature.lessons.data.models.LessonsResponse
import javax.inject.Inject

class LessonsRemoteDataSource @Inject constructor(
    private val apiService: LessonsApiService
) {
    suspend fun fetchLessons(language: String): LessonsResponse {
        val request = LessonsRequest(
            language = language,
            type = listOf("lesson", "test")
        )
        return apiService.listLessons(request)
    }
}

