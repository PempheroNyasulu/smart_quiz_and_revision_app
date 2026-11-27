package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.quizrevision.smartquizandrevisionapp.data.AppContainer

class ViewModelFactory(
    private val container: AppContainer,
    private val extraArgs: Map<String, Any> = emptyMap()
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(container.repository) as T
            }
            modelClass.isAssignableFrom(CourseSelectionViewModel::class.java) -> {
                CourseSelectionViewModel(container.repository) as T
            }
            modelClass.isAssignableFrom(TopicSelectionViewModel::class.java) -> {
                val courseId = extraArgs["courseId"] as? String ?: "c1"
                TopicSelectionViewModel(container.repository, courseId) as T
            }
            modelClass.isAssignableFrom(QuizViewModel::class.java) -> {
                val topicId = extraArgs["topicId"] as? String ?: "t1_1"
                QuizViewModel(container.repository, topicId) as T
            }
            modelClass.isAssignableFrom(ResultViewModel::class.java) -> {
                val topicId = extraArgs["topicId"] as? String ?: "t1_1"
                val score = extraArgs["score"] as? Int ?: 0
                val total = extraArgs["total"] as? Int ?: 0
                ResultViewModel(container.repository, topicId, score, total) as T
            }
            modelClass.isAssignableFrom(ProgressViewModel::class.java) -> {
                ProgressViewModel(container.repository) as T
            }
            modelClass.isAssignableFrom(AIGenerateViewModel::class.java) -> {
                AIGenerateViewModel(container.repository, container.connectivityObserver, container.preferenceManager) as T
            }
            modelClass.isAssignableFrom(AboutViewModel::class.java) -> {
                AboutViewModel() as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
