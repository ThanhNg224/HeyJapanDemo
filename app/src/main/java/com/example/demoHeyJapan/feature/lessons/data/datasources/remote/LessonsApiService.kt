package com.example.demoHeyJapan.feature.lessons.data.datasources.remote

import com.example.demoHeyJapan.feature.lessons.data.models.LessonsResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface LessonsApiService {
    @POST("lessons/listLessons")
    suspend fun listLessons(
        @Body request: LessonsRequest
    ): LessonsResponse
}

data class LessonsRequest(
    val language: String,
    val type: List<String> = listOf("lesson")
)

