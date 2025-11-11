package com.example.testapp.feature.lessons.data.datasources.remote

import com.example.testapp.feature.lessons.data.models.LessonsResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface LessonsApiService {
    @POST("lessons/listLessons")
    suspend fun listLessons(
        @Body body: Map<String, Any>
    ): LessonsResponse
}

