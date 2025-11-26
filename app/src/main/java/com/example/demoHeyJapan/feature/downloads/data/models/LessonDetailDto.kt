package com.example.demoHeyJapan.feature.downloads.data.models

data class LessonDetailWrapperDto(
    val Lessons: LessonDetailDto
)

data class LessonDetailDto(
    val _id: String,
    val id_count_lesson: Int,
    val lesson_name: String,
    val type: String,
    val language: String,
    val version: Int,
    val link_data: String,
    val icon_show: String? = null,
    val icon_hidden: String? = null
)

