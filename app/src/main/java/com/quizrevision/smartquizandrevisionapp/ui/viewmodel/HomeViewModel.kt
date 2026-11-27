package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizrevision.smartquizandrevisionapp.data.model.Course
import com.quizrevision.smartquizandrevisionapp.data.model.QuizResult
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val courses: List<Course> = emptyList(),
    val recentResults: List<QuizResult> = emptyList(),
    val totalQuizzesTaken: Int = 0,
    val averageScorePercent: Int = 0,
    val recentTopicName: String? = null,
    val recentTopicId: String? = null,
    val isLoading: Boolean = false
)

class HomeViewModel(
    private val repository: QuizRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.getCoursesFlow(),
        repository.getAllResultsFlow()
    ) { courses, results ->
        val totalTaken = results.size
        val avgScore = if (results.isNotEmpty()) {
            val totalScore = results.sumOf { it.score }
            val totalPossible = results.sumOf { it.total }
            if (totalPossible > 0) (totalScore * 100) / totalPossible else 0
        } else 0

        val mostRecentResult = results.firstOrNull()
        val recentTopic = mostRecentResult?.topicName
        val recentTopicId = mostRecentResult?.topicId ?: "t2_3"

        HomeUiState(
            courses = courses,
            recentResults = results.take(6),
            totalQuizzesTaken = totalTaken,
            averageScorePercent = avgScore,
            recentTopicName = recentTopic,
            recentTopicId = recentTopicId,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )
}
