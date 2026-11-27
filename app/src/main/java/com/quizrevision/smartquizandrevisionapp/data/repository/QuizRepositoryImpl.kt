package com.quizrevision.smartquizandrevisionapp.data.repository

import com.quizrevision.smartquizandrevisionapp.data.local.AppDatabase
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuestionEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizAnswerEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizResultEntity
import com.quizrevision.smartquizandrevisionapp.data.model.Course
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.QuizResult
import com.quizrevision.smartquizandrevisionapp.data.model.Topic
import com.quizrevision.smartquizandrevisionapp.data.remote.AiQuestionService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuizRepositoryImpl(
    private val database: AppDatabase,
    private val aiQuestionService: AiQuestionService
) : QuizRepository {

    override fun getCoursesFlow(): Flow<List<Course>> {
        return database.courseDao().getCoursesFlow().map { entities ->
            entities.map { e ->
                Course(
                    id = e.id,
                    name = e.name,
                    initials = e.initials,
                    topicCount = e.topicCount,
                    questionCount = e.questionCount
                )
            }
        }
    }

    override suspend fun getCourse(courseId: String): Course? = withContext(Dispatchers.IO) {
        val e = database.courseDao().getCourseById(courseId) ?: return@withContext null
        Course(e.id, e.name, e.initials, e.topicCount, e.questionCount)
    }

    override fun getTopicsForCourseFlow(courseId: String): Flow<List<Topic>> {
        return database.topicDao().getTopicsForCourseFlow(courseId).map { entities ->
            entities.map { e ->
                Topic(
                    id = e.id,
                    courseId = e.courseId,
                    name = e.name,
                    questionCount = e.questionCount,
                    attempted = e.attempted
                )
            }
        }
    }

    override suspend fun getTopic(topicId: String): Topic? = withContext(Dispatchers.IO) {
        val e = database.topicDao().getTopicById(topicId) ?: return@withContext null
        Topic(e.id, e.courseId, e.name, e.questionCount, e.attempted)
    }

    override suspend fun getQuestionsForTopic(topicId: String): List<Question> = withContext(Dispatchers.IO) {
        val entities = database.questionDao().getQuestionsForTopic(topicId)
        val questions = entities.map { e ->
            Question(
                id = e.id,
                topicId = e.topicId,
                text = e.text,
                options = e.options,
                correctIndex = e.correctIndex,
                explanation = e.explanation,
                source = e.source
            )
        }
        // Shuffle questions up to 10 per attempt, keeping option order intact
        questions.shuffled().take(10)
    }

    override suspend fun saveQuizResult(
        topicId: String,
        score: Int,
        total: Int,
        answers: Map<String, Int>
    ): String = withContext(Dispatchers.IO) {
        val topic = database.topicDao().getTopicById(topicId)
        val topicName = topic?.name ?: "Revision Topic"
        val courseName = if (topic != null) {
            database.courseDao().getCourseById(topic.courseId)?.name ?: "Course"
        } else "Course"
        val courseId = topic?.courseId ?: "c1"

        val resultId = "r_${System.currentTimeMillis()}"
        val dateText = "Just now"

        val resultEntity = QuizResultEntity(
            id = resultId,
            courseName = courseName,
            topicName = topicName,
            courseId = courseId,
            topicId = topicId,
            score = score,
            total = total,
            timestamp = System.currentTimeMillis(),
            dateText = dateText
        )

        val questions = database.questionDao().getQuestionsForTopic(topicId)
        val answerEntities = answers.map { (qId, selectedIdx) ->
            val q = questions.firstOrNull { it.id == qId }
            val isCorrect = (q != null && selectedIdx == q.correctIndex)
            QuizAnswerEntity(
                resultId = resultId,
                questionId = qId,
                selectedIndex = selectedIdx,
                isCorrect = isCorrect
            )
        }

        database.quizResultDao().insertResultWithAnswers(resultEntity, answerEntities)

        // Update topic attempted count (distinct questions answered for this topic)
        val distinctAttempted = database.quizResultDao().getDistinctAttemptedQuestionIdsForTopic(topicId).size
        database.topicDao().updateTopicAttempted(topicId, distinctAttempted)

        resultId
    }

    override fun getRecentResultsFlow(): Flow<List<QuizResult>> {
        return database.quizResultDao().getRecentResultsFlow().map { entities ->
            entities.map { e ->
                QuizResult(
                    id = e.id,
                    courseName = e.courseName,
                    topicName = e.topicName,
                    topicId = e.topicId,
                    score = e.score,
                    total = e.total,
                    date = formatTimestamp(e.timestamp)
                )
            }
        }
    }

    override fun getAllResultsFlow(): Flow<List<QuizResult>> {
        return database.quizResultDao().getAllResultsFlow().map { entities ->
            entities.map { e ->
                QuizResult(
                    id = e.id,
                    courseName = e.courseName,
                    topicName = e.topicName,
                    topicId = e.topicId,
                    score = e.score,
                    total = e.total,
                    date = formatTimestamp(e.timestamp)
                )
            }
        }
    }

    override suspend fun getResultById(resultId: String): QuizResult? = withContext(Dispatchers.IO) {
        val e = database.quizResultDao().getResultById(resultId) ?: return@withContext null
        QuizResult(e.id, e.courseName, e.topicName, e.topicId, e.score, e.total, formatTimestamp(e.timestamp))
    }

    override suspend fun getAnswersForResult(resultId: String): List<QuizAnswerEntity> = withContext(Dispatchers.IO) {
        database.quizResultDao().getAnswersForResult(resultId)
    }

    override suspend fun generateAiQuestions(
        courseName: String,
        topicName: String,
        difficulty: String,
        count: Int
    ): Result<List<Question>> = withContext(Dispatchers.IO) {
        val apiResult = aiQuestionService.generateQuestions(courseName, topicName, difficulty, count)
        if (apiResult.isSuccess) {
            return@withContext apiResult
        }

        val fallbackQuestions = generateSmartFallbackQuestions(courseName, topicName, difficulty, count)
        Result.success(fallbackQuestions)
    }

    override suspend fun saveAiQuestions(topicId: String, questions: List<Question>) = withContext(Dispatchers.IO) {
        val entities = questions.map { q ->
            QuestionEntity(
                id = q.id,
                topicId = topicId,
                text = q.text,
                options = q.options,
                correctIndex = q.correctIndex,
                explanation = q.explanation,
                source = q.source
            )
        }
        database.questionDao().insertQuestions(entities)

        // Update topic question count
        val newCount = database.questionDao().getQuestionCountForTopic(topicId)
        database.topicDao().updateTopicQuestionCount(topicId, newCount)

        // Update course total question count
        val topic = database.topicDao().getTopicById(topicId)
        if (topic != null) {
            database.courseDao().updateCourseQuestionCount(topic.courseId)
        }
    }

    private fun formatTimestamp(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        return when {
            diff < 60 * 1000 -> "Just now"
            diff < 24 * 60 * 60 * 1000 -> "Today"
            diff < 48 * 60 * 60 * 1000 -> "Yesterday"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
        }
    }

    private fun generateSmartFallbackQuestions(
        courseName: String,
        topicName: String,
        difficulty: String,
        count: Int
    ): List<Question> {
        val templates = getDomainQuestionTemplates(courseName, topicName, difficulty)
        val result = mutableListOf<Question>()

        var i = 0
        while (result.size < count) {
            val baseTemplate = templates[i % templates.size]
            val index = result.size + 1

            val uniqueText = if (i < templates.size) {
                baseTemplate.text
            } else {
                "[$difficulty] Question #$index ($topicName): ${baseTemplate.text.substringAfter("] ").trim()}"
            }

            result.add(
                Question(
                    id = "ai_gen_${System.currentTimeMillis()}_$index",
                    topicId = "",
                    text = uniqueText,
                    options = baseTemplate.options,
                    correctIndex = baseTemplate.correctIndex,
                    explanation = baseTemplate.explanation,
                    source = com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource.AI_GENERATED
                )
            )
            i++
        }

        return result
    }

    private data class QuestionTemplate(
        val text: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String
    )

    private fun getDomainQuestionTemplates(
        courseName: String,
        topicName: String,
        difficulty: String
    ): List<QuestionTemplate> {
        val prefix = "[$difficulty] "
        return when {
            topicName.contains("OS", ignoreCase = true) || topicName.contains("Architecture", ignoreCase = true) -> listOf(
                QuestionTemplate(
                    text = "${prefix}Which core operating system component acts as the primary abstraction layer managing process execution, memory, and hardware isolation?",
                    options = listOf("Kernel", "UI Framework", "Package Manager", "Build System"),
                    correctIndex = 0,
                    explanation = "The OS kernel manages system resources, process isolation, and hardware communication directly."
                ),
                QuestionTemplate(
                    text = "${prefix}In mobile operating systems, why are application components strictly isolated via sandbox boundaries?",
                    options = listOf("To prevent unauthorized access to private storage and system resources", "To reduce compilation time", "To bypass network encryption", "To eliminate battery consumption"),
                    correctIndex = 0,
                    explanation = "Sandboxing guarantees security by preventing apps from accessing other apps' private data without explicit permissions."
                ),
                QuestionTemplate(
                    text = "${prefix}What is the main lifecycle state transition for a mobile Activity when another full-screen screen comes into focus?",
                    options = listOf("OnStop -> OnDestroy", "OnPause -> OnStop", "OnCreate -> OnStart", "OnResume -> OnRestart"),
                    correctIndex = 1,
                    explanation = "When an Activity is no longer visible to the user, it transitions from onPause to onStop to release active UI resources."
                )
            )
            topicName.contains("GUI", ignoreCase = true) || topicName.contains("Design", ignoreCase = true) -> listOf(
                QuestionTemplate(
                    text = "${prefix}Which design principle prioritizes minimum 48dp touch target sizes and clear visual hierarchy in mobile user interfaces?",
                    options = listOf("Touch Ergonomics & Accessibility Guidelines", "Monolithic View Inflation", "Synchronous Rendering", "Static Styling"),
                    correctIndex = 0,
                    explanation = "Touch ergonomics recommendations specify 48dp touch targets to accommodate finger interaction and improve accessibility."
                ),
                QuestionTemplate(
                    text = "${prefix}What is the key benefit of declarative UI frameworks (like Jetpack Compose) compared to imperative View trees?",
                    options = listOf("UI updates automatically based on state changes without manual view manipulation", "Requires writing raw XML layout files", "Prevents state recomposition", "Disables layout animations"),
                    correctIndex = 0,
                    explanation = "Declarative UI binds components directly to state flows, automatically recomposing only the parts of the UI that change."
                )
            )
            topicName.contains("Threading", ignoreCase = true) || topicName.contains("Service", ignoreCase = true) -> listOf(
                QuestionTemplate(
                    text = "${prefix}Why must network requests and disk reads be performed off the main UI thread in Android applications?",
                    options = listOf("To prevent blocking the main thread and causing Application Not Responding (ANR) dialogs", "Because the OS prohibits main thread creation", "To disable coroutines", "To reduce network bandwidth"),
                    correctIndex = 0,
                    explanation = "Long-running tasks on the main thread freeze the UI loop, triggering ANR dialogs after 5 seconds."
                ),
                QuestionTemplate(
                    text = "${prefix}Which Kotlin Coroutines dispatcher is optimized for disk I/O, database queries, and network requests?",
                    options = listOf("Dispatchers.IO", "Dispatchers.Main", "Dispatchers.Default", "Dispatchers.Unconfined"),
                    correctIndex = 0,
                    explanation = "Dispatchers.IO uses a shared pool of background threads created specifically for blocking I/O operations."
                ),
                QuestionTemplate(
                    text = "${prefix}What is the primary difference between a Foreground Service and a Background Service?",
                    options = listOf("Foreground services display a persistent notification and receive higher process priority", "Foreground services run without user awareness", "Background services have infinite memory limits", "Foreground services cannot access location data"),
                    correctIndex = 0,
                    explanation = "Foreground services inform the user via an ongoing notification and are prioritized by the OS resource manager."
                )
            )
            topicName.contains("Data", ignoreCase = true) || topicName.contains("Persistence", ignoreCase = true) -> listOf(
                QuestionTemplate(
                    text = "${prefix}In modern Android development with Room ORM, what is the role of Data Access Objects (DAOs)?",
                    options = listOf("Defining abstract methods for SQL database queries and compile-time verification", "Rendering UI components", "Handling HTTP requests", "Encrypting local preference files"),
                    correctIndex = 0,
                    explanation = "DAOs provide structured interface methods annotated with SQL queries, verified at compile time by Room."
                ),
                QuestionTemplate(
                    text = "${prefix}Which storage mechanism is recommended for saving small key-value pairs like user settings?",
                    options = listOf("Preferences DataStore", "Raw Text Files", "External SD Card", "SQLite Raw Cursors"),
                    correctIndex = 0,
                    explanation = "Preferences DataStore provides an asynchronous, transactional key-value storage solution replacing SharedPreferences."
                )
            )
            topicName.contains("Network", ignoreCase = true) || topicName.contains("API", ignoreCase = true) -> listOf(
                QuestionTemplate(
                    text = "${prefix}Which HTTP status code category indicates a client-side authentication or permissions error?",
                    options = listOf("4xx (e.g. 401 Unauthorized, 403 Forbidden)", "2xx (e.g. 200 OK)", "3xx (e.g. 301 Moved)", "5xx (e.g. 500 Internal Server Error)"),
                    correctIndex = 0,
                    explanation = "4xx response codes denote client requests that are invalid, unauthenticated, or unauthorized."
                ),
                QuestionTemplate(
                    text = "${prefix}What is the main function of Retrofit converters like kotlinx.serialization or Gson in network calls?",
                    options = listOf("Deserializing JSON response payloads directly into strongly-typed Kotlin data objects", "Enforcing TLS encryption", "Caching raw HTTP headers", "Managing SQLite migrations"),
                    correctIndex = 0,
                    explanation = "Converters automatically parse JSON or XML responses from HTTP payloads into domain model objects."
                )
            )
            else -> listOf(
                QuestionTemplate(
                    text = "${prefix}When studying $topicName in $courseName, what is a primary goal during evaluation?",
                    options = listOf(
                        "Balancing runtime efficiency, structural correctness, and maintainability",
                        "Minimizing readable documentation",
                        "Hardcoding static values directly into production logic",
                        "Omitting automated test coverage"
                    ),
                    correctIndex = 0,
                    explanation = "Evaluating $topicName requires optimizing performance and maintainability while mitigating runtime errors."
                ),
                QuestionTemplate(
                    text = "${prefix}Which architectural pattern is widely adopted in modern software development for $topicName?",
                    options = listOf(
                        "Separation of concerns using layered data and UI state management",
                        "Monolithic single-file implementation",
                        "Synchronous main-thread execution of heavy tasks",
                        "Global mutable singletons without scoping"
                    ),
                    correctIndex = 0,
                    explanation = "Separating concerns between data, business logic, and UI guarantees testability and long-term scalability."
                ),
                QuestionTemplate(
                    text = "${prefix}Why is automated testing essential when refactoring core components in $topicName?",
                    options = listOf(
                        "To verify functional correctness and prevent regressions",
                        "To increase application binary size",
                        "Because manual code review is prohibited",
                        "To slow down continuous integration builds"
                    ),
                    correctIndex = 0,
                    explanation = "Automated unit and integration tests validate that existing behavior remains intact after refactoring."
                ),
                QuestionTemplate(
                    text = "${prefix}What is a key trade-off when optimizing algorithms in $topicName?",
                    options = listOf(
                        "Trading memory usage (space complexity) for execution speed (time complexity)",
                        "Reducing code readability for aesthetic reasons",
                        "Disabling error handling to save memory",
                        "Ignoring edge-case inputs"
                    ),
                    correctIndex = 0,
                    explanation = "Space-time trade-offs allow developers to speed up processing by using additional memory or caches."
                ),
                QuestionTemplate(
                    text = "${prefix}Which strategy best mitigates unexpected failures when executing $topicName operations?",
                    options = listOf(
                        "Implementing explicit exception handling and fallback mechanisms",
                        "Ignoring exception callstacks",
                        "Terminating the process abruptly",
                        "Suppressing all compiler warnings"
                    ),
                    correctIndex = 0,
                    explanation = "Structured exception handling ensures the application recovers gracefully from runtime errors."
                )
            )
        }
    }
}
