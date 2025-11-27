package com.example.demoHeyJapan.feature.lessons.data.datasources.local

import javax.inject.Inject

class LessonsLocalDataSource @Inject constructor(
    private val lessonsDao: LessonsDao
) {
    suspend fun getCachedLessons(language: String): List<LessonEntity> {
        return lessonsDao.getLessonsByLanguage(language)
    }

    suspend fun cacheLessons(language: String, lessons: List<LessonEntity>) {
        lessonsDao.deleteLessonsByLanguage(language)
        lessonsDao.insertLessons(lessons)
    }

}

