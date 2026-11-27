package com.quizrevision.smartquizandrevisionapp

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.quizrevision.smartquizandrevisionapp.data.local.AppDatabase
import com.quizrevision.smartquizandrevisionapp.data.local.DefaultDataSeeder
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource
import com.quizrevision.smartquizandrevisionapp.data.remote.FakeAiQuestionService
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: QuizRepositoryImpl

    @Before
    fun setup() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        DefaultDataSeeder.seedIfEmpty(database)
        repository = QuizRepositoryImpl(database, FakeAiQuestionService())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testSeededDataAndCoursesFlow() = runBlocking {
        val courses = repository.getCoursesFlow().first()
        assertEquals(5, courses.size)
        assertTrue(courses.any { it.name == "Mobile Applications Development" })
    }

    @Test
    fun testSaveQuizResultOnceAndRetrieve() = runBlocking {
        val initialResults = repository.getAllResultsFlow().first().size

        val answers = mapOf(
            "q1_t2_3" to 0,
            "q2_t2_3" to 1
        )

        val resultId = repository.saveQuizResult(
            topicId = "t2_3",
            score = 2,
            total = 2,
            answers = answers
        )

        assertNotNull(resultId)
        val updatedResults = repository.getAllResultsFlow().first()
        assertEquals(initialResults + 1, updatedResults.size)

        val savedResult = repository.getResultById(resultId)
        assertNotNull(savedResult)
        assertEquals(2, savedResult?.score)
        assertEquals(2, savedResult?.total)

        val savedAnswers = repository.getAnswersForResult(resultId)
        assertEquals(2, savedAnswers.size)
    }

    @Test
    fun testSaveAiQuestionsAndCountsUpdate() = runBlocking {
        val topicId = "t1_1"
        val initialQuestions = repository.getQuestionsForTopic(topicId).size

        val aiQuestion = Question(
            id = "ai_repo_test_101",
            topicId = topicId,
            text = "What is memory-efficient data structures?",
            options = listOf("A", "B", "C", "D"),
            correctIndex = 0,
            explanation = "Memory-efficient structures minimize footprint.",
            source = QuestionSource.AI_GENERATED
        )

        repository.saveAiQuestions(topicId, listOf(aiQuestion))

        val updatedQuestions = repository.getQuestionsForTopic(topicId)
        assertEquals(initialQuestions + 1, updatedQuestions.size)
        assertTrue(updatedQuestions.any { it.id == "ai_repo_test_101" })
    }
}
