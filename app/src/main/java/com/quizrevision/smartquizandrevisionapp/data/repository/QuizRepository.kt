package com.quizrevision.smartquizandrevisionapp.data.repository

import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizAnswerEntity
import com.quizrevision.smartquizandrevisionapp.data.model.Course
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.QuizResult
import com.quizrevision.smartquizandrevisionapp.data.model.Topic
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for app data, managing Room database and AI remote service.
 */
interface QuizRepository {

    fun getCoursesFlow(): Flow<List<Course>>
    suspend fun getCourse(courseId: String): Course?

    fun getTopicsForCourseFlow(courseId: String): Flow<List<Topic>>
    suspend fun getTopic(topicId: String): Topic?

    suspend fun getQuestionsForTopic(topicId: String): List<Question>

    suspend fun saveQuizResult(
        topicId: String,
        score: Int,
        total: Int,
        answers: Map<String, Int>
    ): String

    fun getRecentResultsFlow(): Flow<List<QuizResult>>
    fun getAllResultsFlow(): Flow<List<QuizResult>>
    suspend fun getResultById(resultId: String): QuizResult?
    suspend fun getAnswersForResult(resultId: String): List<QuizAnswerEntity>

    suspend fun generateAiQuestions(
        courseName: String,
        topicName: String,
        difficulty: String,
        count: Int
    ): Result<List<Question>>

    suspend fun saveAiQuestions(topicId: String, questions: List<Question>)

    fun calculatePercent(score: Int, total: Int): Int {
        return if (total > 0) (score * 100) / total else 0
    }
}
