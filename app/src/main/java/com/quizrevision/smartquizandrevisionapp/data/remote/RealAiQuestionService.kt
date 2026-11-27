package com.quizrevision.smartquizandrevisionapp.data.remote

import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource
import com.quizrevision.smartquizandrevisionapp.data.remote.dto.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Real implementation of AiQuestionService using Retrofit & Google Gemini API.
 * Endpoint: POST https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key={apiKey}
 * Documentation: https://ai.google.dev/api/rest/v1beta/models/generateContent
 */
class RealAiQuestionService(
    private val apiService: GeminiApiService,
    private val apiKey: String
) : AiQuestionService {

    private val jsonParser = Json { ignoreUnknownKeys = true; isLenient = true }

    override suspend fun generateQuestions(
        courseName: String,
        topicName: String,
        difficulty: String,
        count: Int
    ): Result<List<Question>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(Exception("AI is not configured. Missing API key in local.properties."))
        }

        val prompt = """
            Generate exactly $count multiple-choice revision questions for university students studying the course "$courseName", topic "$topicName", difficulty level "$difficulty".
            Format output as a strict JSON array of objects. Do not include markdown code block backticks.
            Each object MUST have these fields:
            "text": String (non-empty question statement)
            "options": Array of 4 Strings (non-empty choices)
            "correctIndex": Int (0, 1, 2, or 3 representing the single correct option index)
            "explanation": String (1-2 sentences explaining why the correct answer is right)
        """.trimIndent()

        val request = GeminiRequestDto(
            contents = listOf(
                GeminiContentDto(parts = listOf(GeminiPartDto(text = prompt)))
            ),
            generationConfig = GeminiGenerationConfigDto(temperature = 0.2, responseMimeType = "application/json")
        )

        var attempts = 0
        var lastException: Exception? = null

        while (attempts < 2) {
            attempts++
            try {
                val response = apiService.generateContent(apiKey, request)
                if (!response.isSuccessful) {
                    val code = response.code()
                    val errorMsg = when (code) {
                        401, 403 -> "Invalid or missing API key ($code). Check your AI configuration."
                        429 -> "Rate limit exceeded ($code). Please wait a moment before retrying."
                        in 500..599 -> "AI server error ($code). Please try again later."
                        else -> "HTTP error $code while requesting AI questions."
                    }
                    return@withContext Result.failure(Exception(errorMsg))
                }

                val body = response.body()
                val rawText = body?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?.trim()
                    ?.removePrefix("```json")
                    ?.removePrefix("```")
                    ?.removeSuffix("```")
                    ?.trim()

                if (rawText.isNullOrBlank()) {
                    lastException = Exception("Received empty response from AI service.")
                    continue
                }

                val dtos = try {
                    jsonParser.decodeFromString<List<AiQuestionDto>>(rawText)
                } catch (e: Exception) {
                    lastException = Exception("Malformed response from AI service.")
                    continue
                }

                val validQuestions = validateAndMapDtos(dtos, topicName)
                if (validQuestions.isEmpty()) {
                    lastException = Exception("No valid questions could be extracted from AI response.")
                    continue
                }

                return@withContext Result.success(validQuestions)
            } catch (e: UnknownHostException) {
                return@withContext Result.failure(Exception("No connection right now. You can still practice with your saved and previously generated questions offline."))
            } catch (e: SocketTimeoutException) {
                return@withContext Result.failure(Exception("Request timed out. Please check your internet connection and try again."))
            } catch (e: IOException) {
                return@withContext Result.failure(Exception("No connection right now. You can still practice with your saved and previously generated questions offline."))
            } catch (e: Exception) {
                lastException = e
            }
        }

        return@withContext Result.failure(lastException ?: Exception("Failed to generate AI questions."))
    }

    private fun validateAndMapDtos(dtos: List<AiQuestionDto>, topicName: String): List<Question> {
        val seenTexts = mutableSetOf<String>()
        val result = mutableListOf<Question>()

        dtos.forEachIndexed { index, dto ->
            val text = dto.text.trim()
            val options = dto.options.map { it.trim() }
            val explanation = dto.explanation.trim()
            val normalizedText = text.lowercase().replace(Regex("[^a-z0-9]"), "")

            if (text.isNotBlank() &&
                options.size == 4 &&
                options.all { it.isNotBlank() } &&
                dto.correctIndex in 0..3 &&
                explanation.isNotBlank() &&
                !seenTexts.contains(normalizedText)
            ) {
                seenTexts.add(normalizedText)
                result.add(
                    Question(
                        id = "ai_q_${System.currentTimeMillis()}_${index + 1}",
                        topicId = "",
                        text = text,
                        options = options,
                        correctIndex = dto.correctIndex,
                        explanation = explanation,
                        source = QuestionSource.AI_GENERATED
                    )
                )
            }
        }

        return result
    }
}
