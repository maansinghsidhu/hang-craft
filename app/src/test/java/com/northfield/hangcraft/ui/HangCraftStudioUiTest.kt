package com.northfield.hangcraft.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import com.northfield.hangcraft.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class HangCraftStudioUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `studio screen renders canvas, switches dock tabs, and opens calibrator modal`() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("gallery_wall_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("hangcraft_studio_root").assertIsDisplayed()
        composeRule.onNodeWithTag("gallery_wall_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("wall_selector_pill").assertIsDisplayed()

        // Switch to Nails dock tab and verify exact nail schedule displays
        composeRule.onNodeWithTag("dock_tab_nails").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nail_coordinates_panel").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nail_coordinates_panel").assertIsDisplayed()
        composeRule.onNodeWithText("Exact Nail-Hook Schedule").assertIsDisplayed()

        // Switch to Wall dock tab and open Calibrator modal
        composeRule.onNodeWithTag("dock_tab_wall").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("calibrate_wall_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("calibrate_wall_button")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("camera_calibrator_sheet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("camera_calibrator_sheet").assertIsDisplayed()
    }
}
