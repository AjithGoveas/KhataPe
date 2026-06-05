package dev.ajithgoveas.khatape.ui.screen.auth

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ajithgoveas.khatape.ui.theme.KhataPeTheme
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

data class WalkthroughPage(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val tag: String
)

val WalkthroughPages = listOf(
    WalkthroughPage(
        icon = Icons.Rounded.Group,
        title = "Not A Typical\nExpense Tracker",
        description = "KhataPe is a transactional ledger built to split bills, keep records, and settle up dues with friends without any friction or awkwardness.",
        tag = "LEDGER"
    ),
    WalkthroughPage(
        icon = Icons.Rounded.NotificationsActive,
        title = "Timely\nSettlement\nReminders",
        description = "Schedule precise date and time alerts directly on outstanding balances. Snooze or delay notifications natively from the notification tray.",
        tag = "REMINDERS"
    ),
    WalkthroughPage(
        icon = Icons.Rounded.Security,
        title = "Offline First\nPrivacy First",
        description = "All balances, personal ledgers, and transaction histories reside securely inside your local database. Completely private and always accessible.",
        tag = "SECURITY"
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onCompleteOnboarding: () -> Unit
) {
    KhataPeTheme(darkTheme = true) {
        val pagerState = rememberPagerState(pageCount = { WalkthroughPages.size })
        val coroutineScope = rememberCoroutineScope()

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background // Locked to dark velvet backdrop
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // --- MAIN PANEL: Horizontal Pager with Unified Parallax/Bouncy Transition ---
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { pageIndex ->
                    val targetPage = WalkthroughPages[pageIndex]
                    val pageOffset =
                        ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                // Unified bounce, scale and alpha fade transition
                                val scale =
                                    1f - (pageOffset.absoluteValue * 0.15f).coerceIn(0f, 0.15f)
                                scaleX = scale
                                scaleY = scale
                                alpha = (1f - pageOffset.absoluteValue * 1.5f).coerceIn(0f, 1f)

                                // Parallax effect where content moves slower/faster than page swipe
                                translationX = pageOffset * size.width * 0.35f
                            },
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Category Chip Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            border = null,
                            modifier = Modifier
                                .padding(bottom = 24.dp)
                                .graphicsLayer {
                                    translationX = pageOffset * 60.dp.value
                                }
                        ) {
                            Text(
                                text = targetPage.tag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    letterSpacing = 1.5.sp
                                ),
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        // Dynamic Graphic Box with radial gradient glow
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .graphicsLayer {
                                    translationX = pageOffset * 100.dp.value
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = targetPage.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(52.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        Text(
                            text = targetPage.title,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                lineHeight = 52.sp,
                                fontSize = 42.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.graphicsLayer {
                                translationX = pageOffset * 140.dp.value
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = targetPage.description,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                lineHeight = 28.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.graphicsLayer {
                                translationX = pageOffset * 180.dp.value
                            }
                        )
                    }
                }

                // --- BOTTOM PANEL: Dynamic Dot Indicators & Primary Action Button ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Interactive indicator dots (touch target footprint >= 48.dp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WalkthroughPages.indices.forEach { index ->
                            val isSelected = index == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .size(width = if (isSelected) 32.dp else 12.dp, height = 12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(
                                                page = index,
                                                animationSpec = androidx.compose.animation.core.spring(
                                                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioLowBouncy,
                                                    stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                                                )
                                            )
                                        }
                                    }
                                    .padding(6.dp) // Accessibility footprint padding
                            )
                        }
                    }

                    // Proceed or Finish FAB
                    val isLastPage = pagerState.currentPage == WalkthroughPages.lastIndex
                    FloatingActionButton(
                        onClick = {
                            if (isLastPage) {
                                onCompleteOnboarding()
                            } else {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        page = pagerState.currentPage + 1,
                                        animationSpec = androidx.compose.animation.core.spring(
                                            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioLowBouncy,
                                            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Icon(
                            imageVector = if (isLastPage) Icons.Rounded.Done else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isLastPage) "Complete Walkthrough" else "Next Slide",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

