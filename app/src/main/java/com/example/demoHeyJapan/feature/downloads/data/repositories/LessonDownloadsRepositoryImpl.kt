package com.example.demoHeyJapan.feature.downloads.data.repositories

import com.example.demoHeyJapan.feature.downloads.data.local.LessonDownloadsDao
import com.example.demoHeyJapan.feature.downloads.data.local.toDomain
import com.example.demoHeyJapan.feature.downloads.data.local.toEntity
import com.example.demoHeyJapan.feature.downloads.data.remote.LessonDownloadRemoteDataSource
import com.example.demoHeyJapan.feature.downloads.data.services.LessonFileStorageService
import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatus
import com.example.demoHeyJapan.feature.downloads.domain.entities.LessonDownloadInfo
import com.example.demoHeyJapan.feature.downloads.domain.repositories.LessonDownloadsRepository
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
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
                handleFailure(lessonId)
                return@flow
            }

            val detailResponse = detailResult.getOrThrow()

            // Save detail JSON
            val detailJsonPath = fileStorageService.getDetailJsonPath(lessonId)
            val jsonContent = """
                {
                    "_id": "${detailResponse.id}",
                    "id_count_lesson": ${detailResponse.idCountLesson},
                    "lesson_name": "${detailResponse.lessonName}",
                    "type": "${detailResponse.type}",
                    "language": "${detailResponse.language}",
                    "version": ${detailResponse.version},
                    "link_data": "${detailResponse.linkData}",
                    "icon_show": "${detailResponse.iconShow ?: ""}",
                    "icon_hidden": "${detailResponse.iconHidden ?: ""}"
                }
            """.trimIndent()

            fileStorageService.saveDetailJson(lessonId, jsonContent)

            // Stage 2: DOWNLOADING_ZIP
            val zipInfo = LessonDownloadInfo(
                lessonId = lessonId,
                status = DownloadStatus.DOWNLOADING_ZIP,
                progress = 0,
                detailJsonPath = detailJsonPath
            )
            dao.insert(zipInfo.toEntity())
            emit(zipInfo)

            // Download zip with progress
            val zipPath = fileStorageService.getZipPath(lessonId)
            val downloadResult = remoteDataSource.downloadLessonZip(detailResponse.linkData)

            if (downloadResult.isFailure) {
                handleFailure(lessonId)
                return@flow
            }

            val (inputStream, contentLength) = downloadResult.getOrThrow()


            val zipFile = java.io.File(zipPath)
            inputStream.use { stream ->
                // Use BufferedOutputStream for better disk write performance
                zipFile.outputStream().buffered(16 * 1024).use { outputStream ->
                    var downloaded = 0L
                    var lastEmittedProgress = 0
                    var lastDbUpdateProgress = 0
                    val downloadRangeEnd = 92
                    val buffer = ByteArray(8 * 1024)
                    val estimatedTotalBytes = if (contentLength > 0) contentLength else 5_000_000L
                    var lastEmitTime = SystemClock.elapsedRealtime()
                    var lastDbUpdateTime = SystemClock.elapsedRealtime()
                    val minEmitIntervalMs = 200L
                    val minDbUpdateIntervalMs = 3000L // Update DB every 3 seconds max
                    val minDbUpdateProgressDelta = 5 // Or every 5% progress
                    var bytesRead: Int

                    while (stream.read(buffer).also { bytesRead = it } != -1) {
                        outputStream.write(buffer, 0, bytesRead)
                        downloaded += bytesRead

                        val rawProgress = ((downloaded.toDouble() / estimatedTotalBytes) * downloadRangeEnd).roundToInt()
                        val zipProgress = rawProgress.coerceIn(0, downloadRangeEnd)

                        val now = SystemClock.elapsedRealtime()
                        val timeSinceLastEmit = now - lastEmitTime

                        // Emit to UI when progress increases OR after 200ms
                        if (zipProgress > lastEmittedProgress || timeSinceLastEmit >= minEmitIntervalMs) {
                            lastEmittedProgress = zipProgress
                            lastEmitTime = now

                            // Batch database updates: only write every 3 seconds or 5% progress change
                            val timeSinceLastDbUpdate = now - lastDbUpdateTime
                            val progressDelta = zipProgress - lastDbUpdateProgress

                            if (progressDelta >= minDbUpdateProgressDelta || timeSinceLastDbUpdate >= minDbUpdateIntervalMs) {
                                dao.updateProgress(lessonId, DownloadStatus.DOWNLOADING_ZIP.name, zipProgress)
                                lastDbUpdateProgress = zipProgress
                                lastDbUpdateTime = now
                            }

                            emit(zipInfo.copy(progress = zipProgress, zipPath = zipPath))
                        }
                    }

                    // Final DB update to ensure we're at the correct progress
                    if (lastDbUpdateProgress != lastEmittedProgress) {
                        dao.updateProgress(lessonId, DownloadStatus.DOWNLOADING_ZIP.name, lastEmittedProgress)
                    }
                }
            }

            emit(zipInfo.copy(progress = 95, zipPath = zipPath))
            dao.updateProgress(lessonId, DownloadStatus.DOWNLOADING_ZIP.name, 95)

            //UNZIPPING (95-100%)
            val unzipInfo = LessonDownloadInfo(
                lessonId = lessonId,
                status = DownloadStatus.UNZIPPING,
                progress = 95,
                detailJsonPath = detailJsonPath,
                zipPath = zipPath
            )
            dao.insert(unzipInfo.toEntity())
            emit(unzipInfo)

            // Unzip content
            val contentDirPath = fileStorageService.getContentDirPath(lessonId)
            fileStorageService.unzipToContent(lessonId)

            emit(unzipInfo.copy(progress = 98, contentDirPath = contentDirPath))
            dao.updateProgress(lessonId, DownloadStatus.UNZIPPING.name, 98)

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

        } catch (e: kotlinx.coroutines.CancellationException) {

            try {
                withContext(kotlinx.coroutines.NonCancellable + Dispatchers.IO) {
                    dao.deleteById(lessonId)
                }
            } catch (_: Exception) {
            }
            throw e
        } catch (_: Exception) {
            handleFailure(lessonId)
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun deleteLesson(lessonId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {

                dao.deleteById(lessonId)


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

    private suspend fun handleFailure(lessonId: String) {
        val failedInfo = LessonDownloadInfo(
            lessonId = lessonId,
            status = DownloadStatus.FAILED,
            progress = 0
        )
        dao.insert(failedInfo.toEntity())
    }
}
