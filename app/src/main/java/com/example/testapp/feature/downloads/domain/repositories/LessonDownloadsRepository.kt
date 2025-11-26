package com.example.testapp.feature.downloads.domain.repositories

import com.example.testapp.feature.downloads.domain.entities.LessonDownloadInfo
import kotlinx.coroutines.flow.Flow

/**
 * Domain repository interface for lesson downloads.
 * Manages download operations, local storage, and state tracking.
 */
interface LessonDownloadsRepository {


    fun observeDownloads(): Flow<List<LessonDownloadInfo>>


    fun downloadLesson(lessonId: String): Flow<LessonDownloadInfo>


    suspend fun deleteLesson(lessonId: String): Result<Unit>


    suspend fun getDownloadInfo(lessonId: String): LessonDownloadInfo?
}

