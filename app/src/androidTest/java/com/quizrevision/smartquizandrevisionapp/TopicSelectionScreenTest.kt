package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.screens.TopicSelectionScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TopicSelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_TOPIC_001_topicListDisplayed() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                TopicSelectionScreen(
                    courseId = "c2",
                    onBack = {},
                    onAboutClick = {},
                    onTopicSelected = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Mobile Applications Development").assertIsDisplayed()
        composeTestRule.onNodeWithText("6 topics").assertIsDisplayed()

        composeTestRule.onNodeWithText("Mobile OS Architectures").assertIsDisplayed()
        composeTestRule.onNodeWithText("GUI & Design Guidelines").assertIsDisplayed()
        composeTestRule.onNodeWithText("Threading & Services").assertIsDisplayed()
        composeTestRule.onNodeWithText("Data Persistence").assertIsDisplayed()
        composeTestRule.onNodeWithText("Networking").assertIsDisplayed()
        composeTestRule.onNodeWithText("Location-Based Services").assertIsDisplayed()
    }

    @Test
    fun QR_TOPIC_002_selectTopicOpensQuiz() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Courses").performClick()
        composeTestRule.onNodeWithText("Mobile Applications Development").performClick()
        composeTestRule.onNodeWithText("Threading & Services").performClick()

        composeTestRule.onNodeWithText("Threading & Services").assertIsDisplayed()
        composeTestRule.onNodeWithText("Question 1 of 4").assertIsDisplayed()
    }
}
