package com.example.breathing.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BreathingFlowTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testStartSessionFromHome_andStop() {
        // 1. Click on "Cardiac Coherence" on Home screen
        composeTestRule.onNodeWithText("Cardiac Coherence").performClick()
        
        // 2. Verify we are on Breathing screen (check for "START" button or phase label)
        composeTestRule.onNodeWithText("START").assertIsDisplayed()
        
        // 3. Start the session
        composeTestRule.onNodeWithText("START").performClick()
        
        // 4. Verify "PAUSE" and "STOP" buttons appear
        composeTestRule.onNodeWithText("PAUSE").assertIsDisplayed()
        composeTestRule.onNodeWithText("STOP").assertIsDisplayed()
        
        // 5. Stop the session
        composeTestRule.onNodeWithText("STOP").performClick()
        
        // 6. Should be back to Home (verify "PRACTICE" header)
        // Wait for potential navigation delay
        composeTestRule.onNodeWithText("PRACTICE").assertIsDisplayed()
    }

    @Test
    fun testPanicButton_startsPanicSession() {
        // 1. Click Panic button
        composeTestRule.onNodeWithText("PANIC BUTTON").performClick()
        
        // 2. Verify Panic session starts
        composeTestRule.onNodeWithText("PANIC MODE ACTIVE").assertIsDisplayed()
        
        // 3. Stop
        composeTestRule.onNodeWithText("STOP").performClick()
    }
}
