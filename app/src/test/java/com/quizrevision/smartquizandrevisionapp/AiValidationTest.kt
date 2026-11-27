package com.quizrevision.smartquizandrevisionapp

import com.quizrevision.smartquizandrevisionapp.data.remote.RealAiQuestionService
import com.quizrevision.smartquizandrevisionapp.data.remote.GeminiApiService
import com.quizrevision.smartquizandrevisionapp.data.remote.dto.*
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class AiValidationTest {

    private fun createFakeApiService(jsonResponseText: String, statusCode: Int = 200): GeminiApiService {
        return object : GeminiApiService {
            override suspend fun generateContent(apiKey: String, request: GeminiRequestDto): Response<GeminiResponseDto> {
                if (statusCode != 200) {
                    return Response.error(statusCode, "Error body".toResponseBody(null))
                }
                val dto = GeminiResponseDto(
                    candidates = listOf(
                        GeminiCandidateDto(
                            content = GeminiContentDto(
                                parts = listOf(GeminiPartDto(text = jsonResponseText))
                            )
                        )
                    )
                )
                return Response.success(dto)
            }
        }
    }

    @Test
    fun testValidJsonParsingAndValidation() = runBlocking {
        val validJson = """
            [
              {
                "text": "What is clean architecture?",
                "options": ["Separation of concerns", "Single file app", "No testing", "Global variables"],
                "correctIndex": 0,
                "explanation": "Separation of concerns isolates layers."
              }
            ]
        """.trimIndent()

        val service = RealAiQuestionService(createFakeApiService(validJson), "fake_key")
        val result = service.generateQuestions("Course", "Topic", "Medium", 1)

        assertTrue(result.isSuccess)
        val questions = result.getOrNull()
        assertNotNull(questions)
        assertEquals(1, questions?.size)
        assertEquals("What is clean architecture?", questions?.first()?.text)
        assertEquals(4, questions?.first()?.options?.size)
        assertEquals(0, questions?.first()?.correctIndex)
    }

    @Test
    fun testPartlyInvalidAndDuplicatesFiltering() = runBlocking {
        val jsonWithInvalidAndDuplicates = """
            [
              {
                "text": "Valid Question 1?",
                "options": ["A", "B", "C", "D"],
                "correctIndex": 1,
                "explanation": "Valid explanation"
              },
              {
                "text": "Valid Question 1?",
                "options": ["A", "B", "C", "D"],
                "correctIndex": 1,
                "explanation": "Duplicate question text"
              },
              {
                "text": "Invalid Question",
                "options": ["A", "B"],
                "correctIndex": 0,
                "explanation": "Too few options"
              }
            ]
        """.trimIndent()

        val service = RealAiQuestionService(createFakeApiService(jsonWithInvalidAndDuplicates), "fake_key")
        val result = service.generateQuestions("Course", "Topic", "Medium", 3)

        assertTrue(result.isSuccess)
        val questions = result.getOrNull()
        assertNotNull(questions)
        assertEquals(1, questions?.size)
        assertEquals("Valid Question 1?", questions?.first()?.text)
    }

    @Test
    fun testMalformedJsonHandling() = runBlocking {
        val malformedJson = "{ broken json content"

        val service = RealAiQuestionService(createFakeApiService(malformedJson), "fake_key")
        val result = service.generateQuestions("Course", "Topic", "Medium", 1)

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertNotNull(exception)
        assertTrue(exception?.message?.contains("Malformed") == true)
    }

    @Test
    fun testEmptyJsonHandling() = runBlocking {
        val emptyJson = ""

        val service = RealAiQuestionService(createFakeApiService(emptyJson), "fake_key")
        val result = service.generateQuestions("Course", "Topic", "Medium", 1)

        assertTrue(result.isFailure)
    }
}
