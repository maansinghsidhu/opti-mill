package com.northfield.optimill.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.optimill.R
import com.northfield.optimill.domain.ActiveEyeTarget
import com.northfield.optimill.domain.OpticalMeasurementResult
import com.northfield.optimill.domain.PupilCoordinates
import com.northfield.optimill.ui.theme.OptiMillMetricSmall
import com.northfield.optimill.ui.theme.ReticleAmber
import com.northfield.optimill.ui.theme.ReticleCyan
import com.northfield.optimill.ui.theme.ReticleTeal
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun DualEyeLoupeCanvas(
    pupils: PupilCoordinates,
    result: OpticalMeasurementResult,
    activeTarget: ActiveEyeTarget,
    importedPhoto: ImageBitmap?,
    onSelectTarget: (ActiveEyeTarget) -> Unit,
    onDragDelta: (ActiveEyeTarget, Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val irisRingColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
    val outerRimColor = MaterialTheme.colorScheme.outlineVariant
    val haptics = LocalHapticFeedback.current
    var dragTarget by remember(activeTarget) { mutableStateOf(activeTarget) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(surfaceColor)
            .border(1.dp, outerRimColor, RoundedCornerShape(18.dp))
            .testTag("canvas_dual_loupe")
            .pointerInput(activeTarget) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        dragTarget = when {
                            offset.x < w * 0.42f -> ActiveEyeTarget.OD_RIGHT
                            offset.x > w * 0.58f -> ActiveEyeTarget.OS_LEFT
                            else -> ActiveEyeTarget.BRIDGE
                        }
                        onSelectTarget(dragTarget)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        // 6x loupe precision scaling so slow finger drags map cleanly to 0.1 mm steps
                        onDragDelta(dragTarget, (dragAmount.x / w) * 0.25f, (dragAmount.y / h) * 0.25f)
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val loupeRadius = min(w * 0.21f, h * 0.36f)
            val odCenter = Offset(w * 0.26f, h * 0.53f)
            val osCenter = Offset(w * 0.74f, h * 0.53f)

            drawLoupeScope(
                center = odCenter,
                radius = loupeRadius,
                isActive = activeTarget == ActiveEyeTarget.OD_RIGHT,
                accent = ReticleCyan,
                irisColor = irisRingColor,
                offsetNormX = pupils.odXNorm - 0.37f,
                offsetNormY = pupils.odYNorm - 0.44f,
                photo = importedPhoto,
            )

            drawLoupeScope(
                center = osCenter,
                radius = loupeRadius,
                isActive = activeTarget == ActiveEyeTarget.OS_LEFT,
                accent = ReticleTeal,
                irisColor = irisRingColor,
                offsetNormX = pupils.osXNorm - 0.63f,
                offsetNormY = pupils.osYNorm - 0.44f,
                photo = importedPhoto,
            )

            // Nasal bridge centerline & binocular PD span connector
            val bridgeX = w * 0.5f + ((pupils.bridgeCenterNorm - 0.5f) * w * 0.3f)
            val bridgeColor = if (activeTarget == ActiveEyeTarget.BRIDGE) ReticleAmber else outerRimColor
            drawLine(
                color = bridgeColor,
                start = Offset(bridgeX, h * 0.18f),
                end = Offset(bridgeX, h * 0.90f),
                strokeWidth = if (activeTarget == ActiveEyeTarget.BRIDGE) 4f else 2f,
            )
            drawLine(
                color = ReticleCyan.copy(alpha = 0.7f),
                start = Offset(odCenter.x, odCenter.y),
                end = Offset(osCenter.x, osCenter.y),
                strokeWidth = 2f,
            )
        }

        // Top-left OD label
        LoupeBadge(
            text = String.format(Locale.US, "OD 6x · %.1f mm", result.odMonoPdMm),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
        )

        // Top-right OS label
        LoupeBadge(
            text = String.format(Locale.US, "OS 6x · %.1f mm", result.osMonoPdMm),
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
        )

        // Bottom-center Bridge & Far PD pill
        LoupeBadge(
            text = String.format(
                Locale.US,
                "%s · %.1f mm",
                stringResource(R.string.hud_far_pd),
                result.farPdMm,
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp),
        )
    }
}

@Composable
private fun LoupeBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = OptiMillMetricSmall,
            color = color,
        )
    }
}

private fun DrawScope.drawLoupeScope(
    center: Offset,
    radius: Float,
    isActive: Boolean,
    accent: Color,
    irisColor: Color,
    offsetNormX: Float,
    offsetNormY: Float,
    photo: ImageBitmap?,
) {
    val clipCircle = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                center.x - radius,
                center.y - radius,
                center.x + radius,
                center.y + radius,
            ),
        )
    }

    clipPath(clipCircle) {
        if (photo != null) {
            val zoomedSize = (radius * 4.2f).toInt().coerceAtLeast(64)
            drawImage(
                image = photo,
                dstOffset = IntOffset(
                    (center.x - zoomedSize / 2f - offsetNormX * 180f).toInt(),
                    (center.y - zoomedSize / 2f - offsetNormY * 180f).toInt(),
                ),
                dstSize = IntSize(zoomedSize, zoomedSize),
            )
            drawRect(color = Color.Black.copy(alpha = 0.16f))
        } else {
            val irisCenter = Offset(
                center.x + offsetNormX * radius * 2.2f,
                center.y + offsetNormY * radius * 2.2f,
            )
            // Simulated 6x magnified iris & corneal reflex
            drawCircle(
                color = irisColor,
                radius = radius * 0.56f,
                center = irisCenter,
                style = Stroke(width = 3f),
            )
            drawCircle(
                color = Color(0xFF0B1726).copy(alpha = 0.72f),
                radius = radius * 0.24f,
                center = irisCenter,
            )
            // Purkinje corneal glint
            drawCircle(
                color = Color.White,
                radius = 4.5f,
                center = Offset(irisCenter.x - 5f, irisCenter.y - 5f),
            )
        }

        // Sub-millimeter crosshair lines
        drawLine(
            color = accent.copy(alpha = 0.85f),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = 2f,
        )
        drawLine(
            color = accent.copy(alpha = 0.85f),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
            strokeWidth = 2f,
        )

        // 0.5 mm vernier tick ring around perimeter
        for (deg in 0 until 360 step 15) {
            val rad = Math.toRadians(deg.toDouble())
            val innerR = if (deg % 45 == 0) radius * 0.82f else radius * 0.90f
            drawLine(
                color = accent.copy(alpha = 0.65f),
                start = Offset(
                    center.x + (cos(rad) * innerR).toFloat(),
                    center.y + (sin(rad) * innerR).toFloat(),
                ),
                end = Offset(
                    center.x + (cos(rad) * radius).toFloat(),
                    center.y + (sin(rad) * radius).toFloat(),
                ),
                strokeWidth = if (deg % 45 == 0) 2.5f else 1.2f,
            )
        }
    }

    drawCircle(
        color = if (isActive) accent else accent.copy(alpha = 0.45f),
        radius = radius,
        center = center,
        style = Stroke(width = if (isActive) 5f else 2.5f),
    )
}
