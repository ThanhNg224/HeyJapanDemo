package com.example.demoHeyJapan.feature.downloads.domain.usecases

import com.example.demoHeyJapan.feature.downloads.domain.entities.LessonDownloadInfo
import com.example.demoHeyJapan.feature.downloads.domain.repositories.LessonDownloadsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class DownloadLessonUseCase @Inject constructor(
    private val repository: LessonDownloadsRepository
) {
    operator fun invoke(lessonId: String): Flow<LessonDownloadInfo> {
        return repository.downloadLesson(lessonId)
    }
}

