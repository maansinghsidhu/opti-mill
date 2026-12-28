package com.northfield.optimill.data.remote

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.optimill.domain.OpticalGeometryEngine
import com.northfield.optimill.domain.PrescriptionRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class GeminiRxScannerRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val rxSchema = Schema.obj(
        properties = mapOf(
            "sphereOd" to Schema.string(description = "Right eye sphere power, e.g. -1.75"),
            "cylinderOd" to Schema.string(description = "Right eye cylinder power, e.g. -0.50"),
            "axisOd" to Schema.integer(description = "Right eye axis 1..180"),
            "sphereOs" to Schema.string(description = "Left eye sphere power, e.g. -1.50"),
            "cylinderOs" to Schema.string(description = "Left eye cylinder power, e.g. -0.25"),
            "axisOs" to Schema.integer(description = "Left eye axis 1..180"),
            "addPower" to Schema.string(description = "Reading add power, e.g. +1.50"),
            "frameCode" to Schema.string(description = "ANSI frame stamp A-DBL-Temple, e.g. 52-18-140"),
            "parsedPdMm" to Schema.double(description = "Pupillary distance in mm"),
            "notes" to Schema.string(description = "Concise optometrist notes"),
        ),
        optionalProperties = listOf(
            "cylinderOd",
            "axisOd",
            "cylinderOs",
            "axisOs",
            "addPower",
            "parsedPdMm",
            "notes",
        ),
    )

    suspend fun parseRxOrFrame(
        rawNotes: String,
        bitmap: Bitmap? = null,
    ): PrescriptionRecord = withContext(Dispatchers.IO) {
        val fallbackInput = rawNotes.ifBlank {
            "OD -2.00 -0.50 x088 OS -1.75 -0.25 x094 ADD +1.50 PD 63.5 Frame 52-18-140"
        }
        if (!FirebaseAvailability.isConfigured(context)) {
            return@withContext OpticalGeometryEngine.parseRxTextFallback(
                rawText = fallbackInput,
                sourceLabel = "Offline Rx Parser",
            )
        }

        val liveResult = runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = rxSchema
                    temperature = 0.1f
                },
            )
            val promptText = buildString {
                append(
                    "Extract optical prescription parameters (OD/OS sphere, cylinder, axis, ADD, PD) " +
                        "and frame-arm size markings (A-DBL-Temple such as 52-18-140). ",
                )
                if (rawNotes.isNotBlank()) {
                    append("User notes/OCR snippet: ").append(rawNotes.take(600))
                }
            }
            val response = if (bitmap != null) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(promptText)
                    },
                )
            } else {
                model.generateContent(promptText)
            }
            val text = response.text ?: error("Empty Gemini response")
            val parsed = json.decodeFromString<PrescriptionRecord>(text)
            parsed.copy(
                axisOd = parsed.axisOd?.coerceIn(1, 180),
                axisOs = parsed.axisOs?.coerceIn(1, 180),
                parsedPdMm = parsed.parsedPdMm?.coerceIn(45.0, 82.0),
                frameCode = OpticalGeometryEngine.parseFrameCode(parsed.frameCode)?.presetLabel
                    ?: parsed.frameCode.ifBlank { "52-18-140" },
                sourceLabel = "Gemini 2.5 Flash",
            )
        }

        liveResult.getOrElse {
            OpticalGeometryEngine.parseRxTextFallback(
                rawText = fallbackInput,
                sourceLabel = "Offline Rx Fallback",
            )
        }
    }
}
