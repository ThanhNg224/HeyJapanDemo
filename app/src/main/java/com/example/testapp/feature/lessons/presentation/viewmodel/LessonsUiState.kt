package com.example.testapp.feature.lessons.presentation.viewmodel

import com.example.testapp.feature.lessons.domain.entities.LessonRow

sealed class LessonsUiState {
    object Loading : LessonsUiState()
    data class Success(val rows: List<LessonRow>) : LessonsUiState()
    data class Error(val message: String) : LessonsUiState()
}

