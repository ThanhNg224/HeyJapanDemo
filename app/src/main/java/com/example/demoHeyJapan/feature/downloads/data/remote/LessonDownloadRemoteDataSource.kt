package com.example.demoHeyJapan.feature.downloads.data.remote

import com.example.demoHeyJapan.feature.downloads.data.models.toEntity
import com.example.demoHeyJapan.feature.downloads.domain.entities.LessonDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import javax.inject.Inject


class LessonDownloadRemoteDataSource @Inject constructor(
    private val apiService: LessonDownloadApiService
) {

    suspend fun fetchLessonDetail(lessonId: String): Result<LessonDetail> {
        return withContext(Dispatchers.IO) {
            try {
                val wrapperDto = apiService.getLessonDetail(lessonId)
                Result.success(wrapperDto.Lessons.toEntity())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }


    suspend fun downloadLessonZip(
        url: String
    ): Result<Pair<InputStream, Long>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.downloadLessonZip(url)

                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("Download failed: ${response.code()}"))
                }

                val body = response.body() ?: return@withContext Result.failure(Exception("Empty response body"))
                val contentLength = body.contentLength()

                Result.success(Pair(body.byteStream(), contentLength))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

