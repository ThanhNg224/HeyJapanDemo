package com.example.testapp.feature.lessons.data.datasources.remote

import com.example.testapp.feature.lessons.data.models.LessonsResponse
import javax.inject.Inject

class LessonsRemoteDataSource @Inject constructor(
    private val apiService: LessonsApiService
) {
    suspend fun fetchLessons(language: String): LessonsResponse {
        val requestBody = mapOf("language" to language)
        return apiService.listLessons(requestBody)
    }
}

