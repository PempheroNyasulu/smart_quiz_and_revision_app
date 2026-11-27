package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizrevision.smartquizandrevisionapp.data.model.Course
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.Topic
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import com.quizrevision.smartquizandrevisionapp.util.ConnectivityObserver
import com.quizrevision.smartquizandrevisionapp.util.PreferenceManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class GenerationStatus { IDLE, LOADING, SUCCESS, ERROR }

data class AIGenerateUiState(
    val courses: List<Course> = emptyList(),
    val selectedCourse: Course? = null,
    val topics: List<Topic> = emptyList(),
    val selectedTopic: Topic? = null,
    val selectedDifficulty: String = "Medium",
    val selectedCount: Int = 5,
    val generationStatus: GenerationStatus = GenerationStatus.IDLE,
    val generatedQuestions: List<Question> = emptyList(),
    val isSaved: Boolean = false,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val isConfigured: Boolean = true
)

class AIGenerateViewModel(
    private val repository: QuizRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AIGenerateUiState(isConfigured = true)
    )
    val uiState: StateFlow<AIGenerateUiState> = _uiState.asStateFlow()

    init {
        observeNetwork()
        observeCoursesAndTopics()
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            connectivityObserver.observe().collect { status ->
                val offline = (status == ConnectivityObserver.Status.Unavailable)
                _uiState.update { it.copy(isOffline = offline) }
            }
        }
    }

    private fun observeCoursesAndTopics() {
        viewModelScope.launch {
            repository.getCoursesFlow().collect { courses ->
                if (courses.isEmpty()) return@collect

                val savedCourseId = preferenceManager.getAiCourseId(courses.first().id)
                val course = courses.firstOrNull { it.id == savedCourseId } ?: courses.first()

                repository.getTopicsForCourseFlow(course.id).collect { topics ->
                    if (topics.isEmpty()) return@collect
                    val savedTopicId = preferenceManager.getAiTopicId(topics.first().id)
                    val topic = topics.firstOrNull { it.id == savedTopicId } ?: topics.first()
                    val savedDifficulty = preferenceManager.getAiDifficulty("Medium")
                    val savedCount = preferenceManager.getAiCount(5)

                    _uiState.update {
                        it.copy(
                            courses = courses,
                            selectedCourse = course,
                            topics = topics,
                            selectedTopic = topic,
                            selectedDifficulty = savedDifficulty,
                            selectedCount = savedCount
                        )
                    }
                }
            }
        }
    }

    fun selectCourse(course: Course) {
        viewModelScope.launch {
            val topics = repository.getTopicsForCourseFlow(course.id).firstOrNull() ?: emptyList()
            val topic = topics.firstOrNull()
            _uiState.update {
                it.copy(
                    selectedCourse = course,
                    topics = topics,
                    selectedTopic = topic
                )
            }
            if (topic != null) {
                preferenceManager.saveAiPreferences(course.id, topic.id, _uiState.value.selectedDifficulty, _uiState.value.selectedCount)
            }
        }
    }

    fun selectTopic(topic: Topic) {
        val course = _uiState.value.selectedCourse ?: return
        _uiState.update { it.copy(selectedTopic = topic) }
        preferenceManager.saveAiPreferences(course.id, topic.id, _uiState.value.selectedDifficulty, _uiState.value.selectedCount)
    }

    fun selectDifficulty(difficulty: String) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
        val course = _uiState.value.selectedCourse
        val topic = _uiState.value.selectedTopic
        if (course != null && topic != null) {
            preferenceManager.saveAiPreferences(course.id, topic.id, difficulty, _uiState.value.selectedCount)
        }
    }

    fun selectCount(count: Int) {
        _uiState.update { it.copy(selectedCount = count) }
        val course = _uiState.value.selectedCourse
        val topic = _uiState.value.selectedTopic
        if (course != null && topic != null) {
            preferenceManager.saveAiPreferences(course.id, topic.id, _uiState.value.selectedDifficulty, count)
        }
    }

    fun generateQuestions() {
        val state = _uiState.value
        if (state.generationStatus == GenerationStatus.LOADING) return

        if (state.isOffline) {
            _uiState.update {
                it.copy(
                    generationStatus = GenerationStatus.ERROR,
                    errorMessage = "No connection right now. Please check your internet connection and try again."
                )
            }
            return
        }

        val courseName = state.selectedCourse?.name ?: return
        val topicName = state.selectedTopic?.name ?: return

        _uiState.update {
            it.copy(
                generationStatus = GenerationStatus.LOADING,
                isSaved = false,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = repository.generateAiQuestions(
                courseName = courseName,
                topicName = topicName,
                difficulty = state.selectedDifficulty,
                count = state.selectedCount
            )

            result.onSuccess { questions ->
                _uiState.update {
                    it.copy(
                        generationStatus = GenerationStatus.SUCCESS,
                        generatedQuestions = questions
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        generationStatus = GenerationStatus.ERROR,
                        errorMessage = exception.message ?: "Failed to generate AI questions."
                    )
                }
            }
        }
    }

    fun saveQuestions() {
        val state = _uiState.value
        val topic = state.selectedTopic ?: return
        if (state.generatedQuestions.isEmpty() || state.isSaved) return

        viewModelScope.launch {
            repository.saveAiQuestions(topic.id, state.generatedQuestions)
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun discardQuestions() {
        _uiState.update {
            it.copy(
                generationStatus = GenerationStatus.IDLE,
                generatedQuestions = emptyList(),
                isSaved = false
            )
        }
    }
}
