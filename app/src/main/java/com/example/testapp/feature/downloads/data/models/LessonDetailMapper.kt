package com.example.testapp.feature.downloads.data.models

import com.example.testapp.feature.downloads.domain.entities.LessonDetail

fun LessonDetailDto.toEntity(): LessonDetail {
    return LessonDetail(
        id = _id,
        idCountLesson = id_count_lesson,
        lessonName = lesson_name,
        type = type,
        language = language,
        version = version,
        linkData = link_data,
        iconShow = icon_show,
        iconHidden = icon_hidden
    )
}

