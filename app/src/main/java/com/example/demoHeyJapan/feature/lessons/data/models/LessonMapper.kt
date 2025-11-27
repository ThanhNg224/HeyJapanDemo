package com.example.demoHeyJapan.feature.lessons.data.models

import com.example.demoHeyJapan.feature.lessons.domain.entities.Lesson
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonDisplayType

fun LessonDto.toEntity(): Lesson? {

    if (indexMap == null) {
        return null
    }
    
    return when (type) {
        "lesson" -> {
            if (id == null || lessonName == null) {
                return null
            }

            Lesson(
                id = id,
                name = lessonName,
                iconUrl = iconShow,
                rowIndex = indexMap,
                displayType = LessonDisplayType.LESSON
            )
        }
        "test" -> {
            val testId = id?.takeIf { it.isNotBlank() } ?: "test_$indexMap"
            Lesson(
                id = testId,
                name = "Review",
                iconUrl = null, // No icon
                rowIndex = indexMap,
                displayType = LessonDisplayType.TEST
            )
        }
        else -> null // Skip unknown types
    }
}

