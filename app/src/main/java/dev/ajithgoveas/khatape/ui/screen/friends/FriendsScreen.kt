package dev.ajithgoveas.khatape.ui.screen.friends

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.AvatarSize
import dev.ajithgoveas.khatape.ui.components.DynamicSearchBar
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.theme.KhataSemanticColors
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import dev.ajithgoveas.khatape.ui.theme.LocalWindowSizeClass
import dev.ajithgoveas.khatape.ui.theme.WindowWidthSizeClass
import org.koin.androidx.compose.koinViewModel
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: FriendsViewModel = koinViewModel(),
    onFriendClick: (Long) -> Unit = {},
) {
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val khataColors = LocalKhataColors.current
    val windowSize = LocalWindowSizeClass.current
    val widthClass = windowSize.widthSizeClass

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(FriendFilter.All) }

    val horizontalPadding = when (widthClass) {
        WindowWidthSizeClass.EXPANDED -> 48.dp
        WindowWidthSizeClass.MEDIUM -> 32.dp
        WindowWidthSizeClass.COMPACT -> 24.dp
    }

    val isCompact = widthClass == WindowWidthSizeClass.COMPACT

    val filteredFriends = remember(friends, searchQuery, selectedFilter) {
        friends.filter { friend ->
            val matchesSearch = searchQuery.isBlank() ||
                friend.name.lowercase(Locale.getDefault()).contains(searchQuery.lowercase(Locale.getDefault()))
            val matchesFilter = when (selectedFilter) {
                FriendFilter.All -> true
                FriendFilter.OwesYou -> (friend.totalCredit - friend.totalDebit) > 0
                FriendFilter.YouOwe -> (friend.totalCredit - friend.totalDebit) < 0
                FriendFilter.Settled -> (friend.totalCredit - friend.totalDebit) == 0.0
            }
            matchesSearch && matchesFilter
        }
    }

    val totalLinked = friends.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = { BottomNavigationBar(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("create_friend") },
                modifier = Modifier.padding(bottom = 24.dp, end = 24.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(
                        text = "Add friend",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 100.dp)
        ) {
            item {
                FriendsHeader(
                    totalLinked = totalLinked,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    innerPadding = innerPadding,
                    horizontalPadding = horizontalPadding,
                    isCompact = isCompact,
                    khataColors = khataColors
                )
            }

            item {
                KhataOverviewStrip(
                    summaries = friends,
                    horizontalPadding = horizontalPadding,
                    khataColors = khataColors
                )
            }

            item {
                FilterRow(
                    selectedFilter = selectedFilter,
                    onFilterChange = { selectedFilter = it },
                    horizontalPadding = horizontalPadding,
                    khataColors = khataColors
                )
            }

            item {
                SectionHeader(
                    title = "Directory listing",
                    count = filteredFriends.size,
                    horizontalPadding = horizontalPadding
                )
            }

            if (filteredFriends.isEmpty()) {
                item {
                    FriendsEmptyState(
                        hasSearch = searchQuery.isNotBlank(),
                        hasFilter = selectedFilter != FriendFilter.All
                    )
                }
            } else if (isCompact) {
                items(filteredFriends, key = { it.friendId }) { friend ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        FriendListItem(
                            summary = friend,
                            onClick = { onFriendClick(friend.friendId) },
                            khataColors = khataColors,
                            modifier = Modifier
                                .widthIn(max = 840.dp)
                                .padding(horizontal = horizontalPadding, vertical = 6.dp)
                        )
                    }
                }
            } else {
                val chunks = filteredFriends.chunked(2)
                items(chunks, key = { it.map { it.friendId }.joinToString("-") }) { chunk ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 840.dp)
                                .padding(horizontal = horizontalPadding, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            chunk.forEach { friend ->
                                FriendListItem(
                                    summary = friend,
                                    onClick = { onFriendClick(friend.friendId) },
                                    khataColors = khataColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (chunk.size < 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendsHeader(
    totalLinked: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    innerPadding: PaddingValues,
    horizontalPadding: Dp,
    isCompact: Boolean,
    khataColors: KhataSemanticColors
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(khataColors.headerSurface)
            .padding(
                top = innerPadding.calculateTopPadding() + 24.dp,
                bottom = 32.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = horizontalPadding)
        ) {
            if (isCompact) {
                Text(
                    text = "Friends",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = khataColors.onHeaderSurface,
                )
                Text(
                    text = "$totalLinked active linked accounts",
                    style = MaterialTheme.typography.labelLarge,
                    color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(32.dp))

                DynamicSearchBar(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "Search by name…"
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Friends",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = khataColors.onHeaderSurface,
                        )
                        Text(
                            text = "$totalLinked active linked accounts",
                            style = MaterialTheme.typography.labelLarge,
                            color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.width(32.dp))

                    Box(modifier = Modifier.width(360.dp)) {
                        DynamicSearchBar(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = "Search by name…"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KhataOverviewStrip(
    summaries: List<FriendSummary>,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors
) {
    val totalGet = summaries.sumOf { it.totalCredit }
    val totalGive = summaries.sumOf { it.totalDebit }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 840.dp)
            .padding(start = horizontalPadding, end = horizontalPadding, top = 64.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BalanceItem("Receivable", totalGet, khataColors.income)
            VerticalDivider(
                modifier = Modifier.height(40.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            BalanceItem("Payable", totalGive, khataColors.expense)
        }
    }
}

@Composable
private fun BalanceItem(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "₹${"%,.0f".format(amount)}",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

@Composable
private fun FilterRow(
    selectedFilter: FriendFilter,
    onFilterChange: (FriendFilter) -> Unit,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 840.dp)
            .padding(start = horizontalPadding, end = horizontalPadding, top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FriendFilter.values().forEach { filter ->
                FilterPill(
                    label = filter.displayName,
                    isSelected = selectedFilter == filter,
                    onClick = { onFilterChange(filter) },
                    khataColors = khataColors
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    khataColors: KhataSemanticColors
) {
    val bgColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        animationSpec = tween(150)
    )
    val textColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(150)
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier.height(44.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    horizontalPadding: Dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 840.dp)
            .padding(start = horizontalPadding, end = horizontalPadding, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$count friend${if (count != 1) "s" else ""}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FriendListItem(
    summary: FriendSummary,
    onClick: () -> Unit,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    val netBalance = summary.totalCredit - summary.totalDebit
    val accentColor = when {
        netBalance > 0 -> khataColors.income
        netBalance < 0 -> khataColors.expense
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusText = when {
        netBalance > 0 -> "Receivable"
        netBalance < 0 -> "Payable"
        else -> "Settled"
    }
    val statusColor = when {
        netBalance > 0 -> khataColors.income
        netBalance < 0 -> khataColors.expense
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarIcon(
                name = summary.name,
                size = AvatarSize.M,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (netBalance != 0.0) {
                Text(
                    text = "₹${"%,.0f".format(abs(netBalance))}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
            } else {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FriendsEmptyState(
    hasSearch: Boolean,
    hasFilter: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 840.dp)
            .padding(vertical = 64.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Group,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "No matches",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (hasSearch || hasFilter) {
                "Try adjusting your search or filters."
            } else {
                "Add your first friend to get started."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}