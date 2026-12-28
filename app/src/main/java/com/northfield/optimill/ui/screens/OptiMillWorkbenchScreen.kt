package com.northfield.optimill.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.optimill.R
import com.northfield.optimill.domain.ActiveEyeTarget
import com.northfield.optimill.domain.CalibrationReference
import com.northfield.optimill.domain.FrameFitVerdict
import com.northfield.optimill.domain.WorkbenchStep
import com.northfield.optimill.ui.OptiMillUiState
import com.northfield.optimill.ui.components.CardLockCalibrationCanvas
import com.northfield.optimill.ui.components.DualEyeLoupeCanvas
import com.northfield.optimill.ui.components.FrameFitOverlayCanvas
import com.northfield.optimill.ui.theme.OptiMillMetricLarge
import com.northfield.optimill.ui.theme.OptiMillMetricMedium
import com.northfield.optimill.ui.theme.OptiMillMetricSmall
import java.util.Locale

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun OptiMillWorkbenchScreen(
    state: OptiMillUiState,
    onSelectStep: (WorkbenchStep) -> Unit,
    onUpdateCalibrationBounds: (Float, Float, Float) -> Unit,
    onSelectReference: (CalibrationReference) -> Unit,
    onUpdateTilt: (Float) -> Unit,
    onPickPhoto: () -> Unit,
    onCapturePhoto: () -> Unit,
    onResetRig: () -> Unit,
    onSelectEyeTarget: (ActiveEyeTarget) -> Unit,
    onNudgeTarget: (Float, Float) -> Unit,
    onDragLoupe: (ActiveEyeTarget, Float, Float) -> Unit,
    onUpdateFrameBox: (Double, Double, Double, Double, Float) -> Unit,
    onApplyFrameCode: (String) -> Unit,
    onSaveMeasurement: () -> Unit,
    onShareSummary: () -> Unit,
    onSelectProfile: (Long) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onOpenNewProfileDialog: () -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenProSheet: () -> Unit,
    onOpenSettingsSheet: () -> Unit,
    onOpenRxSheet: () -> Unit,
    onClearSnackbar: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            WorkbenchTopHeader(
                state = state,
                onSelectVault = { onSelectStep(WorkbenchStep.VAULT) },
                onOpenRx = onOpenRxSheet,
                onOpenPro = onOpenProSheet,
                onOpenSettings = onOpenSettingsSheet,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            StepRailBar(
                currentStep = state.currentStep,
                onSelectStep = onSelectStep,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                when (state.currentStep) {
                    WorkbenchStep.CALIBRATE -> CalibrateStepPane(
                        state = state,
                        onUpdateCalibrationBounds = onUpdateCalibrationBounds,
                        onSelectReference = onSelectReference,
                        onUpdateTilt = onUpdateTilt,
                        onPickPhoto = onPickPhoto,
                        onCapturePhoto = onCapturePhoto,
                        onResetRig = onResetRig,
                        onNextLoupes = { onSelectStep(WorkbenchStep.LOUPES) },
                    )
                    WorkbenchStep.LOUPES -> DualLoupeStepPane(
                        state = state,
                        onSelectEyeTarget = onSelectEyeTarget,
                        onNudgeTarget = onNudgeTarget,
                        onDragLoupe = onDragLoupe,
                        onSaveMeasurement = onSaveMeasurement,
                        onShareSummary = onShareSummary,
                        onNextFrameFit = { onSelectStep(WorkbenchStep.FRAME_FIT) },
                    )
                    WorkbenchStep.FRAME_FIT -> FrameFitStepPane(
                        state = state,
                        onUpdateFrameBox = onUpdateFrameBox,
                        onApplyFrameCode = onApplyFrameCode,
                        onSaveMeasurement = onSaveMeasurement,
                        onOpenRxSheet = onOpenRxSheet,
                        onOpenProSheet = onOpenProSheet,
                    )
                    WorkbenchStep.VAULT -> VaultStepPane(
                        state = state,
                        onSelectProfile = onSelectProfile,
                        onDeleteProfile = onDeleteProfile,
                        onOpenNewProfileDialog = onOpenNewProfileDialog,
                        onOpenRxSheet = onOpenRxSheet,
                        onExportPdf = onExportPdf,
                        onExportCsv = onExportCsv,
                        onShareSummary = onShareSummary,
                        onOpenProSheet = onOpenProSheet,
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkbenchTopHeader(
    state: OptiMillUiState,
    onSelectVault: () -> Unit,
    onOpenRx: () -> Unit,
    onOpenPro: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onSelectVault),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val profileName = state.activeProfile?.displayName
                    ?: stringResource(R.string.default_profile_name)
                val tierLabel = if (state.isPro) {
                    stringResource(R.string.badge_pro)
                } else {
                    stringResource(R.string.badge_free)
                }
                Text(
                    text = "$profileName · $tierLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenRx,
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_open_rx_scan"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DocumentScanner,
                        contentDescription = stringResource(R.string.cd_rx_scanner),
                    )
                }
                IconButton(
                    onClick = onOpenPro,
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_open_pro"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = stringResource(R.string.cd_pro_upgrade),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_open_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.cd_settings),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepRailBar(
    currentStep: WorkbenchStep,
    onSelectStep: (WorkbenchStep) -> Unit,
) {
    val steps = listOf(
        Triple(WorkbenchStep.CALIBRATE, R.string.step_calibrate, "step_calibrate"),
        Triple(WorkbenchStep.LOUPES, R.string.step_loupes, "step_loupes"),
        Triple(WorkbenchStep.FRAME_FIT, R.string.step_frame_fit, "step_frame_fit"),
        Triple(WorkbenchStep.VAULT, R.string.step_vault, "step_vault"),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        steps.forEach { (step, labelRes, tag) ->
            val selected = currentStep == step
            Surface(
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag(tag)
                    .clickable { onSelectStep(step) },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalibrateStepPane(
    state: OptiMillUiState,
    onUpdateCalibrationBounds: (Float, Float, Float) -> Unit,
    onSelectReference: (CalibrationReference) -> Unit,
    onUpdateTilt: (Float) -> Unit,
    onPickPhoto: () -> Unit,
    onCapturePhoto: () -> Unit,
    onResetRig: () -> Unit,
    onNextLoupes: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.calibrate_heading),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.calibrate_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        CardLockCalibrationCanvas(
            calibration = state.calibration,
            pxPerMm = state.measurement.pxPerMm,
            importedPhoto = state.importedPhoto,
            onCardBoundsChanged = onUpdateCalibrationBounds,
        )

        // Calibration Reference Selector
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CalibrationReference.entries.forEach { ref ->
                val labelRes = when (ref) {
                    CalibrationReference.ID1_CARD -> R.string.ref_id1_card
                    CalibrationReference.US_QUARTER -> R.string.ref_coin
                    CalibrationReference.RULER_50 -> R.string.ref_ruler_50
                }
                FilterChip(
                    selected = state.calibration.reference == ref,
                    onClick = { onSelectReference(ref) },
                    label = { Text(stringResource(labelRes)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_ref_${ref.code}"),
                )
            }
        }

        // Card Width Fine Nudge + Tilt Slider
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.label_tilt_deg,
                            state.calibration.tiltDegrees,
                        ),
                        style = OptiMillMetricSmall,
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f px/mm", state.measurement.pxPerMm),
                        style = OptiMillMetricMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = state.calibration.tiltDegrees,
                    onValueChange = onUpdateTilt,
                    valueRange = 0f..15f,
                )
            }
        }

        // Photo Picker & Camera Actions
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(
                onClick = onPickPhoto,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_pick_photo"),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_photo_picker))
            }
            OutlinedButton(
                onClick = onCapturePhoto,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_capture_photo"),
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_camera_capture))
            }
            OutlinedButton(
                onClick = onResetRig,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_reset_rig"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_reset_rig))
            }
        }

        Button(
            onClick = onNextLoupes,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("btn_next_loupes"),
        ) {
            Text(stringResource(R.string.btn_next_loupes))
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
private fun DualLoupeStepPane(
    state: OptiMillUiState,
    onSelectEyeTarget: (ActiveEyeTarget) -> Unit,
    onNudgeTarget: (Float, Float) -> Unit,
    onDragLoupe: (ActiveEyeTarget, Float, Float) -> Unit,
    onSaveMeasurement: () -> Unit,
    onShareSummary: () -> Unit,
    onNextFrameFit: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Clinical Millimeter Readouts Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricTile(
                label = stringResource(R.string.label_far_pd_short),
                value = String.format(Locale.US, "%.1f mm", state.measurement.farPdMm),
                tag = "txt_far_pd",
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.label_near_pd_short),
                value = String.format(Locale.US, "%.1f mm", state.measurement.nearPdMm),
                tag = "txt_near_pd",
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricTile(
                label = stringResource(R.string.label_od_mono),
                value = String.format(Locale.US, "%.1f mm", state.measurement.odMonoPdMm),
                tag = "txt_od_mono",
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.label_os_mono),
                value = String.format(Locale.US, "%.1f mm", state.measurement.osMonoPdMm),
                tag = "txt_os_mono",
                modifier = Modifier.weight(1f),
            )
        }

        DualEyeLoupeCanvas(
            pupils = state.pupils,
            result = state.measurement,
            activeTarget = state.activeEyeTarget,
            importedPhoto = state.importedPhoto,
            onSelectTarget = onSelectEyeTarget,
            onDragDelta = onDragLoupe,
        )

        // Target Selector (OD / Bridge / OS)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val targets = listOf(
                Triple(ActiveEyeTarget.OD_RIGHT, R.string.target_od, "btn_target_od"),
                Triple(ActiveEyeTarget.BRIDGE, R.string.target_bridge, "btn_target_bridge"),
                Triple(ActiveEyeTarget.OS_LEFT, R.string.target_os, "btn_target_os"),
            )
            targets.forEach { (target, resId, tag) ->
                FilterChip(
                    selected = state.activeEyeTarget == target,
                    onClick = { onSelectEyeTarget(target) },
                    label = { Text(stringResource(resId)) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag(tag),
                )
            }
        }

        // Precision Sub-Millimeter D-Pad Nudger
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNudgeTarget(-0.006f, 0f)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .sizeIn(minWidth = 56.dp, minHeight = 48.dp)
                        .testTag("btn_nudge_left"),
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_nudge_left),
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNudgeTarget(0f, -0.006f)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .sizeIn(minWidth = 56.dp, minHeight = 48.dp)
                        .testTag("btn_nudge_up"),
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.cd_nudge_up),
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNudgeTarget(0f, 0.006f)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .sizeIn(minWidth = 56.dp, minHeight = 48.dp)
                        .testTag("btn_nudge_down"),
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_nudge_down),
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNudgeTarget(0.006f, 0f)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .sizeIn(minWidth = 56.dp, minHeight = 48.dp)
                        .testTag("btn_nudge_right"),
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_nudge_right),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(
                onClick = onSaveMeasurement,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_measurement"),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_save_result))
            }
            OutlinedButton(
                onClick = onShareSummary,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_share_summary"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_share_order))
            }
        }

        Button(
            onClick = onNextFrameFit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("btn_next_frame_fit"),
        ) {
            Text(stringResource(R.string.btn_next_frame_fit))
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FrameFitStepPane(
    state: OptiMillUiState,
    onUpdateFrameBox: (Double, Double, Double, Double, Float) -> Unit,
    onApplyFrameCode: (String) -> Unit,
    onSaveMeasurement: () -> Unit,
    onOpenRxSheet: () -> Unit,
    onOpenProSheet: () -> Unit,
) {
    val verdictRes = when (state.measurement.fitVerdict) {
        FrameFitVerdict.IDEAL_CENTER -> R.string.verdict_ideal
        FrameFitVerdict.SLIGHT_DECENTRATION -> R.string.verdict_slight
        FrameFitVerdict.WIDE_BRIDGE_ALERT -> R.string.verdict_wide
        FrameFitVerdict.TIGHT_BRIDGE_ALERT -> R.string.verdict_tight
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricTile(
                label = stringResource(R.string.hud_seg_height),
                value = String.format(Locale.US, "%.1f mm", state.measurement.segmentHeightMm),
                tag = "txt_seg_height",
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.label_frame_pd),
                value = String.format(
                    Locale.US,
                    "%.1f mm (%+.1f)",
                    state.measurement.framePdMm,
                    state.measurement.perEyeDecentrationMm,
                ),
                tag = "txt_frame_pd",
                modifier = Modifier.weight(1f),
            )
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {
            Text(
                text = stringResource(verdictRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("txt_fit_verdict"),
            )
        }

        FrameFitOverlayCanvas(
            frameBox = state.frameBox,
            result = state.measurement,
            onLowerRimNormChanged = { nextRim ->
                onUpdateFrameBox(
                    state.frameBox.lensWidthMm,
                    state.frameBox.bridgeMm,
                    state.frameBox.templeMm,
                    state.frameBox.lensHeightMm,
                    nextRim,
                )
            },
        )

        // Frame Stamp Quick Presets
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("49-19-140", "52-18-140", "55-18-145").forEach { code ->
                FilterChip(
                    selected = state.frameBox.presetLabel == code,
                    onClick = { onApplyFrameCode(code) },
                    label = { Text(code) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_frame_$code"),
                )
            }
        }

        // Lens Width & Bridge Sliders
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_lens_width_a, state.frameBox.lensWidthMm),
                    style = OptiMillMetricSmall,
                )
                Slider(
                    value = state.frameBox.lensWidthMm.toFloat(),
                    onValueChange = { a ->
                        onUpdateFrameBox(
                            a.toInt().toDouble(),
                            state.frameBox.bridgeMm,
                            state.frameBox.templeMm,
                            state.frameBox.lensHeightMm,
                            state.frameBox.lowerRimYNorm,
                        )
                    },
                    valueRange = 42f..62f,
                )
                Text(
                    text = stringResource(R.string.label_bridge_dbl, state.frameBox.bridgeMm),
                    style = OptiMillMetricSmall,
                )
                Slider(
                    value = state.frameBox.bridgeMm.toFloat(),
                    onValueChange = { dbl ->
                        onUpdateFrameBox(
                            state.frameBox.lensWidthMm,
                            dbl.toInt().toDouble(),
                            state.frameBox.templeMm,
                            state.frameBox.lensHeightMm,
                            state.frameBox.lowerRimYNorm,
                        )
                    },
                    valueRange = 14f..24f,
                )
            }
        }

        // Comparison Matrix Preview
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.matrix_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (!state.isPro) {
                        OutlinedButton(
                            onClick = onOpenProSheet,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.badge_pro))
                        }
                    }
                }
                val visibleProfiles = if (state.isPro) state.profiles else state.profiles.take(2)
                visibleProfiles.forEach { p ->
                    val framePd = p.lensWidthMm + p.bridgeMm
                    val dec = (framePd - state.measurement.farPdMm) / 2.0
                    Text(
                        text = String.format(
                            Locale.US,
                            "%s · %.0f-%.0f-%.0f · %+.1f mm",
                            p.displayName,
                            p.lensWidthMm,
                            p.bridgeMm,
                            p.templeMm,
                            dec,
                        ),
                        style = OptiMillMetricSmall,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(
                onClick = onSaveMeasurement,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_save_result))
            }
            OutlinedButton(
                onClick = onOpenRxSheet,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.DocumentScanner, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_scan_rx))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VaultStepPane(
    state: OptiMillUiState,
    onSelectProfile: (Long) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onOpenNewProfileDialog: () -> Unit,
    onOpenRxSheet: () -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onShareSummary: () -> Unit,
    onOpenProSheet: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.vault_profiles_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Button(
                onClick = onOpenNewProfileDialog,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_add_profile"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.btn_add_profile))
            }
        }

        state.profiles.forEach { profile ->
            val selected = profile.id == state.activeProfileId
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectProfile(profile.id) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "${profile.displayName} (${profile.relationshipLabel})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "Far %.1f · Near %.1f · Seg %.1f mm · %.0f-%.0f-%.0f",
                                profile.farPdMm,
                                profile.nearPdMm,
                                profile.segmentHeightMm,
                                profile.lensWidthMm,
                                profile.bridgeMm,
                                profile.templeMm,
                            ),
                            style = OptiMillMetricSmall,
                        )
                    }
                    if (state.profiles.size > 1) {
                        IconButton(
                            onClick = { onDeleteProfile(profile.id) },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_profile),
                            )
                        }
                    }
                }
            }
        }

        // Export & Optician Sheet Actions
        Text(
            text = stringResource(R.string.vault_exports_title),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    if (state.isPro) onExportPdf() else onOpenProSheet()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_pdf"),
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_export_pdf))
            }
            FilledTonalButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_csv"),
            ) {
                Icon(Icons.Rounded.TableChart, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_export_csv))
            }
            OutlinedButton(
                onClick = onShareSummary,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_share_order))
            }
            OutlinedButton(
                onClick = onOpenRxSheet,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.DocumentScanner, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_scan_rx))
            }
        }

        // History Timeline
        Text(
            text = stringResource(R.string.vault_history_title),
            style = MaterialTheme.typography.titleMedium,
        )
        val visibleHistory = if (state.isPro) state.history else state.history.take(3)
        if (visibleHistory.isEmpty()) {
            Text(
                text = stringResource(R.string.vault_history_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            visibleHistory.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "Far %.1f mm · OD %.1f / OS %.1f · Seg %.1f mm",
                                item.farPdMm,
                                item.odMonoPdMm,
                                item.osMonoPdMm,
                                item.segmentHeightMm,
                            ),
                            style = OptiMillMetricSmall,
                        )
                        Text(
                            text = "${item.frameCode} · ${item.calibrationSource}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AnimatedContent(targetState = value, label = "metric_roll") { displayed ->
                Text(
                    text = displayed,
                    style = OptiMillMetricLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag(tag),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
