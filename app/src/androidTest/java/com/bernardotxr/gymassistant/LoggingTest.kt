package com.bernardotxr.gymassistant

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoggingTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun logsWeightAndSessionsAndShowsAnalysis() {
      try {
        app.onNodeWithText("Session").performScrollTo().performClick()
        app.onNodeWithText("Volleyball").performClick()
        app.waitUntil(10000) { app.onAllNodesWithContentDescription("Delete Volleyball session").fetchSemanticsNodes().isNotEmpty() }

        app.onNodeWithText("Weight").performScrollTo().performClick()
        app.waitUntil(10000) { app.onAllNodesWithTag("weight_input").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithTag("weight_input").performTextInput("82.3")
        app.onNodeWithText("Save").performClick()
        app.waitUntil(10000) { app.onAllNodesWithText("82.3 kg").fetchSemanticsNodes().isNotEmpty() }

        app.onNodeWithText("Session").performScrollTo().performClick()
        app.onNodeWithText("Gym").performClick()
        app.onAllNodesWithContentDescription("Add set").onFirst().performClick()
        app.onNodeWithText("Save · 1 exercise · 1 set").performClick()
        app.waitUntil(10000) { app.onAllNodesWithContentDescription("Delete Gym session").fetchSemanticsNodes().isNotEmpty() }

        app.onNodeWithText("Session").performScrollTo().performClick()
        app.onNodeWithText("Cardio").performClick()
        app.onNodeWithTag("minutes_input").performTextInput("30")
        app.onNodeWithTag("distance_input").performScrollTo().performTextInput("5")
        app.onNodeWithText("6:00 /km").assertExists()
        app.onNodeWithText("Save session").performScrollTo().performClick()
        app.waitUntil(10000) { app.onAllNodesWithContentDescription("Delete Run session").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText("Analysis").performClick()
        app.waitUntil(10000) { app.onAllNodesWithText("82.3 kg").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText("Cardio").performClick()
        app.onNodeWithText("5 km").assertExists()
      } catch (failure: Throwable) {
        InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("screencap -p /sdcard/gym-weight.png").close()
        throw failure
      }
    }
}
