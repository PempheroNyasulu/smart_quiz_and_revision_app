package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.ui.screens.ProgressScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProgressScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_PROGRESS_001_progressScreenContent() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                ProgressScreen(
                    onAboutClick = {},
                    onNavBarSelect = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Progress").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your progress").assertIsDisplayed()
        composeTestRule.onNodeWithText("LAST 6 QUIZZES").assertIsDisplayed()
        composeTestRule.onNodeWithText("Quizzes taken").assertIsDisplayed()
        composeTestRule.onNodeWithText("Average score").assertIsDisplayed()
        composeTestRule.onNodeWithText("RECENT RESULTS").assertIsDisplayed()
    }
}
