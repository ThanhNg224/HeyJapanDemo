package com.example.demoHeyJapan.feature.downloads.domain.entities


data class LessonDownloadInfo(
    val lessonId: String,
    val status: DownloadStatus,
    val progress: Int,
    val detailJsonPath: String? = null,
    val contentDirPath: String? = null,
    val zipPath: String? = null,
    val version: Int = 1,
    val lastUpdated: Long = System.currentTimeMillis()
)

