package com.example.testapp.feature.lessons.data.repositories

import com.example.testapp.core.di.IoDispatcher
import com.example.testapp.feature.lessons.data.datasources.remote.LessonsRemoteDataSource
import com.example.testapp.feature.lessons.data.models.toEntity
import com.example.testapp.feature.lessons.domain.entities.LessonRow
import com.example.testapp.feature.lessons.domain.repositories.LessonsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LessonsRepositoryImpl @Inject constructor(
    private val remoteDataSource: LessonsRemoteDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : LessonsRepository {

    override suspend fun getLessons(language: String): Result<List<LessonRow>> = withContext(ioDispatcher) {
        try {
            val response = remoteDataSource.fetchLessons(language)

            // Filter and map lessons
            val lessons = response.lessons
                ?.filter { it.type == "lesson" }
                ?.mapNotNull { it.toEntity() }
                ?: emptyList()

            // Group by rowIndex
            val groupedLessons = lessons
                .groupBy { it.rowIndex }
                .map { (rowIndex, lessonsInRow) ->
                    LessonRow(rowIndex = rowIndex, lessons = lessonsInRow)
                }
                .sortedBy { it.rowIndex }

            Result.success(groupedLessons)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

