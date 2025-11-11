package com.example.testapp.feature.lessons.data.models

import com.google.gson.annotations.SerializedName

data class LessonDto(
    @SerializedName("id_count_lesson")
    val idCountLesson: Int?,
    @SerializedName("lesson_name")
    val lessonName: String?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("icon_show")
    val iconShow: String?,
    @SerializedName("index_map")
    val indexMap: Int?,
    @SerializedName("key_id")
    val keyId: String?
)

