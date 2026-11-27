package com.quizrevision.smartquizandrevisionapp

import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreCalculatorTest {

    private val repository = object : QuizRepository {
        override fun getCoursesFlow() = throw NotImplementedError()
        override suspend fun getCourse(courseId: String) = throw NotImplementedError()
        override fun getTopicsForCourseFlow(courseId: String) = throw NotImplementedError()
        override suspend fun getTopic(topicId: String) = throw NotImplementedError()
        override suspend fun getQuestionsForTopic(topicId: String) = throw NotImplementedError()
        override suspend fun saveQuizResult(topicId: String, score: Int, total: Int, answers: Map<String, Int>) = throw NotImplementedError()
        override fun getRecentResultsFlow() = throw NotImplementedError()
        override fun getAllResultsFlow() = throw NotImplementedError()
        override suspend fun getResultById(resultId: String) = throw NotImplementedError()
        override suspend fun getAnswersForResult(resultId: String) = throw NotImplementedError()
        override suspend fun generateAiQuestions(courseName: String, topicName: String, difficulty: String, count: Int) = throw NotImplementedError()
        override suspend fun saveAiQuestions(topicId: String, questions: List<com.quizrevision.smartquizandrevisionapp.data.model.Question>) = throw NotImplementedError()
    }

    @Test
    fun testCalculatePercentSevenOfTen() {
        val result = repository.calculatePercent(7, 10)
        assertEquals(70, result)
    }

    @Test
    fun testCalculatePercentZeroOfTen() {
        val result = repository.calculatePercent(0, 10)
        assertEquals(0, result)
    }

    @Test
    fun testCalculatePercentFiveOfZero() {
        val result = repository.calculatePercent(5, 0)
        assertEquals(0, result)
    }
}
