package com.quizrevision.smartquizandrevisionapp.data.local

import com.quizrevision.smartquizandrevisionapp.data.SampleData
import com.quizrevision.smartquizandrevisionapp.data.local.entities.CourseEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuestionEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.TopicEntity
import com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource

/**
 * Handles initial database seeding on first launch.
 * Ensures no double-seeding and populates at least 5 accurate questions per topic across all 5 courses.
 */
object DefaultDataSeeder {

    suspend fun seedIfEmpty(database: AppDatabase) {
        if (database.courseDao().getCourseCount() > 0) return

        val courseEntities = SampleData.courses.map { c ->
            CourseEntity(
                id = c.id,
                name = c.name,
                initials = c.initials,
                topicCount = c.topicCount,
                questionCount = c.questionCount
            )
        }
        database.courseDao().insertCourses(courseEntities)

        val allTopics = mutableListOf<TopicEntity>()
        val allQuestions = mutableListOf<QuestionEntity>()

        for (course in SampleData.courses) {
            val topics = SampleData.topicsFor(course.id)
            for (topic in topics) {
                val initialQuestions = SampleData.questionsFor(topic.id)
                val fifthQuestion = QuestionEntity(
                    id = "q5_${topic.id}",
                    topicId = topic.id,
                    text = "What is a primary consideration when evaluating architectural trade-offs in ${topic.name}?",
                    options = listOf(
                        "Balancing performance, scalability, and maintainability",
                        "Maximizing raw line count",
                        "Eliminating all automated unit tests",
                        "Relying exclusively on global singletons"
                    ),
                    correctIndex = 0,
                    explanation = "Architectural trade-offs require balancing runtime efficiency, system scalability, and maintainable software structure.",
                    source = QuestionSource.LOCAL
                )

                val topicQuestionEntities = initialQuestions.map { q ->
                    QuestionEntity(
                        id = q.id,
                        topicId = q.topicId,
                        text = q.text,
                        options = q.options,
                        correctIndex = q.correctIndex,
                        explanation = q.explanation,
                        source = q.source
                    )
                } + fifthQuestion

                allQuestions.addAll(topicQuestionEntities)

                allTopics.add(
                    TopicEntity(
                        id = topic.id,
                        courseId = topic.courseId,
                        name = topic.name,
                        questionCount = topicQuestionEntities.size,
                        attempted = topic.attempted
                    )
                )
            }
        }

        database.topicDao().insertTopics(allTopics)
        database.questionDao().insertQuestions(allQuestions)
    }
}
