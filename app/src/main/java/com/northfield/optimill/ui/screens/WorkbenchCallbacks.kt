package com.northfield.optimill.ui.screens

import androidx.compose.runtime.Immutable
import com.northfield.optimill.domain.ActiveEyeTarget
import com.northfield.optimill.domain.CalibrationReference
import com.northfield.optimill.domain.WorkbenchStep
import com.northfield.optimill.ui.ActiveModalSheet

@Immutable
data class WorkbenchCallbacks(
    val onSelectStep: (WorkbenchStep) -> Unit = {},
    val onUpdateCalibrationBounds: (Float, Float, Float) -> Unit = { _, _, _ -> },
    val onSelectReference: (CalibrationReference) -> Unit = {},
    val onUpdateTilt: (Float) -> Unit = {},
    val onPickPhoto: () -> Unit = {},
    val onCapturePhoto: () -> Unit = {},
    val onResetRig: () -> Unit = {},
    val onSelectEyeTarget: (ActiveEyeTarget) -> Unit = {},
    val onNudgeTarget: (Float, Float) -> Unit = { _, _ -> },
    val onDragLoupe: (ActiveEyeTarget, Float, Float) -> Unit = { _, _, _ -> },
    val onUpdateFrameBox: (Double, Double, Double, Double, Float) -> Unit = { _, _, _, _, _ -> },
    val onApplyFrameCode: (String) -> Unit = {},
    val onSaveMeasurement: () -> Unit = {},
    val onShareSummary: () -> Unit = {},
    val onSelectProfile: (Long) -> Unit = {},
    val onDeleteProfile: (Long) -> Unit = {},
    val onExportPdf: () -> Unit = {},
    val onExportCsv: () -> Unit = {},
    val onOpenModal: (ActiveModalSheet) -> Unit = {},
    val onClearSnackbar: () -> Unit = {},
)
