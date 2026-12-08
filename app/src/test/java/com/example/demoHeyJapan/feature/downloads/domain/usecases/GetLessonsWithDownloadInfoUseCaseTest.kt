package com.example.demoHeyJapan.feature.downloads.domain.usecases

import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus
import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatusUi
import com.example.demoHeyJapan.feature.downloads.domain.entities.LessonDownloadInfo
import com.example.demoHeyJapan.feature.downloads.domain.repositories.LessonDownloadsRepository
import com.example.demoHeyJapan.feature.lessons.domain.entities.Lesson
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonDisplayType
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonRow
import com.example.demoHeyJapan.feature.lessons.domain.repositories.LessonsRepository
import com.example.demoHeyJapan.feature.lessons.domain.usecases.GetLessonsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class GetLessonsWithDownloadInfoUseCaseTest {
    @Test
    fun cancellationFromCatalogIsNotAnErrorState() {
        val cancellation = CancellationException("catalog cancelled")
        val useCase = useCase(lessons = Result.failure(cancellation))

        val thrown = assertThrows(CancellationException::class.java) {
            runBlocking { useCase() }
        }
        assertSame(cancellation, thrown)
    }

    @Test
    fun cancellationFromDownloadLookupIsNotAnErrorState() {
        val cancellation = CancellationException("downloads cancelled")
        val useCase = useCase(downloads = flow { throw cancellation })

        val thrown = assertThrows(CancellationException::class.java) {
            runBlocking { useCase() }
        }
        assertSame(cancellation, thrown)
    }

    @Test
    fun ordinaryFailureStillUsesTheResultContract() = runBlocking {
        val failure = IOException("offline")

        assertSame(failure, useCase(lessons = Result.failure(failure))().exceptionOrNull())
    }

    @Test
    fun combinesOnlyDownloadableLessonsWithTheirStoredProgress() = runBlocking {
        val useCase = useCase(
            downloads = flowOf(listOf(LessonDownloadInfo("lesson", DownloadStatus.DOWNLOADING_ZIP, 42)))
        )

        val lesson = useCase().getOrThrow().single()
        assertEquals("lesson", lesson.id)
        assertEquals(DownloadStatusUi.DOWNLOADING, lesson.status)
        assertEquals(42, lesson.progress)
    }

    private fun useCase(
        lessons: Result<List<LessonRow>> = Result.success(listOf(LessonRow(0, listOf(
            Lesson("lesson", "Lesson", null, 0),
            Lesson("test", "Test", null, 0, LessonDisplayType.TEST)
        )))),
        downloads: Flow<List<LessonDownloadInfo>> = flowOf(emptyList())
    ) = GetLessonsWithDownloadInfoUseCase(
        getLessonsUseCase = GetLessonsUseCase(object : LessonsRepository {
            override suspend fun getLessons(language: String): Result<List<LessonRow>> = lessons
        }),
        downloadsRepository = object : LessonDownloadsRepository {
            override fun observeDownloads(): Flow<List<LessonDownloadInfo>> = downloads
            override fun downloadLesson(lessonId: String) = error("Not used in this test")
            override suspend fun deleteLesson(lessonId: String) = error("Not used in this test")
            override suspend fun getDownloadInfo(lessonId: String) = error("Not used in this test")
        }
    )
}
