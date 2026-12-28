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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.optimill.R
import com.northfield.optimill.domain.CalibrationState
import com.northfield.optimill.ui.theme.OptiMillMetricSmall
import com.northfield.optimill.ui.theme.ReticleCyan
import com.northfield.optimill.ui.theme.ReticleTeal
import java.util.Locale
import kotlin.math.abs

@Composable
fun CardLockCalibrationCanvas(
    calibration: CalibrationState,
    pxPerMm: Double,
    importedPhoto: ImageBitmap?,
    onCardBoundsChanged: (leftNorm: Float, rightNorm: Float, widthPx: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val inkColor = MaterialTheme.colorScheme.onSurface
    val cardAccent = ReticleCyan
    val lockTeal = ReticleTeal
    val haptics = LocalHapticFeedback.current

    var dragTarget by remember { mutableStateOf(0) } // -1 left, +1 right, 0 none
    var canvasWidth by remember { mutableStateOf(calibration.canvasWidthPx) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(surfaceColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .testTag("canvas_card_lock")
            .onSizeChanged { size ->
                if (size.width > 0) {
                    canvasWidth = size.width.toFloat()
                    onCardBoundsChanged(
                        calibration.cardLeftNorm,
                        calibration.cardRightNorm,
                        canvasWidth,
                    )
                }
            }
            .pointerInput(calibration.cardLeftNorm, calibration.cardRightNorm, canvasWidth) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val leftPx = calibration.cardLeftNorm * w
                        val rightPx = calibration.cardRightNorm * w
                        dragTarget = if (abs(offset.x - leftPx) <= abs(offset.x - rightPx)) -1 else 1
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val deltaNorm = dragAmount.x / w
                        if (dragTarget < 0) {
                            val nextLeft = (calibration.cardLeftNorm + deltaNorm)
                                .coerceIn(0.05f, calibration.cardRightNorm - 0.14f)
                            onCardBoundsChanged(nextLeft, calibration.cardRightNorm, w)
                        } else if (dragTarget > 0) {
                            val nextRight = (calibration.cardRightNorm + deltaNorm)
                                .coerceIn(calibration.cardLeftNorm + 0.14f, 0.95f)
                            onCardBoundsChanged(calibration.cardLeftNorm, nextRight, w)
                        }
                    },
                    onDragEnd = { dragTarget = 0 },
                    onDragCancel = { dragTarget = 0 },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (importedPhoto != null) {
                drawImage(
                    image = importedPhoto,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(w.toInt(), h.toInt()),
                )
                drawRect(color = Color.Black.copy(alpha = 0.22f))
            } else {
                // Precision millimeter grid background
                val step = w / 16f
                var x = step
                while (x < w) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    x += step
                }
                var y = step
                while (y < h) {
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    y += step
                }
                // Subtle calibration head silhouette for instant visual clarity
                drawCircle(
                    color = inkColor.copy(alpha = 0.08f),
                    radius = h * 0.36f,
                    center = Offset(w * 0.5f, h * 0.40f),
                    style = Stroke(width = 2.5f),
                )
                drawCircle(
                    color = cardAccent.copy(alpha = 0.35f),
                    radius = 12f,
                    center = Offset(w * 0.37f, h * 0.36f),
                    style = Stroke(width = 2f),
                )
                drawCircle(
                    color = cardAccent.copy(alpha = 0.35f),
                    radius = 12f,
                    center = Offset(w * 0.63f, h * 0.36f),
                    style = Stroke(width = 2f),
                )
            }

            // Card-Width Perspective Lock frame
            val leftX = calibration.cardLeftNorm * w
            val rightX = calibration.cardRightNorm * w
            val spanW = (rightX - leftX).coerceAtLeast(32f)
            val cardTop = h * 0.54f
            val cardHeight = (spanW * 0.6306f).coerceIn(48f, h * 0.38f)

            drawRoundRect(
                color = cardAccent.copy(alpha = 0.14f),
                topLeft = Offset(leftX, cardTop),
                size = Size(spanW, cardHeight),
                cornerRadius = CornerRadius(14f, 14f),
            )
            drawRoundRect(
                color = cardAccent,
                topLeft = Offset(leftX, cardTop),
                size = Size(spanW, cardHeight),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                ),
            )

            // Tilt horizon indicator across the ID-1 card
            val tiltOffsetY = (calibration.tiltDegrees / 15f) * 14f
            drawLine(
                color = lockTeal,
                start = Offset(leftX, cardTop + cardHeight * 0.5f - tiltOffsetY),
                end = Offset(rightX, cardTop + cardHeight * 0.5f + tiltOffsetY),
                strokeWidth = 2.5f,
            )

            // Left & Right Magnetic Edge Handles
            listOf(leftX, rightX).forEach { edgeX ->
                drawLine(
                    color = lockTeal,
                    start = Offset(edgeX, cardTop - 18f),
                    end = Offset(edgeX, cardTop + cardHeight + 18f),
                    strokeWidth = 4f,
                )
                drawCircle(
                    color = lockTeal,
                    radius = 12f,
                    center = Offset(edgeX, cardTop + cardHeight * 0.5f),
                )
                drawCircle(
                    color = Color.White,
                    radius = 5f,
                    center = Offset(edgeX, cardTop + cardHeight * 0.5f),
                )
            }
        }

        // Clinical HUD pill at top-left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = String.format(
                    Locale.US,
                    "%s · %.1f px/mm",
                    stringResource(R.string.hud_card_lock),
                    pxPerMm,
                ),
                style = OptiMillMetricSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
