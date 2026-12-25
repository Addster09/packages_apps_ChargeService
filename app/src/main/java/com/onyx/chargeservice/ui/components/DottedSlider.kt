package com.onyx.chargeservice.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun DottedSlider(
    value: Float,
    minValue: Float,
    maxValue: Float,
    step: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val span = (maxValue - minValue).coerceAtLeast(0.1f)
    val fraction = ((value - minValue) / span).coerceIn(0f, 1f)

    fun updateFromX(x: Float, width: Float) {
        if (!enabled || width <= 0f) return
        val raw = minValue + (x / width).coerceIn(0f, 1f) * span
        val stepped = (raw / step).roundToInt() * step
        currentOnChange(stepped.coerceIn(minValue, maxValue))
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .pointerInput(enabled, minValue, maxValue, step) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    updateFromX(offset.x, size.width.toFloat())
                    currentOnFinished()
                }
            }
            .pointerInput(enabled, minValue, maxValue, step) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragEnd = { currentOnFinished() },
                    onDragCancel = { currentOnFinished() },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        updateFromX(change.position.x, size.width.toFloat())
                    },
                )
            },
    ) {
        val centerY = size.height / 2f
        val trackHeight = 20.dp.toPx()
        val trackTop = centerY - trackHeight / 2f
        val thumbWidth = 4.dp.toPx()
        val thumbHeight = 40.dp.toPx()
        val gap = 6.dp.toPx()
        val dotRadius = 2.dp.toPx()

        val thumbCenterX = (fraction * size.width).coerceIn(thumbWidth, size.width - thumbWidth)
        val activeRight = (thumbCenterX - thumbWidth / 2f - gap).coerceAtLeast(0f)
        val inactiveLeft = (thumbCenterX + thumbWidth / 2f + gap).coerceAtMost(size.width)

        val activeTrackColor = if (enabled) cs.primary else cs.surfaceContainerHighest
        val activeDotColor = if (enabled) cs.onPrimary.copy(alpha = 0.5f) else cs.onSurfaceVariant.copy(alpha = 0.25f)
        val inactiveTrackColor = cs.surfaceContainerHighest
        val inactiveDotColor = cs.onSurfaceVariant.copy(alpha = if (enabled) 0.6f else 0.28f)
        val thumbColor = if (enabled) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.55f)

        if (activeRight > 4.dp.toPx()) {
            drawRoundRect(
                color = activeTrackColor,
                topLeft = Offset(0f, trackTop),
                size = Size(activeRight, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
            )
        }

        val inactiveWidth = size.width - inactiveLeft
        if (inactiveWidth > 4.dp.toPx()) {
            drawRoundRect(
                color = inactiveTrackColor,
                topLeft = Offset(inactiveLeft, trackTop),
                size = Size(inactiveWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
            )
        }

        val dotCount = 24
        val dotStart = 12.dp.toPx()
        val dotEnd = size.width - 12.dp.toPx()
        val dotSpan = (dotEnd - dotStart).coerceAtLeast(1f)
        for (i in 0..dotCount) {
            val dx = dotStart + (i.toFloat() / dotCount) * dotSpan
            when {
                dx < activeRight - dotRadius * 2f -> {
                    drawCircle(color = activeDotColor, radius = dotRadius, center = Offset(dx, centerY))
                }
                dx > inactiveLeft + dotRadius * 2f -> {
                    drawCircle(color = inactiveDotColor, radius = dotRadius, center = Offset(dx, centerY))
                }
            }
        }

        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(thumbCenterX - thumbWidth / 2f, centerY - thumbHeight / 2f),
            size = Size(thumbWidth, thumbHeight),
            cornerRadius = CornerRadius(thumbWidth / 2f, thumbWidth / 2f),
        )
    }
}
