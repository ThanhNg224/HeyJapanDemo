package com.example.testapp.feature.lessons.presentation.viewmodel

import android.util.Log
import com.example.testapp.feature.lessons.domain.entities.LessonRow

sealed class LessonsUiState {
    object Loading : LessonsUiState()
    data class Success(val rows: List<LessonRow>) : LessonsUiState(){
        init {
            Log.d("AllLessons", "Lessons loaded: $rows")
        }
    }

    data class Error(val message: String) : LessonsUiState()
}

