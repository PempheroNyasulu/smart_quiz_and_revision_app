package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.screens.ResultScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResultScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_RESULT_001_reviewAllAnswersDialog() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                ResultScreen(
                    topicId = "t2_3",
                    score = 4,
                    total = 4,
                    onBackToHome = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Review all answers").performClick()
        composeTestRule.onNodeWithText("Answer Review").assertIsDisplayed()
        composeTestRule.onNodeWithText("Q1: Which Android component is designed to run a long task without blocking the main UI thread?").assertIsDisplayed()
    }

    @Test
    fun QR_RESULT_002_closeAnswerReviewDialog() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                ResultScreen(
                    topicId = "t2_3",
                    score = 4,
                    total = 4,
                    onBackToHome = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Review all answers").performClick()
        composeTestRule.onNodeWithText("Answer Review").assertIsDisplayed()

        composeTestRule.onNodeWithText("Close").performClick()
        composeTestRule.onNodeWithText("Answer Review").assertDoesNotExist()
    }

    @Test
    fun QR_RESULT_003_backToHome() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Revise Now").performClick()

        // Complete 1st question
        composeTestRule.onNodeWithText("AsyncTask").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        // Complete remaining questions
        composeTestRule.onNodeWithText("A scheduled alarm from AlarmManager firing").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        composeTestRule.onNodeWithText("It stops working once the app process is closed").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        composeTestRule.onNodeWithText("Runtime notification permission from the user").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("See results").performClick()

        // On Result screen, click "Back to home"
        composeTestRule.onNodeWithText("Back to home").performClick()

        // Verify return to Home screen
        composeTestRule.onNodeWithText("AVAILABLE QUIZZES").assertIsDisplayed()
    }
}
