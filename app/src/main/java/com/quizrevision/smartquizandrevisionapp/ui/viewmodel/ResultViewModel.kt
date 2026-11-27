package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizAnswerEntity
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResultUiState(
    val score: Int = 0,
    val total: Int = 0,
    val percent: Int = 0,
    val topicName: String = "",
    val courseName: String = "",
    val questions: List<Question> = emptyList(),
    val answers: List<QuizAnswerEntity> = emptyList(),
    val showReviewDialog: Boolean = false,
    val isLoading: Boolean = false
)

class ResultViewModel(
    private val repository: QuizRepository,
    private val topicId: String,
    private val score: Int,
    private val total: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultUiState(isLoading = true))
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val topic = repository.getTopic(topicId)
            val topicName = topic?.name ?: "Revision Topic"
            val courseName = if (topic != null) {
                repository.getCourse(topic.courseId)?.name ?: "Course"
            } else "Course"

            val questions = repository.getQuestionsForTopic(topicId)
            val percent = repository.calculatePercent(score, total)

            _uiState.update {
                it.copy(
                    score = score,
                    total = total,
                    percent = percent,
                    topicName = topicName,
                    courseName = courseName,
                    questions = questions,
                    isLoading = false
                )
            }
        }
    }

    fun setShowReviewDialog(show: Boolean) {
        _uiState.update { it.copy(showReviewDialog = show) }
    }
}
