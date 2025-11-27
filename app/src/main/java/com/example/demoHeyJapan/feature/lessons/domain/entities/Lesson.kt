package com.example.demoHeyJapan.feature.lessons.domain.entities

data class Lesson(
    val id: String,
    val name: String,
    val iconUrl: String?,
    val rowIndex: Int,
    val displayType: LessonDisplayType = LessonDisplayType.LESSON
)

