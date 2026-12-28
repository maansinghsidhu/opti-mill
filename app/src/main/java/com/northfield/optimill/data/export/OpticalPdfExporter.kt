package com.northfield.optimill.data.export

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.optimill.domain.FrameBoxSpec
import com.northfield.optimill.domain.OpticalMeasurementResult
import com.northfield.optimill.domain.PrescriptionRecord
import java.io.ByteArrayOutputStream
import java.util.Locale

object OpticalPdfExporter {
    fun buildOpticianSheetPdf(
        profileName: String,
        result: OpticalMeasurementResult,
        frame: FrameBoxSpec,
        rx: PrescriptionRecord?,
    ): ByteArray {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.rgb(3, 105, 161)
                textSize = 22f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subHeaderPaint = Paint().apply {
                color = Color.rgb(15, 118, 110)
                textSize = 14f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(11, 23, 38)
                textSize = 12f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            val dividerPaint = Paint().apply {
                color = Color.rgb(200, 218, 232)
                strokeWidth = 1.5f
            }

            var y = 56f
            canvas.drawText("OptiMill — Optician Verification Sheet", 42f, y, headerPaint)
            y += 22f
            canvas.drawText("Profile: $profileName", 42f, y, subHeaderPaint)
            y += 16f
            canvas.drawLine(42f, y, 553f, y, dividerPaint)
            y += 28f

            val lines = buildList {
                add(String.format(Locale.US, "Binocular Far PD:       %.1f mm", result.farPdMm))
                add(
                    String.format(
                        Locale.US,
                        "Near PD (%d mm):        %.1f mm",
                        result.readingDistanceMm,
                        result.nearPdMm,
                    ),
                )
                add(String.format(Locale.US, "Monocular OD (Right):   %.1f mm", result.odMonoPdMm))
                add(String.format(Locale.US, "Monocular OS (Left):    %.1f mm", result.osMonoPdMm))
                add(String.format(Locale.US, "Progressive Seg Height: %.1f mm", result.segmentHeightMm))
                add(
                    String.format(
                        Locale.US,
                        "ANSI Frame Box:         %.0f - %.0f - %.0f (B=%.0f mm)",
                        frame.lensWidthMm,
                        frame.bridgeMm,
                        frame.templeMm,
                        frame.lensHeightMm,
                    ),
                )
                add(
                    String.format(
                        Locale.US,
                        "Frame PD / Decentration: %.1f mm (%+.1f mm/eye)",
                        result.framePdMm,
                        result.perEyeDecentrationMm,
                    ),
                )
                if (rx != null) {
                    add("")
                    add("Rx Reference (${rx.sourceLabel}):")
                    add("  OD: Sph ${rx.sphereOd}  Cyl ${rx.cylinderOd}  Axis ${rx.axisOd ?: "-"}")
                    add("  OS: Sph ${rx.sphereOs}  Cyl ${rx.cylinderOs}  Axis ${rx.axisOs ?: "-"}")
                    add("  ADD: ${rx.addPower}  Frame Stamp: ${rx.frameCode}")
                }
            }

            lines.forEach { line ->
                canvas.drawText(line, 42f, y, bodyPaint)
                y += 22f
            }

            document.finishPage(page)
            val output = ByteArrayOutputStream()
            document.writeTo(output)
            return output.toByteArray()
        } finally {
            document.close()
        }
    }
}
