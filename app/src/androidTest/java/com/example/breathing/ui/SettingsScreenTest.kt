package com.example.breathing.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testChangeUserName_updatesHomeDashboard() {
        // 1. Navigate to Settings
        composeTestRule.onNodeWithContentDescription("Settings").performClick()
        
        // 2. Expand "SESSION BASICS" section
        composeTestRule.onNodeWithText("SESSION BASICS").performClick()
        
        // 3. Find User Name field and change it
        // We use a specific tag if available, but here we can find by current text or placeholder
        // Since it's blank by default, we can find by the placeholder or its position
        // "Breather" is the placeholder
        composeTestRule.onNodeWithText("Breather").performTextInput("OxyTester")
        
        // 4. Navigate back to Home
        composeTestRule.onNodeWithContentDescription("Home").performClick()
        
        // 5. Verify new name is shown on Dashboard
        // HomeDashboardScreen.kt: Text(text = if (userName.isNotBlank()) userName.trim().uppercase() ...
        composeTestRule.onNodeWithText("OXYTESTER").assertIsDisplayed()
    }

    @Test
    fun testToggles_areInteractive() {
        composeTestRule.onNodeWithContentDescription("Settings").performClick()
        composeTestRule.onNodeWithText("SECURITY & SYSTEM").performClick()
        
        // Verify Panic Button toggle
        composeTestRule.onNodeWithText("Show Panic Button").assertIsDisplayed()
    }
}
