package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizrevision.smartquizandrevisionapp.data.model.Topic
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TopicSelectionUiState(
    val courseName: String = "",
    val topics: List<Topic> = emptyList(),
    val isLoading: Boolean = false
)

class TopicSelectionViewModel(
    private val repository: QuizRepository,
    private val courseId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(TopicSelectionUiState(isLoading = true))
    val uiState: StateFlow<TopicSelectionUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val course = repository.getCourse(courseId)
            val courseName = course?.name ?: "Course"

            repository.getTopicsForCourseFlow(courseId).collect { topics ->
                _uiState.update {
                    it.copy(
                        courseName = courseName,
                        topics = topics,
                        isLoading = false
                    )
                }
            }
        }
    }
}
