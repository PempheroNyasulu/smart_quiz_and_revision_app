package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.data.SampleData
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.screens.QuizScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuizScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_QUIZ_001_quizInterfaceInitialization() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                QuizScreen(
                    topicId = "t2_3",
                    onExit = {},
                    onAboutClick = {},
                    onQuizComplete = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Question 1 of 4").assertIsDisplayed()
        composeTestRule.onNodeWithText("Threading & Services").assertIsDisplayed()
        composeTestRule.onNodeWithText("Submit answer").assertIsDisplayed()
    }

    @Test
    fun QR_QUIZ_002_selectAnswerEnablesSubmit() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                QuizScreen(
                    topicId = "t2_3",
                    onExit = {},
                    onAboutClick = {},
                    onQuizComplete = { _, _ -> }
                )
            }
        }

        val firstOption = "AsyncTask"
        composeTestRule.onNodeWithText(firstOption).performClick()
        composeTestRule.onNodeWithText("Submit answer").assertIsEnabled()
    }

    @Test
    fun QR_QUIZ_003_submitAnswerDisplaysExplanationAndNext() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                QuizScreen(
                    topicId = "t2_3",
                    onExit = {},
                    onAboutClick = {},
                    onQuizComplete = { _, _ -> }
                )
            }
        }

        val firstOption = "AsyncTask"
        composeTestRule.onNodeWithText(firstOption).performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()

        composeTestRule.onNodeWithText("AsyncTask lets a long-running task execute off the main thread", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Next question").assertIsDisplayed()
    }

    @Test
    fun QR_QUIZ_004_answerLockedAfterSubmission() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                QuizScreen(
                    topicId = "t2_3",
                    onExit = {},
                    onAboutClick = {},
                    onQuizComplete = { _, _ -> }
                )
            }
        }

        val firstOption = "AsyncTask"
        val secondOption = "BroadcastReceiver"

        composeTestRule.onNodeWithText(firstOption).performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()

        // Clicking second option after submission should not change submitted state
        composeTestRule.onNodeWithText(secondOption).performClick()
        composeTestRule.onNodeWithText("Next question").assertIsDisplayed()
    }

    @Test
    fun QR_QUIZ_005_closeQuizExitsWithoutSaving() {
        val initialResultsCount = SampleData.quizzesCompletedCount()

        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Revise Now").performClick()
        composeTestRule.onNodeWithText("Question 1 of 4").assertIsDisplayed()

        // Close quiz
        composeTestRule.onNodeWithContentDescription("Close").performClick()

        // Verify result count was NOT incremented
        org.junit.Assert.assertEquals(initialResultsCount, SampleData.quizzesCompletedCount())
    }

    @Test
    fun QR_SCORE_001_perfectScore() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Revise Now").performClick()

        // Answer Q1 correctly (AsyncTask)
        composeTestRule.onNodeWithText("AsyncTask").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        // Answer Q2 correctly (A scheduled alarm from AlarmManager firing)
        composeTestRule.onNodeWithText("A scheduled alarm from AlarmManager firing").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        // Answer Q3 correctly (It stops working once the app process is closed)
        composeTestRule.onNodeWithText("It stops working once the app process is closed").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        // Answer Q4 correctly (Runtime notification permission from the user)
        composeTestRule.onNodeWithText("Runtime notification permission from the user").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("See results").performClick()

        // Verify Result Screen
        composeTestRule.onNodeWithText("Quiz complete").assertIsDisplayed()
        composeTestRule.onNodeWithText("4/4").assertIsDisplayed()
        composeTestRule.onNodeWithText("100% correct").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nice work!").assertIsDisplayed()
    }

    @Test
    fun QR_SCORE_002_zeroScore() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Revise Now").performClick()

        // Q1 wrong (BroadcastReceiver)
        composeTestRule.onNodeWithText("BroadcastReceiver").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        // Q2 wrong (The device rebooting silently)
        composeTestRule.onNodeWithText("The device rebooting silently").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        // Q3 wrong (It requires a database to function)
        composeTestRule.onNodeWithText("It requires a database to function").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("Next question").performClick()

        // Q4 wrong (A Wi-Fi connection)
        composeTestRule.onNodeWithText("A Wi-Fi connection").performClick()
        composeTestRule.onNodeWithText("Submit answer").performClick()
        composeTestRule.onNodeWithText("See results").performClick()

        // Verify Result Screen
        composeTestRule.onNodeWithText("Quiz complete").assertIsDisplayed()
        composeTestRule.onNodeWithText("0/4").assertIsDisplayed()
        composeTestRule.onNodeWithText("0% correct").assertIsDisplayed()
        composeTestRule.onNodeWithText("Good effort — keep practicing").assertIsDisplayed()
    }
}
