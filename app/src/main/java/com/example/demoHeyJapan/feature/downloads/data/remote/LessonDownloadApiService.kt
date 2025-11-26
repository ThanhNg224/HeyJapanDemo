package com.example.demoHeyJapan.feature.downloads.data.remote

import com.example.demoHeyJapan.feature.downloads.data.models.LessonDetailWrapperDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Url

interface LessonDownloadApiService {

    @GET("lessons/{lessonId}")
    suspend fun getLessonDetail(@Path("lessonId") lessonId: String): LessonDetailWrapperDto

    @Streaming
    @GET
    suspend fun downloadLessonZip(@Url url: String): Response<ResponseBody>
}


