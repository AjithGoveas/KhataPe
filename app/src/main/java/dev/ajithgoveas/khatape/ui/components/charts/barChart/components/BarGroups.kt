package dev.ajithgoveas.khatape.ui.components.charts.barChart.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.*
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

    // Draw background tracks and bars per X-axis interval
    for (index in 0 until dataSize) {
        val groupStart = index * xRegionWidth

        barsParameters.forEachIndexed { barIndex, bar ->
            val data = bar.data.getOrNull(index) ?: 0.0
            val ratio = (data.toFloat()) / (upperValue.toFloat())
            val barLength = ((height / 1.02.toFloat().dp).toDp() * animatedProgress.value) * ratio

            val left = (groupStart + (barIndex * (barWidth + spaceBetweenBars))).coerceAtMost(maxWidth).toPx()
            val top = height.value - barLength.toPx()
            val right = left + barWidth.toPx()
            val bottom = height.value
            val cornerRadiusPx = barCornerRadius.toPx()

            // 1. Optional Subtle Background Track (Hover State style)
            // Using a very faint gray matching Material M3 surface variants.
            val trackPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = left,
                        top = 0f,
                        right = right,
                        bottom = bottom,
                        topLeftCornerRadius = CornerRadius(cornerRadiusPx),
                        topRightCornerRadius = CornerRadius(cornerRadiusPx),
                        bottomRightCornerRadius = CornerRadius.Zero,
                        bottomLeftCornerRadius = CornerRadius.Zero
                    )
                )
            }
            drawPath(
                path = trackPath,
                color = Color.Gray.copy(alpha = 0.05f) // Subtle background track
            )

            // 2. The actual Pill Bar
            val barPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = left,
                        top = top,
                        right = right,
                        bottom = bottom,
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