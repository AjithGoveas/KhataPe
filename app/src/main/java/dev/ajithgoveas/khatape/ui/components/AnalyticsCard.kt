package dev.ajithgoveas.khatape.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen

@Composable
fun AnalyticsCard(
    youPaidAmount: Int,  // Expense
    theyPaidAmount: Int, // Income
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Card - "Income"
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Income this week",
            amount = theyPaidAmount,
            trendText = "+12.8% increase",
            trendIsPositive = true,
            backgroundColor = Color(0xFFEFF1FA) // Very soft blue/purple
        )

        // Right Card - "Expense"
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Expense this week",
            amount = youPaidAmount,
            trendText = "-8.2% decrease",
            trendIsPositive = false,
            backgroundColor = Color(0xFFF7EEFA) // Very soft pink/purple
        )
    }
}

@Composable
private fun SummaryMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: Int,
    trendText: String,
    trendIsPositive: Boolean,
    backgroundColor: Color
) {
    val trendColor = if (trendIsPositive) IncomeGreen else ExpenseRed
    // Using angled arrows matching the design's "received" and "sent" aesthetics
    val trendIcon =
        if (trendIsPositive) Icons.AutoMirrored.Rounded.CallReceived else Icons.AutoMirrored.Rounded.CallMade

    Surface(
        modifier = modifier.height(110.dp), // Slightly taller to match design proportions
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF5A5A72),
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "₹${"%,d".format(amount)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp
                        ),
                        color = Color(0xFF1E1E2D)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = trendText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color(0xFF8888A0),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Icon(
                    imageVector = trendIcon,
                    contentDescription = null,
                    tint = trendColor,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(bottom = 2.dp)
                )
            }
        }
    }
}