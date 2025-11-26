package com.example.demoHeyJapan.feature.downloads.domain.entities


enum class DownloadStatus {
    NOT_DOWNLOADED,
    FETCHING_DETAIL,
    DOWNLOADING_ZIP,
    UNZIPPING,
    COMPLETED,
    FAILED
}


