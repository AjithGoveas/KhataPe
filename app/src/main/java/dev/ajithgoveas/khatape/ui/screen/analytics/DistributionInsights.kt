package dev.ajithgoveas.khatape.ui.screen.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen

@Composable
fun DistributionInsights(uiState: AnalyticsUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        uiState.payableDistribution.take(2).forEach { data ->
            InsightRow(
                label = data.partName,
                subLabel = "You owe",
                amount = data.data.toInt(),
                color = ExpenseRed
            )
        }
        uiState.receivableDistribution.take(2).forEach { data ->
            InsightRow(
                label = data.partName,
                subLabel = "Owes you",
                amount = data.data.toInt(),
                color = IncomeGreen
            )
        }
    }
}

@Composable
private fun InsightRow(label: String, subLabel: String, amount: Int, color: Color) {
    Surface(
        color = Color(0xFFF8F9FE),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(40.dp).background(color.copy(0.1f), CircleShape)) // Avatar placeholder
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(label, fontWeight = FontWeight.Bold, color = Color(0xFF1E1E2D))
                Text(subLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8888A0))
            }
            Text("₹$amount", fontWeight = FontWeight.Black, color = color)
        }
    }
}