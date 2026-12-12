package com.arrowpuzzle.offline

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArrowPuzzleUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesAndNavigatesUpdatedScreens() {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                composeRule.onNodeWithText("Arrow Puzzle").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // Daily tab
        composeRule.onNodeWithText("Daily").performClick()
        composeRule.onNodeWithText("Daily Challenges").assertIsDisplayed()

        // Me tab (Achievements, Check for Updates, Settings, About Game)
        composeRule.onNodeWithText("Me").performClick()
        composeRule.onNodeWithText("Achievements").assertIsDisplayed()
        composeRule.onNodeWithText("Check for Updates").assertIsDisplayed()

        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Sounds").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("About Game").performClick()
        composeRule.onNodeWithText("Muhammad Marowan").assertIsDisplayed()
        composeRule.onNodeWithText("MORE FROM DEVELOPER").assertIsDisplayed()
    }
}
