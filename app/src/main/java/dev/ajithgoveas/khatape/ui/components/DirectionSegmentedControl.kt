package dev.ajithgoveas.khatape.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import kotlin.math.roundToInt

@Composable
fun DirectionSegmentedControl(
    modifier: Modifier = Modifier,
    isYouPaid: Boolean, onToggle: (Boolean) -> Unit, activeColor: Color
) {
    val khataColors = LocalKhataColors.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        // Use BoxWithConstraints to know exactly how far the background pill needs to slide
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / 2
            val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }

            // 1. The physical sliding offset animation
            val offsetXPx by animateFloatAsState(
                targetValue = if (isYouPaid) 0f else tabWidthPx,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "slideAnim"
            )

            // 2. The morphing color of the sliding pill
            val indicatorColor by animateColorAsState(
                targetValue = if (isYouPaid) activeColor else khataColors.expense,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "indicatorColorAnim"
            )

            // --- LAYER 1: THE SLIDING PILL ---
            Box(
                modifier = Modifier
                    .width(tabWidth)
                    .fillMaxHeight()
                    // Using lambda offset as requested to skip recomposition for smooth 120fps sliding
                    .offset { IntOffset(x = offsetXPx.roundToInt(), y = 0) }
                    .clip(RoundedCornerShape(12.dp))
                    .background(indicatorColor)
            )

            // --- LAYER 2: THE CLICKABLE TEXT ZONES ---
            Row(modifier = Modifier.fillMaxSize()) {
                val youText by animateColorAsState(
                    targetValue = if (isYouPaid) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "youTextAnim"
                )

                val themText by animateColorAsState(
                    targetValue = if (!isYouPaid) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "themTextAnim"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggle(true) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "You Paid",
                        color = youText,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggle(false) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "They Paid",
                        color = themText,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}