package com.northfield.optimill.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

object OpticalExportFormatter {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_RECORDS = 250

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun escapeCsvCell(raw: String): String {
        val neutralized = if (raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$raw"
        } else {
            raw
        }
        val escapedQuotes = neutralized.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun formatPlainTextSummary(
        profileName: String,
        result: OpticalMeasurementResult,
        frame: FrameBoxSpec,
    ): String = buildString {
        appendLine("OptiMill Optical Measurement Summary")
        appendLine("Profile: $profileName")
        appendLine(
            String.format(
                Locale.US,
                "Far PD: %.1f mm | Near PD (%d mm): %.1f mm",
                result.farPdMm,
                result.readingDistanceMm,
                result.nearPdMm,
            ),
        )
        appendLine(
            String.format(
                Locale.US,
                "Monocular PD -> OD (Right): %.1f mm | OS (Left): %.1f mm",
                result.odMonoPdMm,
                result.osMonoPdMm,
            ),
        )
        appendLine(
            String.format(
                Locale.US,
                "Progressive Segment Height: %.1f mm",
                result.segmentHeightMm,
            ),
        )
        appendLine(
            String.format(
                Locale.US,
                "Frame Box (A-DBL-Temple / B): %.0f-%.0f-%.0f / %.0f mm | Decentration: %+.1f mm/eye",
                frame.lensWidthMm,
                frame.bridgeMm,
                frame.templeMm,
                frame.lensHeightMm,
                result.perEyeDecentrationMm,
            ),
        )
    }.trim()

    fun buildCsvReport(profiles: List<OpticalProfileBackup>): String = buildString {
        appendLine(
            "id,display_name,relationship,far_pd_mm,near_pd_mm,od_mono_pd_mm," +
                "os_mono_pd_mm,seg_height_mm,lens_width_mm,bridge_mm,temple_mm,lens_height_mm,notes",
        )
        profiles.forEach { p ->
            val cells = listOf(
                p.id.toString(),
                p.displayName,
                p.relationshipLabel,
                String.format(Locale.US, "%.1f", p.farPdMm),
                String.format(Locale.US, "%.1f", p.nearPdMm),
                String.format(Locale.US, "%.1f", p.odMonoPdMm),
                String.format(Locale.US, "%.1f", p.osMonoPdMm),
                String.format(Locale.US, "%.1f", p.segmentHeightMm),
                String.format(Locale.US, "%.1f", p.lensWidthMm),
                String.format(Locale.US, "%.1f", p.bridgeMm),
                String.format(Locale.US, "%.1f", p.templeMm),
                String.format(Locale.US, "%.1f", p.lensHeightMm),
                p.notes,
            ).joinToString(",") { escapeCsvCell(it) }
            appendLine(cells)
        }
    }

    fun buildJsonBackup(
        profiles: List<OpticalProfileBackup>,
        exportedAtMillis: Long = System.currentTimeMillis(),
    ): String {
        val payload = OpticalVaultBackupPayload(
            schemaVersion = 1,
            exportedAtMillis = exportedAtMillis,
            profiles = profiles.take(MAX_IMPORT_RECORDS),
        )
        return json.encodeToString(payload)
    }

    fun parseJsonBackup(rawBytes: ByteArray): Result<List<OpticalProfileBackup>> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 512 KB limit"))
        }
        return runCatching {
            val payload = json.decodeFromString<OpticalVaultBackupPayload>(rawBytes.decodeToString())
            require(payload.profiles.size <= MAX_IMPORT_RECORDS) {
                "Backup exceeds $MAX_IMPORT_RECORDS profile records"
            }
            payload.profiles.map { profile ->
                profile.copy(
                    displayName = profile.displayName.trim().ifBlank { "Optical Profile" }.take(60),
                    relationshipLabel = profile.relationshipLabel.trim().ifBlank { "Self" }.take(32),
                    farPdMm = profile.farPdMm.coerceIn(45.0, 82.0),
                    nearPdMm = profile.nearPdMm.coerceIn(42.0, 80.0),
                    odMonoPdMm = profile.odMonoPdMm.coerceIn(18.0, 45.0),
                    osMonoPdMm = profile.osMonoPdMm.coerceIn(18.0, 45.0),
                    segmentHeightMm = profile.segmentHeightMm.coerceIn(8.0, 38.0),
                    lensWidthMm = profile.lensWidthMm.coerceIn(38.0, 66.0),
                    bridgeMm = profile.bridgeMm.coerceIn(12.0, 26.0),
                    templeMm = profile.templeMm.coerceIn(115.0, 160.0),
                    lensHeightMm = profile.lensHeightMm.coerceIn(28.0, 54.0),
                    readingDistanceMm = profile.readingDistanceMm.coerceIn(250, 750),
                    notes = profile.notes.take(240),
                )
            }
        }
    }
}
