package com.example.testapp.feature.downloads.data.repositories

import com.example.testapp.feature.downloads.data.local.LessonDownloadsDao
import com.example.testapp.feature.downloads.data.local.toDomain
import com.example.testapp.feature.downloads.data.local.toEntity
import com.example.testapp.feature.downloads.data.remote.LessonDownloadRemoteDataSource
import com.example.testapp.feature.downloads.data.services.LessonFileStorageService
import com.example.testapp.feature.downloads.domain.entities.DownloadStatus
import com.example.testapp.feature.downloads.domain.entities.LessonDownloadInfo
import com.example.testapp.feature.downloads.domain.repositories.LessonDownloadsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LessonDownloadsRepositoryImpl @Inject constructor(
    private val dao: LessonDownloadsDao,
    private val remoteDataSource: LessonDownloadRemoteDataSource,
    private val fileStorageService: LessonFileStorageService
) : LessonDownloadsRepository {

    override fun observeDownloads(): Flow<List<LessonDownloadInfo>> {
        return dao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun downloadLesson(lessonId: String): Flow<LessonDownloadInfo> = flow {
        try {

            val detailInfo = LessonDownloadInfo(
                lessonId = lessonId,
                status = DownloadStatus.FETCHING_DETAIL,
                progress = 0
            )
            dao.insert(detailInfo.toEntity())
            emit(detailInfo)

            // Fetch lesson detail
            val detailResult = remoteDataSource.fetchLessonDetail(lessonId)
            if (detailResult.isFailure) {
                handleFailure(lessonId, detailResult.exceptionOrNull())
                return@flow
            }

            val detailResponse = detailResult.getOrThrow()

            // Save detail JSON
            val detailJsonPath = fileStorageService.getDetailJsonPath(lessonId)
            val jsonContent = """
                {
                    "_id": "${detailResponse._id}",
                    "id_count_lesson": ${detailResponse.id_count_lesson},
                    "lesson_name": "${detailResponse.lesson_name}",
                    "type": "${detailResponse.type}",
                    "language": "${detailResponse.language}",
                    "version": ${detailResponse.version},
                    "link_data": "${detailResponse.link_data}",
                    "icon_show": "${detailResponse.icon_show ?: ""}",
                    "icon_hidden": "${detailResponse.icon_hidden ?: ""}"
                }
            """.trimIndent()

            fileStorageService.saveDetailJson(lessonId, jsonContent)

            emit(detailInfo.copy(progress = 10, detailJsonPath = detailJsonPath))
            dao.updateProgress(lessonId, DownloadStatus.FETCHING_DETAIL.name, 10)

            // Stage 2: DOWNLOADING_ZIP (10-80%)
            val zipInfo = LessonDownloadInfo(
                lessonId = lessonId,
                status = DownloadStatus.DOWNLOADING_ZIP,
                progress = 10,
                detailJsonPath = detailJsonPath
            )
            dao.insert(zipInfo.toEntity())
            emit(zipInfo)

            // Download zip with progress
            val zipPath = fileStorageService.getZipPath(lessonId)
            val downloadResult = remoteDataSource.downloadLessonZip(detailResponse.link_data)

            if (downloadResult.isFailure) {
                handleFailure(lessonId, downloadResult.exceptionOrNull())
                return@flow
            }

            val (inputStream, contentLength) = downloadResult.getOrThrow()

            // Stream download with progress updates
            val zipFile = java.io.File(zipPath)
            zipFile.outputStream().use { outputStream ->
                var downloaded = 0L
                val buffer = ByteArray(8192)
                var bytesRead: Int

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                    downloaded += bytesRead


                    val zipProgress = if (contentLength > 0) {
                        10 + ((downloaded.toFloat() / contentLength) * 70).toInt()
                    } else {
                        50
                    }

                    if (downloaded % (1024 * 100) == 0L) { // Update every 100KB
                        dao.updateProgress(lessonId, DownloadStatus.DOWNLOADING_ZIP.name, zipProgress)
                        emit(zipInfo.copy(progress = zipProgress, zipPath = zipPath))
                    }
                }
            }

            emit(zipInfo.copy(progress = 80, zipPath = zipPath))
            dao.updateProgress(lessonId, DownloadStatus.DOWNLOADING_ZIP.name, 80)

            // Stage 3: UNZIPPING (80-100%)
            val unzipInfo = LessonDownloadInfo(
                lessonId = lessonId,
                status = DownloadStatus.UNZIPPING,
                progress = 80,
                detailJsonPath = detailJsonPath,
                zipPath = zipPath
            )
            dao.insert(unzipInfo.toEntity())
            emit(unzipInfo)

            // Unzip content
            val contentDirPath = fileStorageService.getContentDirPath(lessonId)
            fileStorageService.unzipToContent(lessonId)

            emit(unzipInfo.copy(progress = 90, contentDirPath = contentDirPath))
            dao.updateProgress(lessonId, DownloadStatus.UNZIPPING.name, 90)

            // COMPLETED
            val completedInfo = LessonDownloadInfo(
                lessonId = lessonId,
                status = DownloadStatus.COMPLETED,
                progress = 100,
                detailJsonPath = detailJsonPath,
                zipPath = zipPath,
                contentDirPath = contentDirPath
            )
            dao.insert(completedInfo.toEntity())
            emit(completedInfo)

        } catch (e: Exception) {
            handleFailure(lessonId, e)
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun deleteLesson(lessonId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Delete from Room
                dao.deleteById(lessonId)

                // Delete files
                fileStorageService.deleteLessonFiles(lessonId)

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getDownloadInfo(lessonId: String): LessonDownloadInfo? {
        return withContext(Dispatchers.IO) {
            dao.getById(lessonId)?.toDomain()
        }
    }

    private suspend fun handleFailure(lessonId: String, exception: Throwable?) {
        val failedInfo = LessonDownloadInfo(
            lessonId = lessonId,
            status = DownloadStatus.FAILED,
            progress = 0
        )
        dao.insert(failedInfo.toEntity())
    }
}

