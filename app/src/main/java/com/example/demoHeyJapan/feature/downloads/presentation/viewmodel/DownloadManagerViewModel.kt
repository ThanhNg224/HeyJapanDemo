package com.example.demoHeyJapan.feature.downloads.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatusUi
import com.example.demoHeyJapan.feature.downloads.domain.usecases.DeleteDownloadedLessonUseCase
import com.example.demoHeyJapan.feature.downloads.domain.usecases.DownloadLessonUseCase
import com.example.demoHeyJapan.feature.downloads.domain.usecases.GetLessonsWithDownloadInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadManagerViewModel @Inject constructor(
    private val getLessonsWithDownloadInfoUseCase: GetLessonsWithDownloadInfoUseCase,
    private val downloadLessonUseCase: DownloadLessonUseCase,
    private val deleteDownloadedLessonUseCase: DeleteDownloadedLessonUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DownloadsUiState())
    val uiState: StateFlow<DownloadsUiState> = _uiState.asStateFlow()

    private val downloadJobs = mutableMapOf<String, Job>()

    init {
        loadLessons()
    }

    private fun loadLessons(language: String = "en") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getLessonsWithDownloadInfoUseCase(language)
                .onSuccess { downloadableLessons ->
                    _uiState.update {
                        it.copy(
                            lessons = downloadableLessons,
                            totalCount = downloadableLessons.size,
                            completedCount = downloadableLessons.count { lesson ->
                                lesson.status == DownloadStatusUi.DOWNLOADED
                            },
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
            val lesson = currentLessons.find { it.id == lessonId } ?: return@launch

            when (lesson.status) {
                DownloadStatusUi.NOT_DOWNLOADED -> {

                    val job = launch {
                        downloadLessonUseCase(lessonId).collect { downloadInfo ->
                            // Map domain model to UI model and update state
                            updateLessonFromDownloadInfo(downloadInfo)
                            updateDownloadingState()
                        }
                    }
                    downloadJobs[lessonId] = job
                }
                DownloadStatusUi.FETCHING_DETAIL,
                DownloadStatusUi.DOWNLOADING -> {
                    // Cancel the download job
                    downloadJobs[lessonId]?.cancel()
                    downloadJobs.remove(lessonId)

                    resetLessonToNotDownloaded(lessonId)
                    updateDownloadingState()

                    launch {
                        deleteDownloadedLessonUseCase(lessonId)
                    }
                }
                DownloadStatusUi.DOWNLOADED -> {

                    deleteDownloadedLessonUseCase(lessonId)
                        .onSuccess {
                            resetLessonToNotDownloaded(lessonId)
                            updateDownloadingState()
                        }
                        .onFailure {
                            _uiState.update { state ->
                                state.copy(error = "Failed to delete lesson")
                            }
                        }
                }
            }
        }
    }

    private fun updateLessonFromDownloadInfo(downloadInfo: com.example.demoHeyJapan.feature.downloads.domain.entities.LessonDownloadInfo) {
        _uiState.update { state ->
            val updatedLessons = state.lessons.map { lesson ->
                if (lesson.id == downloadInfo.lessonId) {
                    lesson.copy(
                        status = mapDownloadStatusToUi(downloadInfo.status),
                        progress = downloadInfo.progress
                    )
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

    private fun mapDownloadStatusToUi(status: com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus): DownloadStatusUi {
        return when (status) {
            com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus.NOT_DOWNLOADED,
            com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus.FAILED -> DownloadStatusUi.NOT_DOWNLOADED
            com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus.FETCHING_DETAIL -> DownloadStatusUi.FETCHING_DETAIL
            com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus.DOWNLOADING_ZIP,
            com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus.UNZIPPING -> DownloadStatusUi.DOWNLOADING
            com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus.COMPLETED -> DownloadStatusUi.DOWNLOADED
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

            val jobsList = mutableListOf<Job>()

            notDownloadedLessons.forEach { lesson ->
                val job = launch {
                    downloadLessonUseCase(lesson.id).collect { downloadInfo ->
                        updateLessonFromDownloadInfo(downloadInfo)
                        updateDownloadingState()
                    }
                }
                downloadJobs[lesson.id] = job
                jobsList.add(job)
            }


            jobsList.joinAll()

            _uiState.update {
                it.copy(
                    isDownloadingAll = false,
                    hasOngoingDownload = false
                )
            }
        }
    }

    private fun resetLessonToNotDownloaded(lessonId: String) {
        _uiState.update { state ->
            val updatedLessons = state.lessons.map { lesson ->
                if (lesson.id == lessonId) {
                    lesson.copy(
                        status = DownloadStatusUi.NOT_DOWNLOADED,
                        progress = 0
                    )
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

    private fun updateDownloadingState() {
        _uiState.update { state ->
            val hasOngoing = state.lessons.any { it.status == DownloadStatusUi.DOWNLOADING }
            state.copy(hasOngoingDownload = hasOngoing)
        }
    }

    fun cancelAllDownloads() {
        // Get list of downloading lessons for cleanup
        val downloadingLessonIds = _uiState.value.lessons
            .filter { it.status == DownloadStatusUi.FETCHING_DETAIL || it.status == DownloadStatusUi.DOWNLOADING }
            .map { it.id }

        val jobsToCancel = downloadJobs.values.toList()


        jobsToCancel.forEach { job ->
            job.cancel()
        }
        downloadJobs.clear()

        _uiState.update { state ->
            val updatedLessons = state.lessons.map { lesson ->
                if (lesson.status == DownloadStatusUi.FETCHING_DETAIL || lesson.status == DownloadStatusUi.DOWNLOADING) {
                    lesson.copy(
                        status = DownloadStatusUi.NOT_DOWNLOADED,
                        progress = 0
                    )
                } else {
                    lesson
                }
            }

            state.copy(
                lessons = updatedLessons,
                hasOngoingDownload = false,
                isDownloadingAll = false
            )
        }

        viewModelScope.launch {
            downloadingLessonIds.forEach { lessonId ->
                deleteDownloadedLessonUseCase(lessonId)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        downloadJobs.values.forEach { it.cancel() }
        downloadJobs.clear()
    }

    fun retry() {
        loadLessons()
    }
}

