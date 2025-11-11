package com.example.testapp.feature.lessons.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testapp.feature.lessons.domain.usecases.GetLessonsUseCase
import com.example.testapp.feature.lessons.presentation.viewmodel.LessonsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LessonsViewModel @Inject constructor(
    private val getLessonsUseCase: GetLessonsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<LessonsUiState>(LessonsUiState.Loading)
    val uiState: StateFlow<LessonsUiState> = _uiState.asStateFlow()

    fun loadLessons(language: String = "vn") {
        viewModelScope.launch {
            _uiState.value = LessonsUiState.Loading

            getLessonsUseCase(language)
                .onSuccess { rows ->
                    _uiState.value = LessonsUiState.Success(rows)
                }
                .onFailure { exception ->
                    _uiState.value = LessonsUiState.Error(
                        exception.message ?: "Unknown error occurred"
                    )
                }
        }
    }

    fun retry() {
        loadLessons()
    }
}

