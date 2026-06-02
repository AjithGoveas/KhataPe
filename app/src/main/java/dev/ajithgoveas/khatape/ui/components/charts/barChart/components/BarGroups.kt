package dev.ajithgoveas.khatape.ui.components.charts.barChart.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters

internal fun DrawScope.drawBarGroups(
    barsParameters: List<BarParameters>,
    upperValue: Double,
    barWidth: Dp,
    xRegionWidth: Dp,
    spaceBetweenBars: Dp,
    maxWidth: Dp,
    height: Dp,
    animatedProgress: Animatable<Float, AnimationVector1D>,
    barCornerRadius: Dp
) {
    val dataSize = barsParameters.firstOrNull()?.data?.size ?: 0

    // Convert everything to Pixels strictly to avoid Density ratio corruption bugs
    val heightPx = height.toPx()
    val barWidthPx = barWidth.toPx()
    val spaceBetweenBarsPx = spaceBetweenBars.toPx()
    val maxWidthPx = maxWidth.toPx()
    val xRegionWidthPx = xRegionWidth.toPx()
    val cornerRadiusPx = barCornerRadius.toPx()

    for (index in 0 until dataSize) {
        val groupStart = index * xRegionWidthPx

        barsParameters.forEachIndexed { barIndex, bar ->
            val data = bar.data.getOrNull(index) ?: 0.0
            val ratio = if (upperValue > 0) (data.toFloat() / upperValue.toFloat()) else 0f

            // 2% top padding to ensure bars never crash into the absolute ceiling
            val maxBarHeightPx = heightPx * 0.98f
            val barLengthPx = maxBarHeightPx * animatedProgress.value * ratio

            val left = (groupStart + (barIndex * (barWidthPx + spaceBetweenBarsPx))).coerceAtMost(maxWidthPx)
            val right = left + barWidthPx
            val top = heightPx - barLengthPx

            // 1. Subtle Background Full-Height Track (Shadcn aesthetic)
            val trackPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = left,
                        top = 0f,
                        right = right,
                        bottom = heightPx,
                        topLeftCornerRadius = CornerRadius(cornerRadiusPx),
                        topRightCornerRadius = CornerRadius(cornerRadiusPx),
                        bottomRightCornerRadius = CornerRadius.Zero,
                        bottomLeftCornerRadius = CornerRadius.Zero
                    )
                )
            }
            drawPath(
                path = trackPath,
                color = Color.Gray.copy(alpha = 0.06f)
            )

            // 2. The Data Pill Bar (Top Rounded, Bottom Anchored)
            if (barLengthPx > 0f) {
                val barPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = left,
                            top = top,
                            right = right,
                            bottom = heightPx,
                            topLeftCornerRadius = CornerRadius(cornerRadiusPx),
                            topRightCornerRadius = CornerRadius(cornerRadiusPx),
                            bottomRightCornerRadius = CornerRadius.Zero,
                            bottomLeftCornerRadius = CornerRadius.Zero
                        )
                    )
                }
                drawPath(
                    path = barPath,
                    color = bar.barColor
                )
            }
        }
    }
}