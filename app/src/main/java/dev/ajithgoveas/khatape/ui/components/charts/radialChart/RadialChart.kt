package dev.ajithgoveas.khatape.ui.components.charts.radialChart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Data model for a single track in the RadialChart.
 */
data class RadialChartData(
    val label: String,
    val value: Float,
    val maxValue: Float = 100f,
    val color: Color
)

/**
 * A Shadcn-style premium Radial Chart that draws smooth, concentric partial rings 
 * over a muted background track.
 * 
 * @param modifier The layout configuration for this chart.
 * @param data A list of [RadialChartData] objects representing each concentric ring.
 *             Index 0 is the outermost ring.
 * @param animation The transition spec for the sweeping animation on load.
 * @param trackAlpha The opacity of the full 360-degree background track for each ring.
 */
@Composable
fun RadialChart(
    modifier: Modifier = Modifier,
    data: List<RadialChartData>,
    animation: AnimationSpec<Float> = TweenSpec(durationMillis = 1500),
    trackAlpha: Float = 0.15f
) {
    val transitionProgress = remember(data) { Animatable(initialValue = 0F) }

    LaunchedEffect(data) {
        transitionProgress.animateTo(1F, animationSpec = animation)
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = size.minDimension
            val center = Offset(size.width / 2, size.height / 2)
            
            // Calculate spacing based on number of items to ensure it fits perfectly
            val strokeWidth = (canvasSize / (data.size * 2.5f)).coerceAtMost(36.dp.toPx())
            val gap = strokeWidth * 0.4f
            
            // Start from the outer edge
            val maxRadius = (canvasSize / 2) - (strokeWidth / 2)

            data.forEachIndexed { index, item ->
                val currentRadius = maxRadius - (index * (strokeWidth + gap))
                
                // Prevent crashing/negative radii if too many items are passed
                if (currentRadius <= 0) return@forEachIndexed

                val rectSize = Size(currentRadius * 2, currentRadius * 2)
                val topLeft = Offset(center.x - currentRadius, center.y - currentRadius)
                
                // 1. Draw the subtle background track (360 degrees)
                drawArc(
                    color = item.color.copy(alpha = trackAlpha),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth),
                    size = rectSize,
                    topLeft = topLeft
                )
                
                // 2. Draw the vibrant foreground arc representing the data
                // Clamp the sweep angle to 360 so it doesn't overlap itself indefinitely
                val targetSweep = (360f * (item.value / item.maxValue)).coerceAtMost(360f)
                val animatedSweep = targetSweep * transitionProgress.value
                
                drawArc(
                    color = item.color,
                    startAngle = -90f, // Start from top (12 o'clock)
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    size = rectSize,
                    topLeft = topLeft
                )
            }
        }
    }
}
