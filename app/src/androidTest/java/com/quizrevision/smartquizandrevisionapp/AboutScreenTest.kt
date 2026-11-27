package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.screens.AboutScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AboutScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_ABOUT_001_aboutScreenContent() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AboutScreen(onBack = {})
            }
        }

        composeTestRule.onNodeWithText("About").assertIsDisplayed()
        composeTestRule.onNodeWithText("Quiz & Revision").assertIsDisplayed()
        composeTestRule.onNodeWithText("Version 1.0").assertIsDisplayed()
        composeTestRule.onNodeWithText("WHAT THIS APP DOES").assertIsDisplayed()
        composeTestRule.onNodeWithText("KEY FEATURES").assertIsDisplayed()
        composeTestRule.onNodeWithText("ABOUT AI QUESTIONS").assertIsDisplayed()
        composeTestRule.onNodeWithText("BUILT WITH").assertIsDisplayed()
        composeTestRule.onNodeWithText("DEVELOPER INFORMATION").assertIsDisplayed()
        composeTestRule.onNodeWithText("Developer: Pemphero Nyasulu").assertIsDisplayed()
        composeTestRule.onNodeWithText("Institution: University of Malawi").assertIsDisplayed()
        composeTestRule.onNodeWithText("Academic year: 2026/2027").assertIsDisplayed()
    }

    @Test
    fun QR_ABOUT_002_aboutIconHiddenAndBackNavigation() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to About screen
        composeTestRule.onNodeWithContentDescription("About").performClick()

        // Verify About screen content is displayed
        composeTestRule.onNodeWithText("WHAT THIS APP DOES").assertIsDisplayed()

        // Click Back button
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // Verify return to Home screen
        composeTestRule.onNodeWithText("AVAILABLE QUIZZES").assertIsDisplayed()
    }
}
