package com.example.testapp.feature.downloads.domain.entities

data class DownloadableLesson(
    val id: String,
    val name: String,
    val iconUrl: String?,
    val status: DownloadStatusUi = DownloadStatusUi.NOT_DOWNLOADED,
    val progress: Int = 0 // 0-100: 0 when NOT_DOWNLOADED, 0-100 when DOWNLOADING, 100 when DOWNLOADED
)

