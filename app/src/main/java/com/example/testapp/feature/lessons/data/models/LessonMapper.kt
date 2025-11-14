package com.example.testapp.feature.lessons.data.models

import com.example.testapp.feature.lessons.domain.entities.Lesson
import com.example.testapp.feature.lessons.domain.entities.LessonDisplayType

fun LessonDto.toEntity(): Lesson? {
    // indexMap is required for all items
    if (indexMap == null) {
        return null
    }
    
    return when (type) {
        "lesson" -> {
            // For lesson type, keyId and name are required
            if (keyId == null || lessonName == null) {
                return null
            }

            Lesson(
                id = keyId,
                name = lessonName,
                iconUrl = iconShow,
                rowIndex = indexMap,
                displayType = LessonDisplayType.LESSON
            )
        }
        "test" -> {
            // For test type, generate ID from indexMap if keyId is null
            val testId = keyId?.takeIf { it.isNotBlank() } ?: "test_$indexMap"

            Lesson(
                id = testId,
                name = "Review",
                iconUrl = null, // We'll use a local drawable
                rowIndex = indexMap,
                displayType = LessonDisplayType.TEST
            )
        }
        else -> null // Skip unknown types
    }
}

