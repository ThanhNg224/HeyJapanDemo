package com.example.demoHeyJapan.feature.downloads.domain.usecases

import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadableLesson
import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus
import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatusUi
import com.example.demoHeyJapan.feature.downloads.domain.repositories.LessonDownloadsRepository
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonDisplayType
import com.example.demoHeyJapan.feature.lessons.domain.usecases.GetLessonsUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetLessonsWithDownloadInfoUseCase @Inject constructor(
    private val getLessonsUseCase: GetLessonsUseCase,
    private val downloadsRepository: LessonDownloadsRepository
) {
    suspend operator fun invoke(language: String = "en"): Result<List<DownloadableLesson>> {
        return try {
            val lessonsResult = getLessonsUseCase(language)
            if (lessonsResult.isFailure) {
                return Result.failure(lessonsResult.exceptionOrNull() ?: Exception("Failed to load lessons"))
            }

            val rows = lessonsResult.getOrThrow()
            val allLessons = rows.flatMap { row -> row.lessons }
                .filter { it.displayType == LessonDisplayType.LESSON }

            val downloadInfoMap = downloadsRepository.observeDownloads().first()
                .associateBy { it.lessonId }

            val downloadableLessons = allLessons.map { lesson ->
                val downloadInfo = downloadInfoMap[lesson.id]

                DownloadableLesson(
                    id = lesson.id,
                    name = lesson.name,
                    iconUrl = lesson.iconUrl,
                    status = mapDownloadStatusToUi(downloadInfo?.status),
                    progress = downloadInfo?.progress ?: 0
                )
            }

            Result.success(downloadableLessons)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapDownloadStatusToUi(status: DownloadStatus?): DownloadStatusUi {
        return when (status) {
            null, DownloadStatus.NOT_DOWNLOADED, DownloadStatus.FAILED -> DownloadStatusUi.NOT_DOWNLOADED
            DownloadStatus.FETCHING_DETAIL -> DownloadStatusUi.FETCHING_DETAIL
            DownloadStatus.DOWNLOADING_ZIP, DownloadStatus.UNZIPPING -> DownloadStatusUi.DOWNLOADING
            DownloadStatus.COMPLETED -> DownloadStatusUi.DOWNLOADED
        }
    }
}

