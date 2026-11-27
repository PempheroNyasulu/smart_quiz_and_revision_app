package com.quizrevision.smartquizandrevisionapp

import com.quizrevision.smartquizandrevisionapp.data.SampleData
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource
import com.quizrevision.smartquizandrevisionapp.data.model.QuizResult
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for SampleData business logic and data structures.
 */
class SampleDataTest {

    @Test
    fun QR_UNIT_001_coursesAndTopicsStructure() {
        // Verify exactly 5 courses exist
        val courses = SampleData.courses
        assertEquals(5, courses.size)

        // Verify each course has 6 topics and each topic has questions with 4 options
        for (course in courses) {
            val topics = SampleData.topicsFor(course.id)
            assertEquals(6, topics.size)

            for (topic in topics) {
                val questions = SampleData.questionsFor(topic.id)
                assertTrue(questions.isNotEmpty())
                for (q in questions) {
                    assertEquals(4, q.options.size)
                    assertTrue(q.correctIndex in 0..3)
                }
            }
        }
    }

    @Test
    fun QR_UNIT_002_addQuizResultAndStats() {
        val initialCount = SampleData.quizzesCompletedCount()
        val newResult = QuizResult(
            id = "test_res_${System.currentTimeMillis()}",
            courseName = "Software Engineering",
            topicName = "Design Patterns",
            score = 10,
            total = 10,
            date = "Just now"
        )

        SampleData.addQuizResult(newResult)

        val updatedCount = SampleData.quizzesCompletedCount()
        assertEquals(initialCount + 1, updatedCount)
        assertEquals(newResult, SampleData.recentResults.first())
        assertTrue(SampleData.averageScorePercent() in 0..100)
    }

    @Test
    fun QR_UNIT_003_addAiQuestionsPersistence() {
        val topicId = "t1_1"
        val initialQuestions = SampleData.questionsFor(topicId).size

        val aiQuestion = Question(
            id = "ai_test_q1",
            topicId = topicId,
            text = "Unit Test AI Question?",
            options = listOf("A", "B", "C", "D"),
            correctIndex = 0,
            explanation = "Explanation for AI Question",
            source = QuestionSource.AI_GENERATED
        )

        SampleData.addAiQuestions(topicId, listOf(aiQuestion))

        val updatedQuestions = SampleData.questionsFor(topicId)
        assertEquals(initialQuestions + 1, updatedQuestions.size)
        assertTrue(updatedQuestions.any { it.id == "ai_test_q1" })
    }
}
