package com.northfield.optimill.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.optimill.R
import com.northfield.optimill.domain.FrameBoxSpec
import com.northfield.optimill.domain.OpticalMeasurementResult
import com.northfield.optimill.ui.theme.HudAmberDark
import com.northfield.optimill.ui.theme.HudAmberLight
import com.northfield.optimill.ui.theme.OptiMillMetricSmall
import com.northfield.optimill.ui.theme.ReticleAmber
import com.northfield.optimill.ui.theme.ReticleCyan
import com.northfield.optimill.ui.theme.ReticleTeal
import java.util.Locale

@Composable
fun FrameFitOverlayCanvas(
    frameBox: FrameBoxSpec,
    result: OpticalMeasurementResult,
    onLowerRimNormChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val frameInk = MaterialTheme.colorScheme.onSurface
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(surfaceColor)
            .border(1.dp, outlineColor, RoundedCornerShape(18.dp))
            .testTag("canvas_frame_fit")
            .pointerInput(frameBox.lowerRimYNorm) {
                detectDragGestures(
                    onDragStart = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val next = (frameBox.lowerRimYNorm + (dragAmount.y / h))
                            .coerceIn(0.49f, 0.78f)
                        onLowerRimNormChanged(next)
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Scale ANSI frame box proportionally to canvas
            val totalFrameMm = (frameBox.lensWidthMm * 2.0 + frameBox.bridgeMm).toFloat()
            val pxScale = (w * 0.78f) / totalFrameMm.coerceAtLeast(90f)
            val lensW = (frameBox.lensWidthMm.toFloat() * pxScale)
            val bridgeW = (frameBox.bridgeMm.toFloat() * pxScale)
            val lensH = (frameBox.lensHeightMm.toFloat() * pxScale).coerceIn(54f, h * 0.54f)

            val centerX = w * 0.5f
            val leftLensX = centerX - bridgeW / 2f - lensW
            val rightLensX = centerX + bridgeW / 2f

            val rimBottomY = (frameBox.lowerRimYNorm * h).coerceIn(h * 0.52f, h * 0.85f)
            val lensTopY = (rimBottomY - lensH).coerceAtLeast(h * 0.16f)

            // Draw OD & OS ANSI frame boxes
            listOf(leftLensX, rightLensX).forEach { lx ->
                drawRoundRect(
                    color = ReticleCyan.copy(alpha = 0.08f),
                    topLeft = Offset(lx, lensTopY),
                    size = Size(lensW, rimBottomY - lensTopY),
                    cornerRadius = CornerRadius(24f, 24f),
                )
                drawRoundRect(
                    color = frameInk,
                    topLeft = Offset(lx, lensTopY),
                    size = Size(lensW, rimBottomY - lensTopY),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 4f),
                )
            }

            // Bridge saddle
            drawLine(
                color = frameInk,
                start = Offset(leftLensX + lensW, lensTopY + lensH * 0.35f),
                end = Offset(rightLensX, lensTopY + lensH * 0.35f),
                strokeWidth = 5f,
            )

            // Anatomical pupil crosshairs vs geometric box centers
            val pupilY = (lensTopY + (rimBottomY - lensTopY) * 0.42f)
            val halfPdPx = (result.farPdMm.toFloat() * 0.5f) * pxScale
            val odPupilX = centerX - halfPdPx
            val osPupilX = centerX + halfPdPx

            listOf(odPupilX, osPupilX).forEach { px ->
                drawCircle(color = ReticleTeal, radius = 8f, center = Offset(px, pupilY))
                drawLine(
                    color = ReticleTeal,
                    start = Offset(px, pupilY),
                    end = Offset(px, rimBottomY),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                )
            }

            // Draggable lower-rim segment height datum line
            drawLine(
                color = ReticleAmber,
                start = Offset(w * 0.08f, rimBottomY),
                end = Offset(w * 0.92f, rimBottomY),
                strokeWidth = 3f,
            )
            drawCircle(
                color = ReticleAmber,
                radius = 9f,
                center = Offset(w * 0.90f, rimBottomY),
            )
        }

        val hudAmber = if (isSystemInDarkTheme()) HudAmberDark else HudAmberLight
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = String.format(
                    Locale.US,
                    "%s · %.1f mm",
                    stringResource(R.string.hud_seg_height),
                    result.segmentHeightMm,
                ),
                style = OptiMillMetricSmall,
                color = hudAmber,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = String.format(
                    Locale.US,
                    "%.0f□%.0f-%.0f",
                    frameBox.lensWidthMm,
                    frameBox.bridgeMm,
                    frameBox.templeMm,
                ),
                style = OptiMillMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
