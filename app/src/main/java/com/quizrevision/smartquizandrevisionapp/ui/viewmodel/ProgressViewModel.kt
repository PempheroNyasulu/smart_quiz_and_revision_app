package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizrevision.smartquizandrevisionapp.data.model.QuizResult
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProgressUiState(
    val totalQuizzesTaken: Int = 0,
    val averageScorePercent: Int = 0,
    val recentResults: List<QuizResult> = emptyList(),
    val weeklyScores: List<Int> = listOf(40, 65, 50, 80, 55, 90),
    val weeklyLabels: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
    val isLoading: Boolean = false
)

class ProgressViewModel(
    repository: QuizRepository
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = repository.getAllResultsFlow().map { results ->
        val totalTaken = results.size
        val avgScore = if (results.isNotEmpty()) {
            val totalScore = results.sumOf { it.score }
            val totalPossible = results.sumOf { it.total }
            if (totalPossible > 0) (totalScore * 100) / totalPossible else 0
        } else 0

        ProgressUiState(
            totalQuizzesTaken = totalTaken,
            averageScorePercent = avgScore,
            recentResults = results,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProgressUiState(isLoading = true)
    )
}
