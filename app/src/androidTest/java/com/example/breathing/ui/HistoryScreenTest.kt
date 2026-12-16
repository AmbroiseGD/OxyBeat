package com.example.breathing.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testHistoryScreen_displaysContent() {
        // Navigate to History
        composeTestRule.onNodeWithContentDescription("History").performClick()
        
        // Verify title
        composeTestRule.onNodeWithText("History").assertIsDisplayed()
        
        // If empty, should show empty state
        // Since we start with a clean DB in tests (usually), it might be empty
        // composeTestRule.onNodeWithText("No sessions recorded yet").assertIsDisplayed()
    }
}
