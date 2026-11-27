package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.ui.screens.AIGenerateScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AIGenerateScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_AI_001_generateAiQuestions() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AIGenerateScreen(
                    onAboutClick = {},
                    onNavBarSelect = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Generate with AI").assertIsDisplayed()
        composeTestRule.onNodeWithText("Generate questions").assertIsDisplayed().performClick()

        // Advance Compose test clock past the 1400ms generation delay
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.mainClock.advanceTimeBy(1600)
        composeTestRule.mainClock.autoAdvance = true

        composeTestRule.onNodeWithText("GENERATED QUESTIONS (5)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Add to my questions").assertIsDisplayed()
        composeTestRule.onNodeWithText("Discard").assertIsDisplayed()
    }

    @Test
    fun QR_AI_002_saveGeneratedQuestions() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AIGenerateScreen(
                    onAboutClick = {},
                    onNavBarSelect = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Generate questions").performClick()

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.mainClock.advanceTimeBy(1600)
        composeTestRule.mainClock.autoAdvance = true

        composeTestRule.onNodeWithText("Add to my questions").performClick()
        composeTestRule.onNodeWithText("Saved ✓").assertIsDisplayed()
    }

    @Test
    fun QR_AI_003_discardGeneratedQuestions() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                AIGenerateScreen(
                    onAboutClick = {},
                    onNavBarSelect = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Generate questions").performClick()

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.mainClock.advanceTimeBy(1600)
        composeTestRule.mainClock.autoAdvance = true

        composeTestRule.onNodeWithText("Discard").performClick()
        composeTestRule.onNodeWithText("GENERATED QUESTIONS (5)").assertDoesNotExist()
    }
}
