package com.example.breathing.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.MainActivity
import com.example.breathing.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavGraphTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testBottomNavigation_HomeToHistory() {
        // Navigation Bar is at the bottom
        // Click on History tab
        composeTestRule.onNodeWithContentDescription("History").performClick()
        
        // Verify History screen is shown by checking for its title
        // Note: Using string resource ID might be safer if available, 
        // but here we check for the text "History" which is the title
        composeTestRule.onNodeWithText("History").assertIsDisplayed()
    }

    @Test
    fun testBottomNavigation_HomeToAlarms() {
        composeTestRule.onNodeWithContentDescription("Alarms").performClick()
        composeTestRule.onNodeWithText("Reminders").assertIsDisplayed()
    }

    @Test
    fun testBottomNavigation_HomeToSettings() {
        composeTestRule.onNodeWithContentDescription("Settings").performClick()
        composeTestRule.onNodeWithText("Preferences").assertIsDisplayed()
    }

    @Test
    fun testBottomNavigation_BackToHome() {
        // Navigate away first
        composeTestRule.onNodeWithContentDescription("Settings").performClick()
        
        // Navigate back to Home
        composeTestRule.onNodeWithContentDescription("Home").performClick()
        
        // Verify Home dashboard content (e.g., "PRACTICE" section header)
        composeTestRule.onNodeWithText("PRACTICE").assertIsDisplayed()
    }
}
