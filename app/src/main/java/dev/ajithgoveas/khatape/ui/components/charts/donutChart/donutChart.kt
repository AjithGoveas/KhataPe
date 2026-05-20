package dev.ajithgoveas.khatape.ui.components.charts.donutChart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.component.PieChartDescriptionComposable
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.component.drawPedigreeChart
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.model.ChartTypes
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.model.PieChartData
import dev.ajithgoveas.khatape.ui.components.charts.utils.ChartDefaultValues
import dev.ajithgoveas.khatape.ui.components.charts.utils.checkIfDataIsNegative
import kotlin.math.min

@Composable
fun DonutChart(
    modifier: Modifier = Modifier,
    pieChartData: List<PieChartData>,
    animation: AnimationSpec<Float> = TweenSpec(durationMillis = 1500),
    descriptionStyle: TextStyle = TextStyle.Default,
    textRatioStyle: TextStyle = TextStyle.Default.copy(fontSize = 12.sp),
    ratioLineColor: Color = Color.Gray,
    legendPosition: LegendPosition = ChartDefaultValues.legendPosition,
    centerContent: @Composable () -> Unit = {}
) {
    var totalSum = 0.0f
    val pieValueWithRatio = mutableListOf<Float>()
    pieChartData.forEach {
        totalSum += it.data.toFloat()
    }
    pieChartData.forEachIndexed { index, part ->
        pieValueWithRatio.add(index, 360 * part.data.toFloat() / totalSum)
    }

    val textMeasure = rememberTextMeasurer()
    checkIfDataIsNegative(data = pieChartData.map { it.data })
    val transitionProgress = remember(pieValueWithRatio) { Animatable(initialValue = 0F) }

    LaunchedEffect(pieChartData) {
        transitionProgress.animateTo(1F, animationSpec = animation)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        when (legendPosition) {
            LegendPosition.TOP -> {
                PieChartDescriptionComposable(
                    pieChartData = pieChartData,
                    descriptionStyle = descriptionStyle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.5f)
                )
                DrawDonutChart(
                    modifier = Modifier.weight(1.5f),
                    textMeasure = textMeasure,
                    pieChartData = pieChartData,
                    textRatioStyle = textRatioStyle,
                    ratioLineColor = ratioLineColor,
                    pieValueWithRatio = pieValueWithRatio,
                    totalSum = totalSum,
                    transitionProgress = transitionProgress,
                    centerContent = centerContent
                )
            }

            LegendPosition.BOTTOM -> {
                DrawDonutChart(
                    modifier = Modifier.weight(1.5f),
                    textMeasure = textMeasure,
                    pieChartData = pieChartData,
                    textRatioStyle = textRatioStyle,
                    ratioLineColor = ratioLineColor,
                    pieValueWithRatio = pieValueWithRatio,
                    totalSum = totalSum,
                    transitionProgress = transitionProgress,
                    centerContent = centerContent
                )
                PieChartDescriptionComposable(
                    pieChartData = pieChartData,
                    descriptionStyle = descriptionStyle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.5f)
                )
            }

            LegendPosition.DISAPPEAR -> {
                DrawDonutChart(
                    modifier = Modifier.weight(1.5f),
                    textMeasure = textMeasure,
                    pieChartData = pieChartData,
                    textRatioStyle = textRatioStyle,
                    ratioLineColor = ratioLineColor,
                    pieValueWithRatio = pieValueWithRatio,
                    totalSum = totalSum,
                    transitionProgress = transitionProgress,
                    centerContent = centerContent
                )
            }
        }
    }
}

@Composable
private fun DrawDonutChart(
    modifier: Modifier = Modifier,
    textMeasure: TextMeasurer,
    pieChartData: List<PieChartData>,
    textRatioStyle: TextStyle = TextStyle.Default.copy(fontSize = 12.sp),
    ratioLineColor: Color = Color.Gray,
    pieValueWithRatio: MutableList<Float>,
    totalSum: Float,
    transitionProgress: Animatable<Float, AnimationVector1D>,
    centerContent: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Overlay the Canvas in the background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val minValue = min(canvasWidth, canvasHeight).coerceAtMost(canvasHeight / 2)
                        .coerceAtMost(canvasWidth / 2)
                    
                    // Arc thickness adjusted for Shadcn aesthetic
                    val arcWidth = (size.minDimension.dp.toPx() * 0.15f).coerceAtMost(minValue / 3.5f)

                    drawPedigreeChart(
                        pieValueWithRatio = pieValueWithRatio,
                        pieChartData = pieChartData,
                        totalSum = totalSum,
                        transitionProgress = transitionProgress,
                        textMeasure = textMeasure,
                        textRatioStyle = textRatioStyle,
                        ratioLineColor = ratioLineColor,
                        arcWidth = arcWidth,
                        minValue = minValue,
                        pieChart = ChartTypes.DONUT_CHART
                    )
                }
        )
        // Stack the center content exactly in the middle slot
        centerContent()
    }
}