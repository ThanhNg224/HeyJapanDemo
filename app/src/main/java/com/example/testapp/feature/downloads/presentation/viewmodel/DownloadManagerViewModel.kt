package com.example.testapp.feature.downloads.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testapp.feature.downloads.domain.entities.DownloadStatusUi
import com.example.testapp.feature.downloads.domain.entities.DownloadableLesson
import com.example.testapp.feature.lessons.domain.entities.LessonDisplayType
import com.example.testapp.feature.lessons.domain.usecases.GetLessonsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadManagerViewModel @Inject constructor(
    private val getLessonsUseCase: GetLessonsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DownloadsUiState())
    val uiState: StateFlow<DownloadsUiState> = _uiState.asStateFlow()

    init {
        loadLessons()
    }

    private fun loadLessons(language: String = "en") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getLessonsUseCase(language)
                .onSuccess { rows ->
                    val allLessons = rows.flatMap { row -> row.lessons }
                        .filter { it.displayType == LessonDisplayType.LESSON }
                    val downloadableLessons = allLessons.map { lesson ->
                        DownloadableLesson(
                            id = lesson.id,
                            name = lesson.name,
                            iconUrl = lesson.iconUrl,
                            status = DownloadStatusUi.NOT_DOWNLOADED,
                            progress = 0
                        )
                    }
                    _uiState.update {
                        it.copy(
                            lessons = downloadableLessons,
                            totalCount = downloadableLessons.size,
                            completedCount = 0,
                            isLoading = false
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load lessons"
                        )
                    }
                }
        }
    }

    fun onDownloadClicked(lessonId: String) {
        viewModelScope.launch {
            val currentLessons = _uiState.value.lessons
            val lessonIndex = currentLessons.indexOfFirst { it.id == lessonId }
            if (lessonIndex == -1) return@launch

            val lesson = currentLessons[lessonIndex]

            when (lesson.status) {
                DownloadStatusUi.NOT_DOWNLOADED -> {
                    // Start download with progressive updates
                    updateLessonStatus(lessonId, DownloadStatusUi.DOWNLOADING, 0)
                    updateDownloadingState()

                    // Simulate progressive download: 0% -> 100%
                    for (progress in 1..100 step 5) {
                        delay(100) // Update every 100ms
                        updateLessonProgress(lessonId, progress)
                    }

                    // Complete download
                    updateLessonStatus(lessonId, DownloadStatusUi.DOWNLOADED, 100)
                    updateDownloadingState()
                }
                DownloadStatusUi.DOWNLOADING -> {
                    // Cancel download (reset to not downloaded)
                    updateLessonStatus(lessonId, DownloadStatusUi.NOT_DOWNLOADED, 0)
                    updateDownloadingState()
                }
                DownloadStatusUi.DOWNLOADED -> {
                    // Delete/remove download (reset to not downloaded)
                    updateLessonStatus(lessonId, DownloadStatusUi.NOT_DOWNLOADED, 0)
                    updateDownloadingState()
                }
            }
        }
    }

    fun onDownloadAllClicked() {
        if (_uiState.value.isDownloadingAll) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingAll = true) }

            val currentLessons = _uiState.value.lessons
            val notDownloadedLessons = currentLessons.filter {
                it.status == DownloadStatusUi.NOT_DOWNLOADED
            }

            if (notDownloadedLessons.isEmpty()) {
                _uiState.update { it.copy(isDownloadingAll = false) }
                return@launch
            }

            // Set all to downloading with 0% progress
            val updatedLessons = currentLessons.map { lesson ->
                if (lesson.status == DownloadStatusUi.NOT_DOWNLOADED) {
                    lesson.copy(status = DownloadStatusUi.DOWNLOADING, progress = 0)
                } else {
                    lesson
                }
            }
            _uiState.update { state ->
                state.copy(
                    lessons = updatedLessons,
                    hasOngoingDownload = true
                )
            }

            // Download each lesson with progressive updates
            notDownloadedLessons.forEach { lesson ->
                // Launch parallel downloads for each lesson
                launch {
                    // Simulate progressive download: 0% -> 100%
                    for (progress in 1..100 step 5) {
                        delay(75) // Update every 75ms (faster for batch)
                        updateLessonProgress(lesson.id, progress)
                    }
                    updateLessonStatus(lesson.id, DownloadStatusUi.DOWNLOADED, 100)
                }
            }

            // Wait for all downloads to complete
            delay(2000) // Approximate time for all to complete

            _uiState.update {
                it.copy(
                    isDownloadingAll = false,
                    hasOngoingDownload = false
                )
            }
        }
    }

    private fun updateLessonStatus(lessonId: String, newStatus: DownloadStatusUi, progress: Int) {
        _uiState.update { state ->
            val updatedLessons = state.lessons.map { lesson ->
                if (lesson.id == lessonId) {
                    lesson.copy(status = newStatus, progress = progress)
                } else {
                    lesson
                }
            }
            val completedCount = updatedLessons.count { it.status == DownloadStatusUi.DOWNLOADED }

            state.copy(
                lessons = updatedLessons,
                completedCount = completedCount
            )
        }
    }

    private fun updateLessonProgress(lessonId: String, progress: Int) {
        _uiState.update { state ->
            val updatedLessons = state.lessons.map { lesson ->
                if (lesson.id == lessonId && lesson.status == DownloadStatusUi.DOWNLOADING) {
                    lesson.copy(progress = progress)
                } else {
                    lesson
                }
            }

            state.copy(lessons = updatedLessons)
        }
    }

    private fun updateDownloadingState() {
        _uiState.update { state ->
            val hasOngoing = state.lessons.any { it.status == DownloadStatusUi.DOWNLOADING }
            state.copy(hasOngoingDownload = hasOngoing)
        }
    }

    fun retry() {
        loadLessons()
    }
}

