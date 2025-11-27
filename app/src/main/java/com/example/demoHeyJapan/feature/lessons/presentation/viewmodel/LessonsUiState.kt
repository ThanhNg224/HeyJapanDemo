package com.example.demoHeyJapan.feature.lessons.presentation.viewmodel

import android.util.Log
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonRow

sealed class LessonsUiState {
    object Loading : LessonsUiState()
    data class Success(val rows: List<LessonRow>) : LessonsUiState() {
        init {
            Log.d("LessonsUiState", "Success state with $rows rows")
        }
    }
    data class Error(val message: String) : LessonsUiState()
}

