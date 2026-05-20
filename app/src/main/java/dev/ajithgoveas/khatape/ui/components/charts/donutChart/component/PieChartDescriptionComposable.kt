package dev.ajithgoveas.khatape.ui.components.charts.donutChart.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.model.PieChartData
import kotlin.math.roundToInt

@Composable
internal fun PieChartDescriptionComposable(
    modifier: Modifier = Modifier,
    pieChartData: List<PieChartData>,
    descriptionStyle: TextStyle = TextStyle.Default
) {
    val totalSum = remember(pieChartData) { pieChartData.sumOf { it.data } }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(
            items = pieChartData,
            key = { it.partName }
        ) { details ->
            val percentage = if (totalSum > 0) ((details.data / totalSum) * 100).roundToInt() else 0
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color = details.color)
                )
                Text(
                    text = "${details.partName} - $percentage%",
                    modifier = Modifier.padding(start = 8.dp),
                    style = descriptionStyle
                )
            }
        }
    }
}