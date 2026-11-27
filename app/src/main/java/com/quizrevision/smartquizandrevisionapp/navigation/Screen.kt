package com.quizrevision.smartquizandrevisionapp.navigation

/**
 * One entry per screen in the design (8 total). Screens that need data from
 * the screen before them carry it as a route argument, the normal Compose
 * Navigation pattern, instead of a shared mutable variable.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object CourseSelection : Screen("course_selection")

    data object TopicSelection : Screen("topic_selection/{courseId}") {
        fun createRoute(courseId: String) = "topic_selection/$courseId"
    }

    data object Quiz : Screen("quiz/{topicId}") {
        fun createRoute(topicId: String) = "quiz/$topicId"
    }

    data object Result : Screen("result/{topicId}/{score}/{total}") {
        fun createRoute(topicId: String, score: Int, total: Int) =
            "result/$topicId/$score/$total"
    }

    data object Progress : Screen("progress")
    data object AIGenerate : Screen("ai_generate")
    data object About : Screen("about")
}
