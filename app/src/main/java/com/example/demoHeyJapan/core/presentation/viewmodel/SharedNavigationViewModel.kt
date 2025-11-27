package com.example.demoHeyJapan.core.presentation.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject


@HiltViewModel
class SharedNavigationViewModel @Inject constructor() : ViewModel() {


    private val _selectedLessonData = MutableStateFlow<LessonDisplayData?>(null)
    val selectedLessonData: StateFlow<LessonDisplayData?> = _selectedLessonData.asStateFlow()


    private val _navigationEvent = MutableStateFlow<NavigationEvent?>(null)
    val navigationEvent: StateFlow<NavigationEvent?> = _navigationEvent.asStateFlow()

    fun selectLesson(lessonData: LessonDisplayData) {
        _selectedLessonData.value = lessonData
        _navigationEvent.value = NavigationEvent.NavigateToSearch
    }

    fun clearNavigationEvent() {
        _navigationEvent.value = null
    }

    fun clearSelectedLesson() {
        _selectedLessonData.value = null
    }

    data class LessonDisplayData(
        val id: String,
        val name: String,
        val iconUrl: String?
    )

    sealed class NavigationEvent {
        object NavigateToSearch : NavigationEvent()
    }
}

