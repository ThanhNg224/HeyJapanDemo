package com.example.demoHeyJapan.feature.lessons.data.datasources.local

import com.example.demoHeyJapan.feature.lessons.domain.entities.Lesson
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonDisplayType

fun LessonEntity.toDomain(): Lesson {
    return Lesson(
        id = id,
        name = name,
        iconUrl = iconUrl,
        rowIndex = rowIndex,
        displayType = when (displayType) {
            "TEST" -> LessonDisplayType.TEST
            else -> LessonDisplayType.LESSON
        }
    )
}

fun Lesson.toEntity(language: String): LessonEntity {
    return LessonEntity(
        id = id,
        language = language,
        name = name,
        iconUrl = iconUrl,
        rowIndex = rowIndex,
        displayType = when (displayType) {
            LessonDisplayType.TEST -> "TEST"
            LessonDisplayType.LESSON -> "LESSON"
        }
    )
}

