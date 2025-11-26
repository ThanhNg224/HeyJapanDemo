package com.example.testapp.feature.downloads.presentation.viewmodel

import com.example.testapp.feature.downloads.domain.entities.DownloadableLesson

data class  DownloadsUiState(
    val lessons: List<DownloadableLesson> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val isDownloadingAll: Boolean = false,
    val hasOngoingDownload: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

