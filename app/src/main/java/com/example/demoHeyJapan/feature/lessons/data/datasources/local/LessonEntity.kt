package com.example.demoHeyJapan.feature.lessons.data.datasources.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey
    val id: String,
    val language: String,
    val name: String,
    val iconUrl: String?,
    val rowIndex: Int,
    val displayType: String
)

