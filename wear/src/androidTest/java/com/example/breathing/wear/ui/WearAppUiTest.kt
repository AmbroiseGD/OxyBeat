package com.example.breathing.wear.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.wear.WearApp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WearAppUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showsSetupButtonWhenNoPermission() {
        composeTestRule.setContent {
            WearApp(
                hr = 0,
                isConnected = false,
                isStill = true,
                status = "Checking...",
                hasPermission = false,
                standaloneActive = false,
                standalonePhase = "",
                standaloneTimeLeft = 0f,
                onStartStandalone = {},
                onStopStandalone = {},
                onGrantPermission = {},
            )
        }

        composeTestRule.onNodeWithText("Setup").assertIsDisplayed()
    }

    @Test
    fun showsHrAndStatusWhenPermissionGranted() {
        composeTestRule.setContent {
            WearApp(
                hr = 72,
                isConnected = true,
                isStill = true,
                status = "All Ready",
                hasPermission = true,
                standaloneActive = false,
                standalonePhase = "",
                standaloneTimeLeft = 0f,
                onStartStandalone = {},
                onStopStandalone = {},
                onGrantPermission = {},
            )
        }

        composeTestRule.onNodeWithText("72").assertIsDisplayed()
        composeTestRule.onNodeWithText("LINKED").assertIsDisplayed()
    }

    @Test
    fun testGrantPermissionButton_isClickable() {
        var clicked = false
        composeTestRule.setContent {
            WearApp(
                hr = 0,
                isConnected = false,
                isStill = true,
                status = "No Permission",
                hasPermission = false,
                standaloneActive = false,
                standalonePhase = "",
                standaloneTimeLeft = 0f,
                onStartStandalone = {},
                onStopStandalone = {},
                onGrantPermission = { clicked = true }
            )
        }

        composeTestRule.onNodeWithText("Setup").performClick()
        assert(clicked)
    }

    @Test
    fun showsOfflineStatus_whenNotConnected() {
        composeTestRule.setContent {
            WearApp(
                hr = 0,
                isConnected = false,
                isStill = true,
                status = "Searching...",
                hasPermission = true,
                standaloneActive = false,
                standalonePhase = "",
                standaloneTimeLeft = 0f,
                onStartStandalone = {},
                onStopStandalone = {},
                onGrantPermission = {},
            )
        }

        composeTestRule.onNodeWithText("OFFLINE").assertIsDisplayed()
    }
}
