package com.northfield.optimill

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import com.northfield.optimill.data.local.OpticalProfileEntity
import com.northfield.optimill.data.local.ThemeMode
import com.northfield.optimill.domain.ActiveEyeTarget
import com.northfield.optimill.domain.CalibrationState
import com.northfield.optimill.domain.FrameBoxSpec
import com.northfield.optimill.domain.OpticalGeometryEngine
import com.northfield.optimill.domain.PupilCoordinates
import com.northfield.optimill.domain.WorkbenchStep
import com.northfield.optimill.ui.OptiMillUiState
import com.northfield.optimill.ui.screens.OptiMillWorkbenchScreen
import com.northfield.optimill.ui.theme.OptiMillTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OptiMillUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun workbench_navigates_all_steps_and_dark_font_scale() {
        var uiState by mutableStateOf(
            OptiMillUiState(
                profiles = listOf(
                    OpticalProfileEntity(
                        id = 1L,
                        displayName = "Primary Profile",
                        relationshipLabel = "Self",
                        farPdMm = 63.0,
                        nearPdMm = 59.0,
                        odMonoPdMm = 31.5,
                        osMonoPdMm = 31.5,
                        segmentHeightMm = 18.0,
                        lensWidthMm = 52.0,
                        bridgeMm = 18.0,
                        templeMm = 140.0,
                        lensHeightMm = 41.0,
                        readingDistanceMm = 400,
                        rxJson = "{}",
                        notes = "",
                        updatedAtMillis = 0L,
                    ),
                ),
            ),
        )

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = baseDensity.density,
                    fontScale = 1.5f,
                ),
            ) {
                OptiMillTheme(themeMode = ThemeMode.DARK, dynamicColor = false) {
                    OptiMillWorkbenchScreen(
                        state = uiState,
                        onSelectStep = { step -> uiState = uiState.copy(currentStep = step) },
                        onUpdateCalibrationBounds = { l, r, w ->
                            val nextCal = uiState.calibration.copy(
                                cardLeftNorm = l,
                                cardRightNorm = r,
                                canvasWidthPx = w,
                            )
                            uiState = uiState.copy(
                                calibration = nextCal,
                                measurement = OpticalGeometryEngine.computeOpticalMeasurements(
                                    nextCal,
                                    uiState.pupils,
                                    uiState.frameBox,
                                    400,
                                ),
                            )
                        },
                        onSelectReference = { ref ->
                            uiState = uiState.copy(
                                calibration = uiState.calibration.copy(reference = ref),
                            )
                        },
                        onUpdateTilt = { tilt ->
                            uiState = uiState.copy(
                                calibration = uiState.calibration.copy(tiltDegrees = tilt),
                            )
                        },
                        onPickPhoto = {},
                        onCapturePhoto = {},
                        onResetRig = {
                            uiState = uiState.copy(
                                calibration = CalibrationState(),
                                pupils = PupilCoordinates(),
                            )
                        },
                        onSelectEyeTarget = { target ->
                            uiState = uiState.copy(activeEyeTarget = target)
                        },
                        onNudgeTarget = { dx, _ ->
                            val nextPupils = when (uiState.activeEyeTarget) {
                                ActiveEyeTarget.OD_RIGHT -> uiState.pupils.copy(
                                    odXNorm = uiState.pupils.odXNorm + dx,
                                )
                                ActiveEyeTarget.OS_LEFT -> uiState.pupils.copy(
                                    osXNorm = uiState.pupils.osXNorm + dx,
                                )
                                ActiveEyeTarget.BRIDGE -> uiState.pupils.copy(
                                    bridgeCenterNorm = uiState.pupils.bridgeCenterNorm + dx,
                                )
                            }
                            uiState = uiState.copy(
                                pupils = nextPupils,
                                measurement = OpticalGeometryEngine.computeOpticalMeasurements(
                                    uiState.calibration,
                                    nextPupils,
                                    uiState.frameBox,
                                    400,
                                ),
                            )
                        },
                        onDragLoupe = { _, _, _ -> },
                        onUpdateFrameBox = { a, dbl, t, b, rim ->
                            uiState = uiState.copy(
                                frameBox = FrameBoxSpec(a, dbl, t, b, rim),
                            )
                        },
                        onApplyFrameCode = {},
                        onSaveMeasurement = {},
                        onShareSummary = {},
                        onSelectProfile = {},
                        onDeleteProfile = {},
                        onOpenNewProfileDialog = {},
                        onExportPdf = {},
                        onExportCsv = {},
                        onOpenProSheet = {},
                        onOpenSettingsSheet = {},
                        onOpenRxSheet = {},
                        onClearSnackbar = {},
                    )
                }
            }
        }

        // Step 1: Calibration Rig visible
        composeRule.onNodeWithTag("canvas_card_lock").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_next_loupes").performClick()

        // Step 2: Dual 6x Loupes visible
        composeRule.onNodeWithTag("canvas_dual_loupe").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_far_pd").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_nudge_left").performClick()
        composeRule.onNodeWithTag("btn_next_frame_fit").performClick()

        // Step 3: Segment Height & Frame Fit visible
        composeRule.onNodeWithTag("canvas_frame_fit").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_fit_verdict").assertIsDisplayed()

        // Step 4: Family Optical Vault visible
        composeRule.onNodeWithTag("step_vault").performClick()
        composeRule.onNodeWithTag("btn_add_profile").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_csv").assertIsDisplayed()
    }
}
