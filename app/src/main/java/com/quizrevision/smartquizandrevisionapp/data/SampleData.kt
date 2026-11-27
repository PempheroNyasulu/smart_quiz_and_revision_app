package com.quizrevision.smartquizandrevisionapp.data

import com.quizrevision.smartquizandrevisionapp.data.model.Course
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.QuizResult
import com.quizrevision.smartquizandrevisionapp.data.model.Topic

/**
 * Stand-in for the local data store described in the documentation
 * ("Local Storage and Offline Revision"). Everything here is hardcoded or
 * dynamically stored so the UI is fully navigable and AI-generated questions
 * can be saved locally on device, reviewed, and taken in quizzes.
 */
object SampleData {

    val courses = listOf(
        Course("c1", "Algorithms and Data Structures", "AD", topicCount = 6, questionCount = 132),
        Course("c2", "Mobile Applications Development", "MA", topicCount = 6, questionCount = 105),
        Course("c3", "Human Computer Interaction", "HC", topicCount = 6, questionCount = 110),
        Course("c4", "Linux Systems and Administration", "LS", topicCount = 6, questionCount = 110),
        Course("c5", "Software Engineering", "SE", topicCount = 6, questionCount = 120)
    )

    private val topicsByCourse = mapOf(
        "c1" to listOf(
            Topic("t1_1", "c1", "Arrays & Strings", 24, 18),
            Topic("t1_2", "c1", "Linked Lists", 20, 14),
            Topic("t1_3", "c1", "Stacks & Queues", 18, 10),
            Topic("t1_4", "c1", "Trees & Binary Search Trees", 25, 15),
            Topic("t1_5", "c1", "Graphs & Traversal", 22, 8),
            Topic("t1_6", "c1", "Sorting & Searching", 21, 12)
        ),
        "c2" to listOf(
            Topic("t2_1", "c2", "Mobile OS Architectures", 24, 18),
            Topic("t2_2", "c2", "GUI & Design Guidelines", 20, 20),
            Topic("t2_3", "c2", "Threading & Services", 16, 6),
            Topic("t2_4", "c2", "Data Persistence", 18, 0),
            Topic("t2_5", "c2", "Networking", 15, 0),
            Topic("t2_6", "c2", "Location-Based Services", 12, 0)
        ),
        "c3" to listOf(
            Topic("t3_1", "c3", "User-Centered Design Principles", 18, 12),
            Topic("t3_2", "c3", "Usability Heuristics & Evaluation", 20, 14),
            Topic("t3_3", "c3", "Accessibility & Inclusive Design", 16, 10),
            Topic("t3_4", "c3", "Information Architecture", 15, 5),
            Topic("t3_5", "c3", "Interaction Styles & Prototyping", 22, 18),
            Topic("t3_6", "c3", "Cognitive Load & User Psychology", 19, 8)
        ),
        "c4" to listOf(
            Topic("t4_1", "c4", "Shell Scripting & Bash Basics", 22, 16),
            Topic("t4_2", "c4", "File Permissions & Ownership", 18, 14),
            Topic("t4_3", "c4", "Process Management & Signals", 16, 10),
            Topic("t4_4", "c4", "User & Group Administration", 15, 8),
            Topic("t4_5", "c4", "Package Management & Services", 20, 12),
            Topic("t4_6", "c4", "Networking & Firewall Configuration", 19, 9)
        ),
        "c5" to listOf(
            Topic("t5_1", "c5", "Agile Methodologies & Scrum", 20, 15),
            Topic("t5_2", "c5", "Design Patterns", 22, 14),
            Topic("t5_3", "c5", "Version Control with Git", 18, 16),
            Topic("t5_4", "c5", "Software Testing & TDD", 25, 18),
            Topic("t5_5", "c5", "Requirements Engineering", 16, 10),
            Topic("t5_6", "c5", "CI/CD & DevOps Pipelines", 19, 7)
        )
    )

    fun topicsFor(courseId: String): List<Topic> =
        topicsByCourse[courseId] ?: listOf(
            Topic("t_gen_${courseId}_1", courseId, "Fundamentals", 15, 5),
            Topic("t_gen_${courseId}_2", courseId, "Advanced Concepts", 15, 3)
        )

