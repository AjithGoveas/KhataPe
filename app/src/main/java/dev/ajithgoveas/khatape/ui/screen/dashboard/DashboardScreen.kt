package dev.ajithgoveas.khatape.ui.screen.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.ui.components.AnalyticsCard
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.LineChart
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineParameters
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineType
import dev.ajithgoveas.khatape.ui.theme.AppDarkBackground
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = koinViewModel(),
    onCustomerClick: (Long) -> Unit = {}
) {
    val summaries by viewModel.summaries.collectAsStateWithLifecycle()

    val balanceState by remember(summaries) {
        derivedStateOf {
            val receivable = summaries.filter { it.totalCredit > it.totalDebit }
                .sumOf { it.totalCredit - it.totalDebit }
            val payable = summaries.filter { it.totalDebit > it.totalCredit }
                .sumOf { it.totalDebit - it.totalCredit }
            Triple(receivable, payable, receivable - payable)
        }
    }
    val (totalReceivable, totalPayable, netBalance) = balanceState

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White), // Base is white
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // --- TOP DARK SECTION ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppDarkBackground)
                    .padding(top = 48.dp, start = 24.dp, end = 24.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarIcon(name = "Ajith", containerColor = Color(0xFF2C2C35))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hello, Good morning",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF8888A0)
                            )
                            Text(
                                text = "Ajith Goveas",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    // Search Icon
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF232329)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Available Balance
                Text(
                    text = "Available balance",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF8888A0)
                )
                Text(
                    text = "₹${"%,.0f".format(abs(netBalance))}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.5).sp
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Line Chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    LineChart(
                        linesParameters = listOf(
                            LineParameters(
                                label = "Trend",
                                data = listOf(10.0, 25.0, 15.0, 45.0, 20.0, 35.0, 30.0),
                                lineColor = Color.White,
                                lineType = LineType.CURVED_LINE,
                                lineShadow = true
                            )
                        ),
                        xAxisData = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                        isGrid = false,
                        showYAxis = false,
                        showXAxis = true,
                        legendPosition = LegendPosition.DISAPPEAR,
                        xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF8888A0),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Chart Info Text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = Color(0xFF8888A0),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Graph representing stats past one week",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8888A0)
                    )
                }
            }
        }

        // --- BRIDGING SECTION (The Overlapping Cards) ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppDarkBackground)
            ) {
                // The massive rounded white corners of the bottom section
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 65.dp), // Card height is 130dp, so 65dp is exactly halfway
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = Color.White
                ) {
                    // FIX: Reduced spacer height so it wraps perfectly to the bottom of the card
                    // 65.dp covers the bottom half of the 130dp card, + 8.dp for a tiny bottom margin
                    Spacer(modifier = Modifier.height(65.dp + 8.dp))
                }

                AnalyticsCard(
                    youPaidAmount = totalPayable.toInt(),
                    theyPaidAmount = totalReceivable.toInt(),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }

        // --- RECENT TRANSACTIONS HEADER ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    // FIX: Reduced top padding from 24.dp to 8.dp to bring the text closer to the cards
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E1E2D)
                )
                Text(
                    text = "see all",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF8888A0),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { /* Handle click */ }
                )
            }
        }

        // --- TRANSACTIONS LIST ---
        if (summaries.isEmpty()) {
            item { EmptyDashboardState() }
        } else {
            items(summaries, key = { it.friendId }) { summary ->
                DesignTransactionItem(
                    summary = summary,
                    onClick = { onCustomerClick(summary.friendId) }
                )
            }
        }
    }
}

@Composable
private fun DesignTransactionItem(summary: FriendSummary, onClick: () -> Unit) {
    val netBalance = summary.totalCredit - summary.totalDebit
    val isPositive = netBalance > 0
    val isSettled = netBalance == 0.0

    val amountColor = when {
        isSettled -> Color(0xFF8888A0)
        isPositive -> IncomeGreen
        else -> ExpenseRed
    }

    Surface(
        onClick = onClick,
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0F0F5)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = summary.name.first().toString().uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E1E2D)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPositive) "Received from ${summary.name}" else "Paid to ${summary.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E1E2D),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = Color(0xFFEFEFFC),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Khata Ledger",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6366F1),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isPositive) "+" else if (isSettled) "" else "-"}₹${abs(netBalance).toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = amountColor
                )
                Spacer(Modifier.height(6.dp))

                val dateStr = Instant.ofEpochMilli(System.currentTimeMillis())
                    .atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy")).lowercase()

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = Color(0xFF8888A0),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun EmptyDashboardState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFFF3F3F8)),
            contentAlignment = Alignment.Center
        ) {
            Text("📝", fontSize = 24.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "No Records Yet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = Color(0xFF1E1E2D)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Your financial history will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF8888A0)
        )
    }
}