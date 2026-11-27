package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val correctCount: Int = 0,
    val hasSubmittedCurrent: Boolean = false,
    val isFinished: Boolean = false,
    val finishedResultId: String? = null,
    val userAnswers: Map<String, Int> = emptyMap(),
    val topicName: String = "",
    val isLoading: Boolean = false
)

class QuizViewModel(
    private val repository: QuizRepository,
    private val topicId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState(isLoading = true))
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            val topic = repository.getTopic(topicId)
            val topicName = topic?.name ?: "Revision Topic"
            val questions = repository.getQuestionsForTopic(topicId)

            _uiState.update {
                it.copy(
                    questions = questions,
                    topicName = topicName,
                    isLoading = false
                )
            }
        }
    }

    fun selectOption(index: Int) {
        if (_uiState.value.hasSubmittedCurrent) return
        _uiState.update { it.copy(selectedOption = index) }
    }

    fun submitAnswer() {
        val currentState = _uiState.value
        val option = currentState.selectedOption ?: return
        if (currentState.hasSubmittedCurrent) return

        val currentQuestion = currentState.questions.getOrNull(currentState.currentIndex) ?: return
        val isCorrect = (option == currentQuestion.correctIndex)
        val newCorrectCount = if (isCorrect) currentState.correctCount + 1 else currentState.correctCount
        val updatedAnswers = currentState.userAnswers + (currentQuestion.id to option)

        _uiState.update {
            it.copy(
                hasSubmittedCurrent = true,
                correctCount = newCorrectCount,
                userAnswers = updatedAnswers
            )
        }
    }

    fun nextQuestion(onQuizComplete: (score: Int, total: Int) -> Unit) {
        val currentState = _uiState.value
        if (currentState.currentIndex == currentState.questions.lastIndex) {
            finishQuiz(onQuizComplete)
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOption = null,
                    hasSubmittedCurrent = false
                )
            }
        }
    }

    private fun finishQuiz(onQuizComplete: (score: Int, total: Int) -> Unit) {
        val currentState = _uiState.value
        if (currentState.isFinished) return

        viewModelScope.launch {
            val resultId = repository.saveQuizResult(
                topicId = topicId,
                score = currentState.correctCount,
                total = currentState.questions.size,
                answers = currentState.userAnswers
            )
            _uiState.update {
                it.copy(
                    isFinished = true,
                    finishedResultId = resultId
                )
            }
            onQuizComplete(currentState.correctCount, currentState.questions.size)
        }
    }
}
