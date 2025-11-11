package com.example.testapp.feature.lessons.data.models

import com.example.testapp.feature.lessons.domain.entities.Lesson

fun LessonDto.toEntity(): Lesson? {
    // Skip if required fields are null
    if (lessonName == null || indexMap == null || keyId == null) {
        return null
    }
    
    return Lesson(
        id = keyId,
        name = lessonName,
        iconUrl = iconShow,
        rowIndex = indexMap
    )
}

