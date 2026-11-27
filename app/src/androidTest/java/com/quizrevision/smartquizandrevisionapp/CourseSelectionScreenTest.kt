package com.quizrevision.smartquizandrevisionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quizrevision.smartquizandrevisionapp.navigation.AppNavGraph
import com.quizrevision.smartquizandrevisionapp.ui.screens.CourseSelectionScreen
import com.quizrevision.smartquizandrevisionapp.ui.theme.QuizRevisionAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CourseSelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun QR_COURSE_001_courseListDisplayed() {
        composeTestRule.setContent {
            QuizRevisionAppTheme {
                CourseSelectionScreen(
                    onCourseSelected = {},
                    onAboutClick = {},
                    onNavBarSelect = {}
                )
            }
        }

        // Verify header, title, and all 5 courses
        composeTestRule.onNodeWithText("Courses").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your courses").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pick a course to see its revision topics").assertIsDisplayed()

        composeTestRule.onNodeWithText("Algorithms and Data Structures").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mobile Applications Development").assertIsDisplayed()
        composeTestRule.onNodeWithText("Human Computer Interaction").assertIsDisplayed()
        composeTestRule.onNodeWithText("Linux Systems and Administration").assertIsDisplayed()
        composeTestRule.onNodeWithText("Software Engineering").assertIsDisplayed()
    }

    @Test
    fun QR_COURSE_002_selectCourseOpensTopics() {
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

        composeTestRule.onNodeWithText("Mobile Applications Development").assertIsDisplayed()
        composeTestRule.onNodeWithText("6 topics").assertIsDisplayed()
    }
}
