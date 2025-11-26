package com.example.testapp.feature.downloads.domain.usecases

import com.example.testapp.feature.downloads.domain.repositories.LessonDownloadsRepository
import javax.inject.Inject


class DeleteDownloadedLessonUseCase @Inject constructor(
    private val repository: LessonDownloadsRepository
) {
    suspend operator fun invoke(lessonId: String): Result<Unit> {
        return repository.deleteLesson(lessonId)
    }
}

