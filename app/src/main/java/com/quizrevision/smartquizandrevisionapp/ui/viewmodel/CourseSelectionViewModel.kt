package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizrevision.smartquizandrevisionapp.data.model.Course
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CourseSelectionUiState(
    val courses: List<Course> = emptyList(),
    val isLoading: Boolean = false
)

class CourseSelectionViewModel(
    repository: QuizRepository
) : ViewModel() {

    val uiState: StateFlow<CourseSelectionUiState> = repository.getCoursesFlow()
        .map { courses -> CourseSelectionUiState(courses = courses, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CourseSelectionUiState(isLoading = true)
        )
}
