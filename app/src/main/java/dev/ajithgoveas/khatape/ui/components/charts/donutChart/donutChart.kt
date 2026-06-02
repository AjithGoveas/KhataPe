package dev.ajithgoveas.khatape.ui.components.charts.donutChart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.component.PieChartDescriptionComposable
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.model.PieChartData
import dev.ajithgoveas.khatape.ui.components.charts.utils.ChartDefaultValues
import dev.ajithgoveas.khatape.ui.components.charts.utils.checkIfDataIsNegative

@Composable
fun DonutChart(
    modifier: Modifier = Modifier,
    pieChartData: List<PieChartData>,
    animation: AnimationSpec<Float> = TweenSpec(durationMillis = 1500),
    descriptionStyle: TextStyle = TextStyle.Default,
    textRatioStyle: TextStyle = TextStyle.Default.copy(fontSize = 12.sp),
    ratioLineColor: Color = Color.Gray, // We will use this for the background track color
    legendPosition: LegendPosition = ChartDefaultValues.legendPosition,
    centerContent: @Composable () -> Unit = {}
) {
    val totalSum = remember(pieChartData) { pieChartData.sumOf { it.data }.toFloat() }
    checkIfDataIsNegative(data = pieChartData.map { it.data })

    val transitionProgress = remember(pieChartData) { Animatable(initialValue = 0F) }

    LaunchedEffect(pieChartData) {
        transitionProgress.animateTo(1F, animationSpec = animation)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (legendPosition) {
            LegendPosition.TOP -> {
                PieChartDescriptionComposable(
                    pieChartData = pieChartData,
                    descriptionStyle = descriptionStyle,
                    modifier = Modifier.fillMaxWidth()
                )
                DrawPremiumDonutChart(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp),
                    pieChartData = pieChartData,
                    totalSum = totalSum,
                    transitionProgress = transitionProgress.value,
                    trackColor = ratioLineColor,
                    centerContent = centerContent
                )
            }

            LegendPosition.BOTTOM -> {
                DrawPremiumDonutChart(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp),
                    pieChartData = pieChartData,
                    totalSum = totalSum,
                    transitionProgress = transitionProgress.value,
                    trackColor = ratioLineColor,
                    centerContent = centerContent
                )
                PieChartDescriptionComposable(
                    pieChartData = pieChartData,
                    descriptionStyle = descriptionStyle,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LegendPosition.DISAPPEAR -> {
                DrawPremiumDonutChart(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp),
                    pieChartData = pieChartData,
                    totalSum = totalSum,
                    transitionProgress = transitionProgress.value,
                    trackColor = ratioLineColor,
                    centerContent = centerContent
                )
            }
        }
    }
}

@Composable
private fun DrawPremiumDonutChart(
    modifier: Modifier = Modifier,
    pieChartData: List<PieChartData>,
    totalSum: Float,
    transitionProgress: Float,
    trackColor: Color,
    centerContent: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Overlay the Canvas to draw the minimalist ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            // Give the chart a slight inset so thick strokes don't clip the canvas bounds
            val diameter = minOf(canvasWidth, canvasHeight) * 0.85f
            val radius = diameter / 2f

            // Thick, premium arc width (14% of the diameter looks fantastic)
            val arcWidth = diameter * 0.14f

            // 1. Draw Subtle Background Track (Anchors the UI)
            drawCircle(
                color = trackColor.copy(alpha = 0.15f),
                radius = radius,
                center = center,
                style = Stroke(width = arcWidth)
            )

            // 2. Draw Foreground Data Arcs
            var startAngle = -90f // Start precisely at 12 o'clock
            val gapAngle =
                if (pieChartData.size > 1) 5f else 0f // Create a breathing gap between slices

            pieChartData.forEach { slice ->
                // Calculate raw sweep based on data
                val sweepAngle = if (totalSum > 0) (slice.data.toFloat() / totalSum) * 360f else 0f
                val animatedSweep = sweepAngle * transitionProgress

                if (animatedSweep > 0) {
                    // Reduce the effective sweep to create the gap, but don't let it invert
                    val effectiveSweep =
                        if (animatedSweep > gapAngle) animatedSweep - gapAngle else animatedSweep

                    drawArc(
                        color = slice.color,
                        // Offset the start angle by half the gap to perfectly center the spacing
                        startAngle = startAngle + (gapAngle / 2f),
                        sweepAngle = effectiveSweep,
                        useCenter = false,
                        style = Stroke(
                            width = arcWidth,
                            cap = StrokeCap.Round
                        ), // Pillow-rounded caps
                        size = Size(diameter, diameter),
                        topLeft = Offset(center.x - radius, center.y - radius)
                    )
                }
                // Advance the angle marker by the FULL mathematical sweep (including gap territory)
                startAngle += sweepAngle
            }
        }

        // Stack the center content exactly in the middle negative space
        centerContent()
    }
}