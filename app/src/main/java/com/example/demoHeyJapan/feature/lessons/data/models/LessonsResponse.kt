package com.example.demoHeyJapan.feature.lessons.data.models

import com.google.gson.annotations.SerializedName

data class LessonsResponse(
    @SerializedName("Lessons")
    val lessons: List<LessonDto>?
)

