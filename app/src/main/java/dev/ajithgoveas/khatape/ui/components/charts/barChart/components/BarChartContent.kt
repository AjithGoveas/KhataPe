package dev.ajithgoveas.khatape.ui.components.charts.barChart.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.xAxisDrawing
import dev.ajithgoveas.khatape.ui.components.charts.utils.ChartDefaultValues.SPECIAL_CHART
import dev.ajithgoveas.khatape.ui.components.charts.utils.checkIfDataValid
import dev.ajithgoveas.khatape.ui.components.charts.utils.formatToThousandsMillionsBillions
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.baseChartContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalTextApi::class)
@Composable
internal fun BarChartContent(
    barsParameters: List<BarParameters>,
    gridColor: Color,
    xAxisData: List<String>,
    isShowGrid: Boolean,
    animateChart: Boolean,
    showGridWithSpacer: Boolean,
    yAxisStyle: TextStyle,
    xAxisStyle: TextStyle,
    backgroundLineWidth: Float,
    yAxisRange: Int,
    showXAxis: Boolean,
    showYAxis: Boolean,
    barWidth: Dp,
    spaceBetweenBars: Dp,
    spaceBetweenGroups: Dp,
    modifier: Modifier = Modifier,
    barCornerRadius: Dp
) {
    val textMeasure = rememberTextMeasurer()
    val density = LocalDensity.current

    val animatedProgress = remember(barsParameters) {
        if (animateChart) Animatable(0f) else Animatable(1f)
    }

    var upperValue by rememberSaveable { mutableDoubleStateOf(barsParameters.getUpperValue()) }
    var lowerValue by rememberSaveable { mutableDoubleStateOf(barsParameters.getLowerValue()) }

    var boxWidth by remember { mutableStateOf(0.dp) }
    var boxHeight by remember { mutableStateOf(0.dp) }
    var yTextWidth by remember { mutableStateOf(0.dp) }

    checkIfDataValid(xAxisData = xAxisData, barParameters = barsParameters)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned {
                boxWidth = with(density) { it.size.width.toDp() }
                boxHeight = with(density) { it.size.height.toDp() }
            }
    ) {
        // Core Dimensional State Definitions
        val spacingY = boxHeight / 10
        val groupWidth = (barWidth * barsParameters.size) + (spaceBetweenBars * (barsParameters.size - 1).coerceAtLeast(0))
        val xRegionWidth = groupWidth + spaceBetweenGroups
        val maxWidth = (xRegionWidth * xAxisData.size) - spaceBetweenGroups
        val chartDrawingHeight = boxHeight - spacingY + 10.dp

        // Bottom Layer: Fixed Container (Y-Axis & Grid Background)
        Canvas(modifier = Modifier.fillMaxSize()) {
            baseChartContainer(
                xAxisData = xAxisData,
                textMeasure = textMeasure,
                upperValue = upperValue.toFloat(),
                lowerValue = lowerValue.toFloat(),
                isShowGrid = isShowGrid,
                backgroundLineWidth = backgroundLineWidth,
                gridColor = gridColor,
                showGridWithSpacer = showGridWithSpacer,
                spacingY = spacingY,
                yAxisStyle = yAxisStyle,
                xAxisStyle = xAxisStyle,
                yAxisRange = yAxisRange,
                showXAxis = showXAxis,
                showYAxis = showYAxis,
                isFromBarChart = true,
                xRegionWidth = xRegionWidth
            )
        }

        // Top Layer: Scrollable Dynamic Content (Bars & X-Axis)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = yTextWidth + (yTextWidth / 2))
                .horizontalScroll(rememberScrollState())
        ) {
            Canvas(
                Modifier
                    .width(maxWidth)
                    .fillMaxHeight()
            ) {
                // Dynamically offset padding required by the Y-Axis Labels
                yTextWidth = with(density) {
                    textMeasure.measure(
                        text = AnnotatedString(upperValue.toFloat().formatToThousandsMillionsBillions())
                    ).size.width.toDp()
                }

                drawBarGroups(
                    barsParameters = barsParameters,
                    upperValue = upperValue,
                    barWidth = barWidth,
                    xRegionWidth = xRegionWidth,
                    spaceBetweenBars = spaceBetweenBars,
                    maxWidth = maxWidth,
                    height = chartDrawingHeight,
                    animatedProgress = animatedProgress,
                    barCornerRadius = barCornerRadius
                )

                xAxisDrawing(
                    xAxisData = xAxisData,
                    textMeasure = textMeasure,
                    xAxisStyle = xAxisStyle,
                    specialChart = SPECIAL_CHART,
                    xRegionWidth = xRegionWidth,
                    xRegionWidthWithoutSpacing = groupWidth,
                    height = chartDrawingHeight,
                )
            }
        }
    }

    LaunchedEffect(barsParameters, animateChart) {
        if (animateChart) {
            collectToSnapShotFlow(barsParameters) {
                upperValue = it.getUpperValue()
                lowerValue = it.getLowerValue()
            }
            delay(150)
            animatedProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
            )
        }
    }
}

private fun List<BarParameters>.getUpperValue(): Double {
    return this.flatMap { item -> item.data }.maxOrNull()?.plus(1.0) ?: 0.0
}

private fun List<BarParameters>.getLowerValue(): Double {
    return this.flatMap { item -> item.data }.minOrNull() ?: 0.0
}

private fun CoroutineScope.collectToSnapShotFlow(
    linesParameters: List<BarParameters>, makeUpdateData: (List<BarParameters>) -> Unit
) {
    this.launch {
        snapshotFlow { linesParameters }.collect { makeUpdateData(it) }
    }
}