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
    fun appLaunchesAndNavigatesThreeTabsAndSettings() {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                composeRule.onNodeWithText("Arrow Puzzle").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // Switch to Daily tab
        composeRule.onNodeWithText("Daily").performClick()
        composeRule.onNodeWithText("Daily Challenges").assertIsDisplayed()

        // Switch to Me tab
        composeRule.onNodeWithText("Me").performClick()
        composeRule.onNodeWithText("Awards").assertIsDisplayed()
        composeRule.onNodeWithText("Achievements").assertIsDisplayed()

        // Open Settings
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Sounds").assertIsDisplayed()
        composeRule.onNodeWithText("Auto-Lock").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        // Open About Game
        composeRule.onNodeWithText("About Game").performClick()
        composeRule.onNodeWithText("Arrow Puzzle Offline").assertIsDisplayed()
    }
}
