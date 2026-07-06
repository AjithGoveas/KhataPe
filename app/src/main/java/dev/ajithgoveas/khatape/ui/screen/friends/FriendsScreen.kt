package dev.ajithgoveas.khatape.ui.screen.friends

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.AvatarSize
import dev.ajithgoveas.khatape.ui.components.CreateKhataDialog
import dev.ajithgoveas.khatape.ui.components.DynamicSearchBar
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.navigation.AdaptiveNavigationRail
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import dev.ajithgoveas.khatape.ui.theme.LocalWindowSizeClass
import dev.ajithgoveas.khatape.ui.theme.WindowWidthSizeClass
import org.koin.androidx.compose.koinViewModel
import kotlin.math.abs

enum class FriendFilterType {
    ALL, OWES_YOU, YOU_OWE, SETTLED
}

@Composable
fun FriendsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    friendsViewModel: FriendsViewModel = koinViewModel(),
    createFriendViewModel: CreateFriendViewModel = koinViewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(FriendFilterType.ALL) }

    val summaries by friendsViewModel.friends.collectAsStateWithLifecycle()
    val transactions by friendsViewModel.transactions.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        createFriendViewModel.sideEffects.collect { effect ->
            when (effect) {
                is CreateFriendSideEffect.FriendCreated -> navController.navigate(
                    Route.FriendDetail(
                        effect.id
                    )
                )

                is CreateFriendSideEffect.ShowError -> snackBarHostState.showSnackbar(effect.message)
            }
        }
    }

    val processedSummaries = remember(summaries, transactions, searchQuery, selectedFilter) {
        summaries.filter { friend ->
            val matchesName = friend.name.contains(searchQuery, ignoreCase = true)
            val matchesTxn = if (searchQuery.isNotBlank()) {
                val friendTxns = transactions.filter { it.friendId == friend.friendId }
                friendTxns.any { txn ->
                    txn.description.contains(searchQuery, ignoreCase = true) ||
                    txn.amount.toString().contains(searchQuery)
                }
            } else false
            val matchesSearch = matchesName || matchesTxn
            val netBalance = friend.totalCredit - friend.totalDebit
            val matchesFilter = when (selectedFilter) {
                FriendFilterType.ALL -> true
                FriendFilterType.OWES_YOU -> netBalance > 0
                FriendFilterType.YOU_OWE -> netBalance < 0
                FriendFilterType.SETTLED -> netBalance == 0.0
            }
            matchesSearch && matchesFilter
        }
    }

    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
            ) {
                Icon(Icons.Rounded.PersonAdd, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "ADD FRIEND",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black
                )
            }
        },
        bottomBar = { BottomNavigationBar(navController) },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            FriendsContent(
                totalLinked = summaries.size,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                summaries = summaries,
                processedSummaries = processedSummaries,
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it },
                innerPadding = innerPadding,
                onFriendClick = { id -> navController.navigate(Route.FriendDetail(id)) }
            )
        }
    }

    if (showDialog) {
        CreateKhataDialog(
            onDismiss = { showDialog = false },
            onConfirm = { name ->
                showDialog = false
                createFriendViewModel.create(name)
            }
        )
    }
}

@Composable
private fun FriendsContent(
    totalLinked: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    summaries: List<FriendSummary>,
    processedSummaries: List<FriendSummary>,
    selectedFilter: FriendFilterType,
    onFilterSelected: (FriendFilterType) -> Unit,
    innerPadding: PaddingValues,
    onFriendClick: (Long) -> Unit
) {
    val khataColors = LocalKhataColors.current
    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 100.dp)
    ) {
        item {
            FriendsHeader(
                totalLinked = totalLinked,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                innerPadding = innerPadding
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(khataColors.headerSurface),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 65.dp),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(modifier = Modifier.height(90.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 24.dp)
                ) {
                    KhataOverviewStrip(
                        summaries = summaries,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        items(FriendFilterType.entries.toTypedArray()) { filter ->
                            FilterPill(
                                label = filter.name.replace("_", " "),
                                isSelected = selectedFilter == filter,
                                onClick = { onFilterSelected(filter) }
                            )
                        }
                    }

                    Text(
                        text = "DIRECTORY LISTING",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 24.dp, bottom = 12.dp)
                    )
                }
            }
        }

        if (processedSummaries.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 840.dp)) {
                        FriendsEmptyState()
                    }
                }
            }
        } else {
            if (isCompact) {
                items(processedSummaries, key = { it.friendId }) { summary ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 840.dp)) {
                            FriendListItem(
                                summary = summary,
                                onClick = { onFriendClick(summary.friendId) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            } else {
                val chunks = processedSummaries.chunked(2)
                items(chunks, key = { chunk -> chunk.map { it.friendId }.joinToString("-") }) { chunk ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 840.dp)
                                .padding(horizontal = 24.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            for (summary in chunk) {
                                Box(modifier = Modifier.weight(1f)) {
                                    FriendListItem(
                                        summary = summary,
                                        onClick = { onFriendClick(summary.friendId) },
                                        modifier = Modifier.animateItem()
                                    )
                                }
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
    innerPadding: PaddingValues
) {
    val khataColors = LocalKhataColors.current
    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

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
                .padding(horizontal = 24.dp)
        ) {
            if (isCompact) {
                Text(
                    text = "Friends",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = khataColors.onHeaderSurface,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = "$totalLinked active linked accounts",
                    style = MaterialTheme.typography.labelLarge,
                    color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(32.dp))

                DynamicSearchBar(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "Search by name..."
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
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            color = khataColors.onHeaderSurface,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = "$totalLinked active linked accounts",
                            style = MaterialTheme.typography.labelLarge,
                            color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(32.dp))

                    Box(modifier = Modifier.width(360.dp)) {
                        DynamicSearchBar(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = "Search by name..."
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
    modifier: Modifier = Modifier
) {
    val totalGet = summaries.sumOf { it.totalCredit }
    val totalGive = summaries.sumOf { it.totalDebit }
    val khataColors = LocalKhataColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        shadowElevation = 12.dp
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
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "₹${"%,.0f".format(amount)}",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            color = color
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = 0.4f
        )
    )
    val textColor by animateColorAsState(if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant)

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier.height(42.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = textColor
            )
        }
    }
}

@Composable
private fun FriendListItem(
    summary: FriendSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val netBalance = summary.totalCredit - summary.totalDebit
    val khataColors = LocalKhataColors.current
    val accentColor = when {
        netBalance > 0 -> khataColors.income
        netBalance < 0 -> khataColors.expense
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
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
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (netBalance > 0) "Receivable" else if (netBalance < 0) "Payable" else "Settled",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (netBalance != 0.0) {
                Text(
                    text = "₹${"%,.0f".format(abs(netBalance))}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            } else {
                Icon(
                    Icons.Rounded.CheckCircle,
                    null,
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FriendsEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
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
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "No Matches",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )
        Text(
            "Try adjusting your search or filters.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
