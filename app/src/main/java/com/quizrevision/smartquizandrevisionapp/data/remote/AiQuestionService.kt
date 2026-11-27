package com.quizrevision.smartquizandrevisionapp.data.remote

import com.quizrevision.smartquizandrevisionapp.data.model.Question

/**
 * Interface abstraction for AI Question Generation.
 * Swappable interface allowing any provider (Gemini, OpenAI, or Fake for testing) to be plugged in.
 */
interface AiQuestionService {

    suspend fun generateQuestions(
        courseName: String,
        topicName: String,
        difficulty: String,
        count: Int
    ): Result<List<Question>>
}
