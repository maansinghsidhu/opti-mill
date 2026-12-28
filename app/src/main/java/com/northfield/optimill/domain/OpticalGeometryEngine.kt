package com.northfield.optimill.domain

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt

object OpticalGeometryEngine {
    private const val VERTEX_CONVERGENCE_OFFSET_MM = 27.0
    private const val MIN_SPAN_NORM = 0.08f
    private const val MAX_TILT_DEG = 25f
    private const val DEFAULT_CANVAS_WIDTH_PX = 1080f

    private val frameCodeRegex = Regex("""(\d{2})\s*[-/□\s]\s*(\d{2})\s*[-/\s]\s*(\d{3})""")
    private val pdRegex = Regex("""(?i)\b(?:pd|pupillary\s*distance)\s*[:=]?\s*(\d{2}(?:\.\d{1,2})?)""")
    private val addRegex = Regex("""(?i)\badd\s*[:=]?\s*([+-]?\d\.\d{2})""")
    private val odLineRegex = Regex("""(?i)\b(?:od|right|r)\b[^\n]*?([+-]\d+(?:\.\d{2})?)""")
    private val osLineRegex = Regex("""(?i)\b(?:os|left|l)\b[^\n]*?([+-]\d+(?:\.\d{2})?)""")
    private val sphCylAxisRegex = Regex("""([+-]\d\.\d{2})\s+([+-]\d\.\d{2})\s*[x×]?\s*(\d{1,3})""")

