package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.screens.SplashScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_SPLASH_001_splashScreenShownOnLaunch() {
        var finished = false
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                SplashScreen(onFinished = { finished = true })
            }
        }

        // Verify splash content is visible initially
        composeTestRule.onNodeWithText("Quiz & Revision").assertIsDisplayed()
        composeTestRule.onNodeWithText("Practice. Review. Improve.").assertIsDisplayed()

        // Advance Compose test clock past the 1500ms splash delay
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.mainClock.advanceTimeBy(1600)

        // Verify onFinished callback was invoked
        composeTestRule.runOnIdle {
            org.junit.Assert.assertTrue(finished)
        }
    }

    @Test
    fun QR_SPLASH_002_tappingSplashScreenIgnoresInput() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AppNavGraph()
            }
        }

        // Tap splash screen multiple times
        composeTestRule.onNodeWithText("Quiz & Revision").performClick()
        composeTestRule.onNodeWithText("Quiz & Revision").performClick()

        // Wait for Splash screen to transition to Home screen
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("AVAILABLE QUIZZES").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify Home screen is displayed smoothly without crash
        composeTestRule.onNodeWithText("AVAILABLE QUIZZES").assertIsDisplayed()
    }
}