    fun courseName(courseId: String): String =
        courses.firstOrNull { it.id == courseId }?.name ?: "Course"

    fun courseNameForTopic(topicId: String): String {
        val topic = topicsByCourse.values.flatten().firstOrNull { it.id == topicId }
        return if (topic != null) courseName(topic.courseId) else "Mobile Applications Development"
    }

    fun topicName(topicId: String): String {
        topicsByCourse.values.flatten().forEach { if (it.id == topicId) return it.name }
        return "Revision Topic"
    }

    private val aiGeneratedQuestions = mutableMapOf<String, MutableList<Question>>()

    fun questionsFor(topicId: String): List<Question> {
        val topicTitle = topicName(topicId)
        val defaultList = listOf(
            Question(
                id = "q1_$topicId",
                topicId = topicId,
                text = "What is the primary core objective when studying $topicTitle in modern computer science?",
                options = listOf(
                    "Optimizing performance, correctness, and maintainability",
                    "Minimizing lines of code regardless of readability",
                    "Avoiding unit tests entirely",
                    "Relying solely on global variables"
                ),
                correctIndex = 0,
                explanation = "Performance, correctness, and clean maintainable structure are foundational pillars for robust software engineering and data processing."
            ),
            Question(
                id = "q2_$topicId",
                topicId = topicId,
                text = "Which of the following best describes a key best practice related to $topicTitle?",
                options = listOf(
                    "Hardcoding all parameters directly",
                    "Separation of concerns and modular architecture",
                    "Disabling error handling for speed",
                    "Ignoring edge cases in production"
                ),
                correctIndex = 1,
                explanation = "Modular design and separation of concerns ensure that components remain decoupled, testable, and robust against failures."
            ),
            Question(
                id = "q3_$topicId",
                topicId = topicId,
                text = "Why is proper validation and testing critical when implementing $topicTitle?",
                options = listOf(
                    "To ensure predictable behavior and prevent regressions",
                    "To increase compilation time",
                    "It is optional and rarely used",
                    "To consume additional storage space"
                ),
                correctIndex = 0,
                explanation = "Testing and validation verify correctness across different execution paths, catching regressions before deployment."
            ),
            Question(
                id = "q4_$topicId",
                topicId = topicId,
                text = "When evaluating solutions involving $topicTitle, what is an important metric to consider?",
                options = listOf(
                    "Time and space complexity or user experience impact",
                    "Color of the source code editor",
                    "Number of comments in the README file",
                    "Operating system brand"
                ),
                correctIndex = 0,
                explanation = "Efficiency metrics (such as algorithmic complexity or UX ergonomics) directly dictate scalability and user satisfaction."
            )
        )
        val aiList = aiGeneratedQuestions[topicId] ?: emptyList()
        return defaultList + aiList
    }

    fun addAiQuestions(topicId: String, questions: List<Question>) {
        aiGeneratedQuestions.getOrPut(topicId) { mutableListOf() }.addAll(questions)
    }

    val recentResults = mutableListOf(
        QuizResult("r1", "Algorithms and Data Structures", "Arrays & Strings", "t1_1", 9, 10, "Today"),
        QuizResult("r2", "Mobile Applications Development", "Threading & Services", "t2_3", 7, 10, "Yesterday"),
        QuizResult("r3", "Human Computer Interaction", "Usability Heuristics & Evaluation", "t3_2", 8, 10, "3 days ago"),
        QuizResult("r4", "Software Engineering", "Software Testing & TDD", "t5_4", 10, 10, "Last week")
    )

    fun addQuizResult(result: QuizResult) {
        recentResults.add(0, result)
    }

    fun quizzesCompletedCount(): Int = recentResults.size

    fun averageScorePercent(): Int {
        if (recentResults.isEmpty()) return 0
        val totalScore = recentResults.sumOf { it.score }
        val totalPossible = recentResults.sumOf { it.total }
        return if (totalPossible > 0) (totalScore * 100) / totalPossible else 0
    }

    val weeklyScores = listOf(40, 65, 50, 80, 55, 90)
    val weeklyLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
}
