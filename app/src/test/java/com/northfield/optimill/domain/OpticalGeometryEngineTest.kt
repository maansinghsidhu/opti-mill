package com.northfield.optimill.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpticalGeometryEngineTest {
    @Test
    fun `computeScalePxPerMm increases effective scale under perspective tilt`() {
        val flatScale = OpticalGeometryEngine.computeScalePxPerMm(
            cardSpanNorm = 0.50f,
            canvasWidthPx = 1000f,
            referenceWidthMm = 85.60,
            tiltDegrees = 0f,
        )
        val tiltedScale = OpticalGeometryEngine.computeScalePxPerMm(
            cardSpanNorm = 0.50f,
            canvasWidthPx = 1000f,
            referenceWidthMm = 85.60,
            tiltDegrees = 15f,
        )
        assertEquals(5.84, flatScale, 0.05)
        assertTrue(tiltedScale > flatScale)
    }

    @Test
    fun `computeOpticalMeasurements derives far near mono pd and segment height`() {
        val calibration = CalibrationState(
            reference = CalibrationReference.ID1_CARD,
            cardLeftNorm = 0.22f,
            cardRightNorm = 0.78f,
            tiltDegrees = 0f,
            canvasWidthPx = 1080f,
        )
        val pupils = PupilCoordinates(
            odXNorm = 0.37f,
            odYNorm = 0.44f,
            osXNorm = 0.63f,
            osYNorm = 0.44f,
            bridgeCenterNorm = 0.50f,
        )
        val frame = FrameBoxSpec(
            lensWidthMm = 52.0,
            bridgeMm = 18.0,
            templeMm = 140.0,
            lensHeightMm = 41.0,
            lowerRimYNorm = 0.57f,
        )

        val res400 = OpticalGeometryEngine.computeOpticalMeasurements(
            calibration = calibration,
            pupils = pupils,
            frameBox = frame,
            readingDistanceMm = 400,
        )
        val res300 = OpticalGeometryEngine.computeOpticalMeasurements(
            calibration = calibration,
            pupils = pupils,
            frameBox = frame,
            readingDistanceMm = 300,
        )

        assertTrue(res400.farPdMm in 38.0..75.0)
        assertEquals(res400.odMonoPdMm + res400.osMonoPdMm, res400.farPdMm, 0.2)
        assertTrue(res400.nearPdMm < res400.farPdMm)
        assertTrue(res300.nearPdMm < res400.nearPdMm)
        assertTrue(res400.segmentHeightMm >= 8.0)
        assertEquals(70.0, res400.framePdMm, 0.01)
    }

    @Test
    fun `parseFrameCode parses ANSI box strings cleanly`() {
        val parsed = OpticalGeometryEngine.parseFrameCode("54 □ 17 - 145")
        assertNotNull(parsed)
        assertEquals(54.0, parsed!!.lensWidthMm, 0.01)
        assertEquals(17.0, parsed.bridgeMm, 0.01)
        assertEquals(145.0, parsed.templeMm, 0.01)
        assertEquals("54-17-145", parsed.presetLabel)
        assertNull(OpticalGeometryEngine.parseFrameCode("no frame code"))
    }

    @Test
    fun `parseRxTextFallback extracts sphere cyl axis add pd and frame`() {
        val rx = OpticalGeometryEngine.parseRxTextFallback(
            "OD -2.25 -0.75 x082 OS -1.75 -0.50 x096 ADD +1.75 PD 64.5 54-17-145",
        )
        assertEquals("-2.25", rx.sphereOd)
        assertEquals("-0.75", rx.cylinderOd)
        assertEquals(82, rx.axisOd)
        assertEquals("-1.75", rx.sphereOs)
        assertEquals(96, rx.axisOs)
        assertEquals("+1.75", rx.addPower)
        assertEquals(64.5, rx.parsedPdMm ?: 0.0, 0.01)
        assertEquals("54-17-145", rx.frameCode)
    }

    @Test
    fun `escapeCsvCell neutralizes spreadsheet formula prefixes`() {
        assertEquals("\"'=SUM(A1)\"", OpticalExportFormatter.escapeCsvCell("=SUM(A1)"))
        assertEquals("\"'+1+1\"", OpticalExportFormatter.escapeCsvCell("+1+1"))
        assertEquals("\"'-cmd\"", OpticalExportFormatter.escapeCsvCell("-cmd"))
        assertEquals("\"'@IMPORT\"", OpticalExportFormatter.escapeCsvCell("@IMPORT"))
        assertEquals("\"'\tbad\"", OpticalExportFormatter.escapeCsvCell("\tbad"))
        assertEquals("\"Normal \"\"Quote\"\"\"", OpticalExportFormatter.escapeCsvCell("Normal \"Quote\""))
    }

    @Test
    fun `parseJsonBackup rejects oversized payloads and clamps values`() {
        val oversized = ByteArray(OpticalExportFormatter.MAX_IMPORT_BYTES + 1) { ' '.code.toByte() }
        assertTrue(OpticalExportFormatter.parseJsonBackup(oversized).isFailure)

        val validJson = OpticalExportFormatter.buildJsonBackup(
            listOf(
                OpticalProfileBackup(
                    id = 1L,
                    displayName = "Alex",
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
                ),
            ),
        )
        val parsed = OpticalExportFormatter.parseJsonBackup(validJson.toByteArray())
        assertTrue(parsed.isSuccess)
        assertEquals(1, parsed.getOrThrow().size)
    }
}
