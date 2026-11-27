package com.quizrevision.smartquizandrevisionapp.data.remote

import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource
import kotlinx.coroutines.delay

/**
 * Fake implementation of AiQuestionService for unit/UI testing.
 */
class FakeAiQuestionService(
    var shouldFail: Boolean = false,
    var failureErrorMessage: String = "No connection right now. You can still practice with your saved and previously generated questions offline."
) : AiQuestionService {

    override suspend fun generateQuestions(
        courseName: String,
        topicName: String,
        difficulty: String,
        count: Int
    ): Result<List<Question>> {
        delay(1400)
        if (shouldFail) {
            return Result.failure(Exception(failureErrorMessage))
        }

        val questions = (1..count).map { idx ->
            Question(
                id = "ai_fake_q_${System.currentTimeMillis()}_$idx",
                topicId = "",
                text = "In $topicName ($difficulty level), question #$idx tests core concepts?",
                options = listOf(
                    "Separation of concerns & structured state",
                    "Hardcoding logic in views",
                    "Ignoring exceptions silently",
                    "Using global mutable singletons"
                ),
                correctIndex = 0,
                explanation = "Separation of concerns isolates state management from presentation.",
                source = QuestionSource.AI_GENERATED
            )
        }

        return Result.success(questions)
    }
}
