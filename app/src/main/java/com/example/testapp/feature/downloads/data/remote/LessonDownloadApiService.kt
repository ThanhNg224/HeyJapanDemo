package com.example.testapp.feature.downloads.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Url

interface LessonDownloadApiService {

    @GET("lessons/{lessonId}")
    suspend fun getLessonDetail(@Path("lessonId") lessonId: String): LessonDetailWrapper

    @Streaming
    @GET
    suspend fun downloadLessonZip(@Url url: String): Response<ResponseBody>
}

data class LessonDetailWrapper(
    val Lessons: LessonDetailResponse
)

data class LessonDetailResponse(
    val _id: String,
    val id_count_lesson: Int,
    val lesson_name: String,
    val type: String,
    val language: String,
    val version: Int,
    val link_data: String,
    val icon_show: String? = null,
    val icon_hidden: String? = null
)

