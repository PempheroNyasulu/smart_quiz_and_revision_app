package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Integration tests verifying navigation routing and bottom bar visibility across AppNavGraph.
 */
@RunWith(AndroidJUnit4::class)
class NavGraphIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_NAV_001_bottomNavigationTabs() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        // Wait for Splash screen to transition to Home screen
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Tap "Courses" on bottom bar
        composeTestRule.onNodeWithText("Courses").performClick()
        composeTestRule.onNodeWithText("Your courses").assertIsDisplayed()

        // 2. Tap "Progress" on bottom bar
        composeTestRule.onNodeWithText("Progress").performClick()
        composeTestRule.onNodeWithText("Your progress").assertIsDisplayed()

        // 3. Tap "AI" on bottom bar
        composeTestRule.onNodeWithText("AI").performClick()
        composeTestRule.onNodeWithText("Generate with AI").assertIsDisplayed()

        // 4. Tap "Home" on bottom bar
        composeTestRule.onNodeWithText("Home").performClick()
        composeTestRule.onNodeWithText("AVAILABLE QUIZZES").assertIsDisplayed()
    }

    @Test
    fun QR_NAV_002_bottomBarHiddenOnTaskScreens() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Topic Selection screen
        composeTestRule.onNodeWithText("Courses").performClick()
        composeTestRule.onNodeWithText("Mobile Applications Development").performClick()

        // Assert Topic Selection screen is displayed and bottom bar tabs are NOT displayed
        composeTestRule.onNodeWithText("6 topics").assertIsDisplayed()
        composeTestRule.onNodeWithText("Courses").assertDoesNotExist()

        // Navigate to Quiz screen
        composeTestRule.onNodeWithText("Threading & Services").performClick()

        // Assert Quiz screen is displayed and bottom bar is NOT displayed
        composeTestRule.onNodeWithText("Question 1 of 4").assertIsDisplayed()
        composeTestRule.onNodeWithText("Courses").assertDoesNotExist()

        // Exit quiz back to Topic Selection, then Home, then navigate to About screen
        composeTestRule.onNodeWithContentDescription("Close").performClick()
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.onNodeWithText("Home").performClick()
        composeTestRule.onNodeWithContentDescription("About").performClick()

        // Assert About screen is displayed and bottom bar is NOT displayed
        composeTestRule.onNodeWithText("WHAT THIS APP DOES").assertIsDisplayed()
        composeTestRule.onNodeWithText("Courses").assertDoesNotExist()
    }
}
