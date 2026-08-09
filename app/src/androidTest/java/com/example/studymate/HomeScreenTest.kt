package com.example.studymate

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun startQuizButtonIsDisplayedAndClickable() {
        var clicked = false
        composeRule.setContent {
            MaterialTheme {
                HomeScreen(onStartQuiz = { clicked = true }, onStats = {})
            }
        }

        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed().performClick()
        assertTrue(clicked)
    }
}
