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
    fun appLaunchesAndNavigatesCoreScreens() {
        // Wait for splash to finish and Home Screen to appear
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                composeRule.onNodeWithText("Continue Playing").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // Navigate to Level Selection
        composeRule.onNodeWithText("Level Selection").performClick()
        composeRule.onNodeWithText("Levels").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        // Navigate to Daily Challenge
        composeRule.onNodeWithText("Daily Challenge").performClick()
        composeRule.onNodeWithText("This Week").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        // Navigate to Statistics
        composeRule.onNodeWithText("Statistics").performClick()
        composeRule.onNodeWithText("Pack Progress").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        // Navigate to Settings -> Theme -> About
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Theme").performClick()
        composeRule.onNodeWithText("Board Theme").assertIsDisplayed()
        composeRule.onNodeWithText("Apply Theme").performClick()
        composeRule.onNodeWithText("About Game").performClick()
        composeRule.onNodeWithText("Arrow Puzzle Offline").assertIsDisplayed()
    }
}
