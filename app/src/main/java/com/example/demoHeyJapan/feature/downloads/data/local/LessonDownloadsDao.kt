package com.example.demoHeyJapan.feature.downloads.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO for lesson download operations.
 */
@Dao
interface LessonDownloadsDao {

    @Query("SELECT * FROM lesson_downloads")
    fun observeAll(): Flow<List<LessonDownloadEntity>>

    @Query("SELECT * FROM lesson_downloads WHERE lessonId = :lessonId")
    suspend fun getById(lessonId: String): LessonDownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: LessonDownloadEntity)

    @Query("DELETE FROM lesson_downloads WHERE lessonId = :lessonId")
    suspend fun deleteById(lessonId: String)

    @Query("UPDATE lesson_downloads SET status = :status, progress = :progress WHERE lessonId = :lessonId")
    suspend fun updateProgress(lessonId: String, status: String, progress: Int)
}

