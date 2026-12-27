package com.northfield.hangcraft.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.northfield.hangcraft.domain.HangingSolver
import com.northfield.hangcraft.domain.SampleGalleryWalls
import com.northfield.hangcraft.ui.theme.HangCraftTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class HangCraftStudioUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `studio screen renders canvas, switches dock tabs, and opens calibrator modal`() {
        composeRule.setContent {
            TestStudioHost()
        }

        composeRule.onNodeWithTag("hangcraft_studio_root").assertIsDisplayed()
        composeRule.onNodeWithTag("gallery_wall_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("wall_selector_pill").assertIsDisplayed()

        // Switch to Nails dock tab and verify exact nail schedule displays
        composeRule.onNodeWithTag("dock_tab_nails").performClick()
        runCatching {
            composeRule.waitUntil(timeoutMillis = 5_000) {
                runCatching {
                    composeRule.onNodeWithTag("nail_coordinates_panel").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }
        }.onFailure { err ->
            val nailsNodes = composeRule.onAllNodesWithTag("nail_coordinates_panel").fetchSemanticsNodes()
            val tabNode = composeRule.onNodeWithTag("dock_tab_nails").fetchSemanticsNode()
            val msg = "Nails timeout: nodes=${nailsNodes.size} " +
                "bounds=${nailsNodes.firstOrNull()?.boundsInRoot} " +
                "tabBounds=${tabNode.boundsInRoot} " +
                "tabCfg=${tabNode.config} " +
                "err=${err.message?.lines()?.firstOrNull()}"
            throw AssertionError(msg, err)
        }
        composeRule.onNodeWithText("Exact Nail-Hook Schedule").assertIsDisplayed()

        // Switch to Wall dock tab and open Calibrator modal
        composeRule.onNodeWithTag("dock_tab_wall").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("calibrate_wall_button").performScrollTo().assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("calibrate_wall_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("camera_calibrator_sheet").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
    }
}

@Composable
private fun TestStudioHost() {
    val starter = remember { SampleGalleryWalls.defaultLivingRoomTriptych() }
    var uiState by remember {
        mutableStateOf(
            StudioUiState(
                walls = listOf(starter),
                activeWall = starter,
                solution = HangingSolver.solve(starter),
                selectedFrameId = starter.frames.first().id,
            ),
        )
    }
    val snackbarHostState = remember { SnackbarHostState() }
    HangCraftTheme {
        HangCraftStudioContent(
            state = uiState,
            snackbarHostState = snackbarHostState,
            onOpenModal = { modal -> uiState = uiState.copy(activeModal = modal) },
            onCloseModal = { uiState = uiState.copy(activeModal = StudioModal.NONE) },
            onSelectDockMode = { mode -> uiState = uiState.copy(dockMode = mode) },
            onSelectFrame = { id -> uiState = uiState.copy(selectedFrameId = id) },
            onMoveFrame = { _, _, _ -> },
            onSelectWall = {},
            onCreateWall = { _, _, _ -> },
            onLoadPreset = {},
            onDeleteWall = {},
            onAddFrame = {},
            onRemoveSelectedFrame = {},
            onPickArtPhoto = {},
            onUpdateWallDimensions = { _, _, _, _, _, _, _, _ -> },
            onUpdateSelectedFrame = { _, _, _, _, _, _ -> },
            onSelectCalibrationRef = {},
            onToggleLiveCamera = {},
            onApplyCalibration = { _, _, _ -> },
            onPickRoomPhotoForAi = {},
            onRunCuratorWithoutPhoto = {},
            onApplyCritique = {},
            onPurchase = { _, _ -> },
            onRestorePurchases = {},
            onToggleProPreview = {},
            onSetUnit = {},
            onSetDynamicColor = {},
            onSignInGoogle = {},
            onSignOut = {},
            onSyncPush = {},
            onSyncPull = {},
            onExportJson = {},
            onImportJson = {},
            onShareText = {},
            onSharePng = {},
            onExportCsv = {},
            onExportProPdf = {},
        )
    }
}