    fun roundTenth(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    fun roundHalf(value: Double): Double = (value * 2.0).roundToInt() / 2.0

    fun computeScalePxPerMm(
        cardSpanNorm: Float,
        canvasWidthPx: Float,
        referenceWidthMm: Double,
        tiltDegrees: Float,
    ): Double {
        val safeCanvasPx = max(canvasWidthPx, 100f).toDouble()
        val safeSpanNorm = cardSpanNorm.coerceIn(MIN_SPAN_NORM, 0.96f).toDouble()
        val clampedTiltRad = Math.toRadians(tiltDegrees.coerceIn(0f, MAX_TILT_DEG).toDouble())
        val cosTilt = cos(clampedTiltRad).coerceAtLeast(0.75)
        val apparentSpanPx = safeSpanNorm * safeCanvasPx
        val effectiveReferenceMm = referenceWidthMm.coerceAtLeast(10.0) * cosTilt
        return (apparentSpanPx / effectiveReferenceMm).coerceIn(1.0, 80.0)
    }

    fun computeOpticalMeasurements(
        calibration: CalibrationState,
        pupils: PupilCoordinates,
        frameBox: FrameBoxSpec,
        readingDistanceMm: Int,
    ): OpticalMeasurementResult {
        val widthPx = if (calibration.canvasWidthPx > 100f) calibration.canvasWidthPx else DEFAULT_CANVAS_WIDTH_PX
        val spanNorm = abs(calibration.cardRightNorm - calibration.cardLeftNorm)
        val pxPerMm = computeScalePxPerMm(
            cardSpanNorm = spanNorm,
            canvasWidthPx = widthPx,
            referenceWidthMm = calibration.reference.widthMm,
            tiltDegrees = calibration.tiltDegrees,
        )

        val odPx = pupils.odXNorm.coerceIn(0.05f, 0.95f) * widthPx
        val osPx = pupils.osXNorm.coerceIn(0.05f, 0.95f) * widthPx
        val bridgePx = pupils.bridgeCenterNorm.coerceIn(0.10f, 0.90f) * widthPx

        val odRaw = abs(bridgePx - odPx) / pxPerMm
        val osRaw = abs(osPx - bridgePx) / pxPerMm
        val odMono = roundTenth(odRaw.coerceIn(18.0, 45.0))
        val osMono = roundTenth(osRaw.coerceIn(18.0, 45.0))
        val farPd = roundTenth(odMono + osMono)

        val safeReadingMm = readingDistanceMm.coerceIn(250, 750).toDouble()
        val nearPd = roundTenth(
            farPd * (safeReadingMm / (safeReadingMm + VERTEX_CONVERGENCE_OFFSET_MM)),
        )
        val asymmetry = roundTenth(abs(odMono - osMono))

        val avgPupilY = (pupils.odYNorm + pupils.osYNorm) / 2f
        val rimDeltaNorm = max(0f, frameBox.lowerRimYNorm - avgPupilY)
        val segmentHeight = roundTenth(((rimDeltaNorm * widthPx) / pxPerMm).coerceIn(8.0, 38.0))

        val framePd = roundTenth(frameBox.lensWidthMm + frameBox.bridgeMm)
        val decentration = roundTenth((framePd - farPd) / 2.0)
        val fitRatio = if (framePd > 0.0) (farPd / framePd) else 1.0

        val verdict = when {
            abs(decentration) <= 2.5 -> FrameFitVerdict.IDEAL_CENTER
            decentration > 5.0 -> FrameFitVerdict.WIDE_BRIDGE_ALERT
            decentration < -2.5 -> FrameFitVerdict.TIGHT_BRIDGE_ALERT
            else -> FrameFitVerdict.SLIGHT_DECENTRATION
        }

        return OpticalMeasurementResult(
            farPdMm = farPd,
            nearPdMm = nearPd,
            odMonoPdMm = odMono,
            osMonoPdMm = osMono,
            asymmetryMm = asymmetry,
            segmentHeightMm = segmentHeight,
            pxPerMm = roundTenth(pxPerMm),
            readingDistanceMm = safeReadingMm.toInt(),
            framePdMm = framePd,
            perEyeDecentrationMm = decentration,
            fitRatio = (fitRatio * 100.0).roundToInt() / 100.0,
            fitVerdict = verdict,
        )
    }

    fun parseFrameCode(rawCode: String): FrameBoxSpec? {
        val match = frameCodeRegex.find(rawCode.trim()) ?: return null
        val a = match.groupValues[1].toDoubleOrNull()?.coerceIn(38.0, 66.0) ?: return null
        val dbl = match.groupValues[2].toDoubleOrNull()?.coerceIn(12.0, 26.0) ?: return null
        val temple = match.groupValues[3].toDoubleOrNull()?.coerceIn(115.0, 160.0) ?: return null
        val estimatedB = roundTenth((a * 0.78).coerceIn(28.0, 54.0))
        return FrameBoxSpec(
            lensWidthMm = a,
            bridgeMm = dbl,
            templeMm = temple,
            lensHeightMm = estimatedB,
            presetLabel = "${a.toInt()}-${dbl.toInt()}-${temple.toInt()}",
        )
    }

    fun parseRxTextFallback(
        rawText: String,
        sourceLabel: String = "Offline Parser",
    ): PrescriptionRecord {
        val cleaned = rawText.trim()
        val matches = sphCylAxisRegex.findAll(cleaned).toList()
        val odTriple = matches.getOrNull(0)
        val osTriple = matches.getOrNull(1)

        val sphOd = odTriple?.groupValues?.getOrNull(1)
            ?: odLineRegex.find(cleaned)?.groupValues?.getOrNull(1)
            ?: "-1.75"
        val cylOd = odTriple?.groupValues?.getOrNull(2) ?: "-0.50"
        val axisOd = odTriple?.groupValues?.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 180) ?: 85

        val sphOs = osTriple?.groupValues?.getOrNull(1)
            ?: osLineRegex.find(cleaned)?.groupValues?.getOrNull(1)
            ?: "-1.50"
        val cylOs = osTriple?.groupValues?.getOrNull(2) ?: "-0.25"
        val axisOs = osTriple?.groupValues?.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 180) ?: 92

        val add = addRegex.find(cleaned)?.groupValues?.getOrNull(1) ?: "+1.50"
        val parsedPd = pdRegex.find(cleaned)?.groupValues?.getOrNull(1)
            ?.toDoubleOrNull()?.coerceIn(45.0, 82.0)
        val parsedFrame = parseFrameCode(cleaned)?.presetLabel ?: "52-18-140"

        return PrescriptionRecord(
            sphereOd = sphOd,
            cylinderOd = cylOd,
            axisOd = axisOd,
            sphereOs = sphOs,
            cylinderOs = cylOs,
            axisOs = axisOs,
            addPower = add,
            frameCode = parsedFrame,
            parsedPdMm = parsedPd ?: 63.0,
            notes = cleaned.take(240),
            sourceLabel = sourceLabel,
        )
    }
}
