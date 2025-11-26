package com.example.demoHeyJapan.feature.downloads.data.services

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Directory structure: baseDir/lessons/{lessonId}/
 */
@Singleton
class LessonFileStorageService @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val baseDir: File
        get() = File(context.filesDir, "lessons")


    fun getLessonDir(lessonId: String): File {
        return File(baseDir, lessonId).apply { mkdirs() }
    }


    fun getDetailJsonPath(lessonId: String): String {
        return File(getLessonDir(lessonId), "detail.json").absolutePath
    }

    fun getZipPath(lessonId: String): String {
        return File(getLessonDir(lessonId), "raw.zip").absolutePath
    }


    fun getContentDirPath(lessonId: String): String {
        return File(getLessonDir(lessonId), "content").apply { mkdirs() }.absolutePath
    }


    fun saveDetailJson(lessonId: String, jsonContent: String) {
        val file = File(getDetailJsonPath(lessonId))
        file.writeText(jsonContent)
    }


    fun unzipToContent(lessonId: String) {
        val zipFile = File(getZipPath(lessonId))
        val contentDir = File(getContentDirPath(lessonId))

        ZipInputStream(zipFile.inputStream()).use { zipInputStream ->
            var entry = zipInputStream.nextEntry
            while (entry != null) {
                val file = File(contentDir, entry.name)

                if (entry.isDirectory) {
                    file.mkdirs()
                } else {
                    file.parentFile?.mkdirs()
                    file.outputStream().use { outputStream ->
                        zipInputStream.copyTo(outputStream)
                    }
                }

                zipInputStream.closeEntry()
                entry = zipInputStream.nextEntry
            }
        }
    }


    fun deleteLessonFiles(lessonId: String) {
        getLessonDir(lessonId).deleteRecursively()
    }
}

