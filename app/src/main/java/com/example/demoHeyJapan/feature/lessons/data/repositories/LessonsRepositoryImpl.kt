package com.example.demoHeyJapan.feature.lessons.data.repositories

import com.example.demoHeyJapan.core.di.IoDispatcher
import com.example.demoHeyJapan.feature.lessons.data.datasources.local.LessonsLocalDataSource
import com.example.demoHeyJapan.feature.lessons.data.datasources.local.toDomain
import com.example.demoHeyJapan.feature.lessons.data.datasources.local.toEntity
import com.example.demoHeyJapan.feature.lessons.data.datasources.remote.LessonsRemoteDataSource
import com.example.demoHeyJapan.feature.lessons.data.models.toEntity
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonRow
import com.example.demoHeyJapan.feature.lessons.domain.repositories.LessonsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

class LessonsRepositoryImpl @Inject constructor(
    private val remoteDataSource: LessonsRemoteDataSource,
    private val localDataSource: LessonsLocalDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : LessonsRepository {

    override suspend fun getLessons(language: String): Result<List<LessonRow>> = withContext(ioDispatcher) {
        try {
            val response = remoteDataSource.fetchLessons(language)

            val lessons = response.lessons
                ?.mapNotNull { it.toEntity() }
                ?: emptyList()
            // cache
            if (lessons.isNotEmpty()) {
                val lessonEntities = lessons.map { it.toEntity(language) }
                localDataSource.cacheLessons(language, lessonEntities)
            }
            // Group by rowIndex
            val groupedLessons = lessons
                .groupBy { it.rowIndex }
                .map { (rowIndex, lessonsInRow) ->
                    LessonRow(rowIndex = rowIndex, lessons = lessonsInRow)
                }
                .sortedBy { it.rowIndex }

            Result.success(groupedLessons)
        } catch (e: IOException) {
            //  get from cache
            try {
                val cachedLessons = localDataSource.getCachedLessons(language)
                if (cachedLessons.isNotEmpty()) {
                    val lessons = cachedLessons.map { it.toDomain() }
                    val groupedLessons = lessons
                        .groupBy { it.rowIndex }
                        .map { (rowIndex, lessonsInRow) ->
                            LessonRow(rowIndex = rowIndex, lessons = lessonsInRow)
                        }
                        .sortedBy { it.rowIndex }
                    Result.success(groupedLessons)
                } else {
                    Result.failure(e)
                }
            } catch (_: Exception) {
                Result.failure(e)
            }
        }
    }
}

