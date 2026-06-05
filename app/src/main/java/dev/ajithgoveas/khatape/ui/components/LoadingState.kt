package dev.ajithgoveas.khatape.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SkeletonType {
    ANALYTICS, FRIEND_DETAIL, VIEW_EXPENSE, FORM, DEFAULT
}

fun Modifier.shimmer(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateAnim by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translation"
    )

    val baseColor = MaterialTheme.colorScheme.onSurfaceVariant
    val shimmerColors = listOf(
        baseColor.copy(alpha = 0.08f),
        baseColor.copy(alpha = 0.22f),
        baseColor.copy(alpha = 0.08f),
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(x = translateAnim - 250f, y = translateAnim - 250f),
        end = Offset(x = translateAnim, y = translateAnim)
    )
    this.background(brush)
}

@Composable
fun ShimmerBlock(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(cornerRadius))
            .shimmer()
    )
}

@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    type: SkeletonType = SkeletonType.DEFAULT,
    loadingText: String? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (type) {
            SkeletonType.ANALYTICS -> AnalyticsSkeleton()
            SkeletonType.FRIEND_DETAIL -> FriendDetailSkeleton()
            SkeletonType.VIEW_EXPENSE -> ViewExpenseSkeleton()
            SkeletonType.FORM -> FormSkeleton()
            SkeletonType.DEFAULT -> DefaultLoadingSpinner(loadingText)
        }
    }
}

@Composable
private fun DefaultLoadingSpinner(loadingText: String?) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 5.dp,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                strokeCap = StrokeCap.Round
            )
            if (loadingText != null) {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = loadingText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AnalyticsSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Top action bar placeholders
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
            ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
        }
        Spacer(modifier = Modifier.height(32.dp))
        // Title block
        ShimmerBlock(width = 180.dp, height = 40.dp)
        Spacer(modifier = Modifier.height(8.dp))
        ShimmerBlock(width = 120.dp, height = 18.dp)

        Spacer(modifier = Modifier.height(40.dp))
        // Chart container card placeholder
        ShimmerBlock(width = Dp.Unspecified, height = 220.dp, modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp)

        Spacer(modifier = Modifier.height(32.dp))
        // List items
        repeat(3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    ShimmerBlock(width = 100.dp, height = 16.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    ShimmerBlock(width = 60.dp, height = 12.dp)
                }
                ShimmerBlock(width = 80.dp, height = 18.dp)
            }
        }
    }
}

@Composable
private fun FriendDetailSkeleton() {
    Column(modifier = Modifier.fillMaxSize()) {
        // Immersive Header block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
                ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
            }
            Spacer(modifier = Modifier.height(32.dp))
            ShimmerBlock(width = 200.dp, height = 36.dp)
            Spacer(modifier = Modifier.height(8.dp))
            ShimmerBlock(width = 100.dp, height = 16.dp)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // List body content skeleton
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Summary strip card
            ShimmerBlock(width = Dp.Unspecified, height = 80.dp, modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp)
            Spacer(modifier = Modifier.height(32.dp))
            // Transaction history label
            ShimmerBlock(width = 140.dp, height = 20.dp)
            Spacer(modifier = Modifier.height(16.dp))
            // Transaction list items
            repeat(4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBlock(width = 40.dp, height = 40.dp, cornerRadius = 20.dp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        ShimmerBlock(width = 120.dp, height = 16.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        ShimmerBlock(width = 70.dp, height = 12.dp)
                    }
                    ShimmerBlock(width = 60.dp, height = 16.dp)
                }
            }
        }
    }
}

@Composable
private fun ViewExpenseSkeleton() {
    Column(modifier = Modifier.fillMaxSize()) {
        // Immersive Hero Area Skeleton
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .padding(top = 32.dp, start = 24.dp, end = 24.dp, bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
                    ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
                }
            }
            Spacer(modifier = Modifier.height(36.dp))
            ShimmerBlock(width = 100.dp, height = 24.dp, cornerRadius = 12.dp)
            Spacer(modifier = Modifier.height(16.dp))
            ShimmerBlock(width = 160.dp, height = 48.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShimmerBlock(width = 24.dp, height = 24.dp, cornerRadius = 12.dp)
                Spacer(modifier = Modifier.width(8.dp))
                ShimmerBlock(width = 200.dp, height = 14.dp)
            }
        }

        // Details list skeleton
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            repeat(3) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShimmerBlock(width = 80.dp, height = 14.dp)
                    ShimmerBlock(width = Dp.Unspecified, height = 56.dp, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun FormSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShimmerBlock(width = 44.dp, height = 44.dp, cornerRadius = 22.dp)
            ShimmerBlock(width = 100.dp, height = 24.dp)
        }
        Spacer(modifier = Modifier.height(16.dp))
        repeat(4) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBlock(width = 100.dp, height = 14.dp)
                ShimmerBlock(width = Dp.Unspecified, height = 56.dp, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
