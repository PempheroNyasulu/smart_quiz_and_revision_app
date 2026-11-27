package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.screens.HomeScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_HOME_001_contentDisplay() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                HomeScreen(
                    onBrowseCourses = {},
                    onResumeQuiz = {},
                    onAboutClick = {},
                    onNavBarSelect = {}
                )
            }
        }

        // Verify header & greeting
        composeTestRule.onNodeWithText("Quiz & Revision").assertIsDisplayed()
        composeTestRule.onNodeWithText("Welcome back, Student").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ready to revise?").assertIsDisplayed()

        // Verify section cards & buttons
        composeTestRule.onNodeWithText("AVAILABLE QUIZZES").assertIsDisplayed()
        composeTestRule.onNodeWithText("View All Courses").assertIsDisplayed()
        composeTestRule.onNodeWithText("REVISION").assertIsDisplayed()
        composeTestRule.onNodeWithText("Revise Now").assertIsDisplayed()
        composeTestRule.onNodeWithText("Browse courses & topics").assertIsDisplayed()
        composeTestRule.onNodeWithText("Quizzes completed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Average score").assertIsDisplayed()
    }

    @Test
    fun QR_HOME_002_viewAllCoursesButton() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("View All Courses").performClick()
        composeTestRule.onNodeWithText("Your courses").assertIsDisplayed()
    }

    @Test
    fun QR_HOME_003_reviseNowOpensQuiz() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Revise Now").performClick()
        composeTestRule.onNodeWithText("Threading & Services").assertIsDisplayed()
        composeTestRule.onNodeWithText("Question 1 of 4").assertIsDisplayed()
    }
}
