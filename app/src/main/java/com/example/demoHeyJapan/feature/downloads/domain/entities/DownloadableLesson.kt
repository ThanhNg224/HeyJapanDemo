package com.example.demoHeyJapan.feature.downloads.domain.entities

data class DownloadableLesson(
    val id: String,
    val name: String,
    val iconUrl: String?,
    val status: DownloadStatusUi = DownloadStatusUi.NOT_DOWNLOADED,
    val progress: Int = 0
)

