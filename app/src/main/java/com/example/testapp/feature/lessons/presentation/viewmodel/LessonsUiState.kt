package com.example.testapp.feature.lessons.presentation.viewmodel

import android.util.Log
import com.example.testapp.feature.lessons.domain.entities.LessonRow

sealed class LessonsUiState {
    object Loading : LessonsUiState()
    data class Success(val rows: List<LessonRow>) : LessonsUiState(){
        init {
            Log.d("LessonsUiState", "Success state initialized with ${rows.size} rows")
        }
    }

    data class Error(val message: String) : LessonsUiState()
}

