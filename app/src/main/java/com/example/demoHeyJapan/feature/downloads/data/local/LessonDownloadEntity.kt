package com.example.demoHeyJapan.feature.downloads.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_downloads")
data class LessonDownloadEntity(
    @PrimaryKey
    val lessonId: String,
    val status: String,
    val progress: Int,
    val detailJsonPath: String? = null,
    val contentDirPath: String? = null,
    val zipPath: String? = null,
    val version: Int = 1,
    val lastUpdated: Long = System.currentTimeMillis()
)

