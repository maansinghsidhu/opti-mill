package com.northfield.optimill.domain

import kotlinx.serialization.Serializable

enum class CalibrationReference(
    val code: String,
    val widthMm: Double,
) {
    ID1_CARD("ID1_CARD", 85.60),
    US_QUARTER("US_QUARTER", 24.26),
    RULER_50("RULER_50", 50.00),
}

enum class WorkbenchStep {
    CALIBRATE,
    LOUPES,
    FRAME_FIT,
    VAULT,
}

enum class ActiveEyeTarget {
    OD_RIGHT,
    OS_LEFT,
    BRIDGE,
}

enum class NearDistancePreset(val distanceMm: Int) {
    CLOSE_300(300),
    STANDARD_400(400),
    LAPTOP_500(500),
    MUSIC_600(600),
}

enum class FrameFitVerdict {
    IDEAL_CENTER,
    SLIGHT_DECENTRATION,
    WIDE_BRIDGE_ALERT,
    TIGHT_BRIDGE_ALERT,
}

data class CalibrationState(
    val reference: CalibrationReference = CalibrationReference.ID1_CARD,
    val cardLeftNorm: Float = 0.22f,
    val cardRightNorm: Float = 0.78f,
    val tiltDegrees: Float = 0f,
    val canvasWidthPx: Float = 1080f,
    val sourceLabel: String = "Optical Calibration Rig",
)

data class PupilCoordinates(
    val odXNorm: Float = 0.37f,
    val odYNorm: Float = 0.44f,
    val osXNorm: Float = 0.63f,
    val osYNorm: Float = 0.44f,
    val bridgeCenterNorm: Float = 0.50f,
)

data class FrameBoxSpec(
    val lensWidthMm: Double = 52.0,
    val bridgeMm: Double = 18.0,
    val templeMm: Double = 140.0,
    val lensHeightMm: Double = 41.0,
    val lowerRimYNorm: Float = 0.57f,
    val presetLabel: String = "52-18-140",
)

data class OpticalMeasurementResult(
    val farPdMm: Double,
    val nearPdMm: Double,
    val odMonoPdMm: Double,
    val osMonoPdMm: Double,
    val asymmetryMm: Double,
    val segmentHeightMm: Double,
    val pxPerMm: Double,
    val readingDistanceMm: Int,
    val framePdMm: Double,
    val perEyeDecentrationMm: Double,
    val fitRatio: Double,
    val fitVerdict: FrameFitVerdict,
)

@Serializable
data class PrescriptionRecord(
    val sphereOd: String = "-1.75",
    val cylinderOd: String = "-0.50",
    val axisOd: Int? = 85,
    val sphereOs: String = "-1.50",
    val cylinderOs: String = "-0.25",
    val axisOs: Int? = 92,
    val addPower: String = "+1.50",
    val frameCode: String = "52-18-140",
    val parsedPdMm: Double? = 63.0,
    val notes: String = "",
    val sourceLabel: String = "Offline Parser",
)

@Serializable
data class OpticalProfileBackup(
    val id: Long = 0L,
    val displayName: String,
    val relationshipLabel: String,
    val farPdMm: Double,
    val nearPdMm: Double,
    val odMonoPdMm: Double,
    val osMonoPdMm: Double,
    val segmentHeightMm: Double,
    val lensWidthMm: Double,
    val bridgeMm: Double,
    val templeMm: Double,
    val lensHeightMm: Double,
    val readingDistanceMm: Int,
    val rx: PrescriptionRecord = PrescriptionRecord(),
    val notes: String = "",
    val updatedAtMillis: Long = 0L,
)

@Serializable
data class OpticalVaultBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val profiles: List<OpticalProfileBackup>,
)
