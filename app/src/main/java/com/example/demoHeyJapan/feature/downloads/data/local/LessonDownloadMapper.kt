package com.example.demoHeyJapan.feature.downloads.data.local

import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus
import com.example.demoHeyJapan.feature.downloads.domain.entities.LessonDownloadInfo

/**
 * Mapper between Room entity and domain model.
 */
fun LessonDownloadEntity.toDomain(): LessonDownloadInfo {
    return LessonDownloadInfo(
        lessonId = this.lessonId,
        status = DownloadStatus.valueOf(this.status),
        progress = this.progress,
        detailJsonPath = this.detailJsonPath,
        contentDirPath = this.contentDirPath,
        zipPath = this.zipPath,
        version = this.version,
        lastUpdated = this.lastUpdated
    )
}

fun LessonDownloadInfo.toEntity(): LessonDownloadEntity {
    return LessonDownloadEntity(
        lessonId = this.lessonId,
        status = this.status.name,
        progress = this.progress,
        detailJsonPath = this.detailJsonPath,
        contentDirPath = this.contentDirPath,
        zipPath = this.zipPath,
        version = this.version,
        lastUpdated = this.lastUpdated
    )
}

