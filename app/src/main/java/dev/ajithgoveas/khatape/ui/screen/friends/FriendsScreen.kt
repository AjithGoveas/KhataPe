package dev.ajithgoveas.khatape.ui.screen.friends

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.CreateKhataDialog
import dev.ajithgoveas.khatape.ui.components.KhataPeAppTopBar
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import org.koin.androidx.compose.koinViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    friendsViewModel: FriendsViewModel = koinViewModel(),
    createFriendViewModel: CreateFriendViewModel = koinViewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var currentSort by remember { mutableStateOf(FriendSort.NAME) }
    var currentFilter by remember { mutableStateOf(FriendFilter.ALL) }

    val summaries by friendsViewModel.friends.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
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

    val processedSummaries = remember(summaries, currentSort, currentFilter) {
        summaries.filter {
            when (currentFilter) {
                FriendFilter.SETTLED -> it.totalDebit == 0.0 && it.totalCredit == 0.0
                FriendFilter.PENDING -> it.totalDebit > 0 || it.totalCredit > 0
                FriendFilter.ALL -> true
            }
        }.let { filtered ->
            when (currentSort) {
                FriendSort.NAME -> filtered.sortedBy { it.name }
                FriendSort.HIGHEST_DEBT -> filtered.sortedByDescending { it.totalDebit }
                FriendSort.HIGHEST_CREDIT -> filtered.sortedByDescending { it.totalCredit }
            }
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KhataPeAppTopBar(
                title = "Customers",
                subtitle = {
                    Text(
                        "${summaries.size} active accounts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Rounded.FilterList,
                            tint = MaterialTheme.colorScheme.onBackground,
                            contentDescription = "Filter"
                        )
                    }
                    FriendsActionMenu(
                        expanded = showMenu,
                        onDismiss = { showMenu = false },
                        onSortChange = { currentSort = it },
                        onFilterChange = { currentFilter = it }
                    )
                }
            )
        },
        floatingActionButton = {
            // Updated to a sleek premium pill shape
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 8.dp
                )
            ) {
                Icon(Icons.Rounded.PersonAdd, null)
                Spacer(Modifier.width(8.dp))
                Text("ADD FRIEND", fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
            }
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 24.dp,
                bottom = 120.dp, // Clears the custom central FAB nav bar
                start = 24.dp,
                end = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { KhataOverviewStrip(summaries) }

            item {
                Text(
                    text = "DIRECTORY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            if (processedSummaries.isEmpty()) {
                item { EmptyState() }
            } else {
                items(processedSummaries, key = { it.friendId }) { summary ->
                    FriendCard(summary = summary) {
                        navController.navigate(Route.FriendDetail(summary.friendId))
                    }
                }
            }
        }
    }

    if (showDialog) {
        CreateKhataDialog(onDismiss = { showDialog = false }, onConfirm = { name ->
            showDialog = false
            createFriendViewModel.create(name)
        })
    }
}

@Composable
fun KhataOverviewStrip(summaries: List<FriendSummary>) {
    val totalGet = summaries.sumOf { it.totalCredit }
    val totalGive = summaries.sumOf { it.totalDebit }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BalanceItem("Receivable", totalGet, IncomeGreen)
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.outline)
            )
            BalanceItem("Payable", totalGive, ExpenseRed)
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
        Spacer(Modifier.height(8.dp))
        Text(
            text = "₹${amount.toInt()}",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            ),
            color = color
        )
    }
}

@Composable
fun FriendCard(summary: FriendSummary, onClick: () -> Unit) {
    val netBalance = summary.totalCredit - summary.totalDebit
    val accentColor = when {
        netBalance > 0 -> IncomeGreen
        netBalance < 0 -> MaterialTheme.colorScheme.onBackground // Black/White for debt per premium design specs
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarIcon(
                name = summary.name,
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (netBalance > 0) "Owes you" else if (netBalance < 0) "You owe" else "Settled",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (netBalance != 0.0) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${abs(netBalance).toInt()}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        ),
                        color = accentColor
                    )
                }
            } else {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Settled",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Group,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "No Contacts Yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Add a customer to start tracking your shared expenses and splits.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FriendsActionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSortChange: (FriendSort) -> Unit,
    onFilterChange: (FriendFilter) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(4.dp) // Subtle internal padding for the menu
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    "Name (A-Z)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            onClick = { onSortChange(FriendSort.NAME); onDismiss() },
            leadingIcon = {
                Icon(
                    Icons.Rounded.SortByAlpha,
                    null,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        )
        DropdownMenuItem(
            text = {
                Text(
                    "Only Pending",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            onClick = { onFilterChange(FriendFilter.PENDING); onDismiss() },
            leadingIcon = {
                Icon(
                    Icons.Rounded.PendingActions,
                    null,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.outline
        )
        DropdownMenuItem(
            text = {
                Text(
                    "Show All",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            onClick = { onFilterChange(FriendFilter.ALL); onDismiss() },
            leadingIcon = {
                Icon(
                    Icons.Rounded.ClearAll,
                    null,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        )
    }
}