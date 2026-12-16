package com.example.breathing.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testHeroSection_isDisplayed() {
        // "BREATHER" is the default user name if blank
        composeTestRule.onNodeWithText("BREATHER").assertIsDisplayed()
        composeTestRule.onNodeWithText("WELCOME BACK").assertIsDisplayed()
    }

    @Test
    fun testSections_areDisplayed() {
        composeTestRule.onNodeWithText("FOR YOU").assertIsDisplayed()
        composeTestRule.onNodeWithText("PRACTICE").assertIsDisplayed()
        composeTestRule.onNodeWithText("BIO-LAB").assertIsDisplayed()
    }

    @Test
    fun testPresetCards_areDisplayed() {
        composeTestRule.onNodeWithText("Default Session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Box Breathing").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cardiac Coherence").assertIsDisplayed()
    }

    @Test
    fun testBioLabCards_areDisplayed() {
        composeTestRule.onNodeWithText("CO2 Tolerance").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sleep Rescue").assertIsDisplayed()
    }
}
