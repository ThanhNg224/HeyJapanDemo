package com.example.demoHeyJapan.feature.downloads.domain.entities

data class LessonDetail(
    val id: String,
    val idCountLesson: Int,
    val lessonName: String,
    val type: String,
    val language: String,
    val version: Int,
    val linkData: String,
    val iconShow: String? = null,
    val iconHidden: String? = null
)

