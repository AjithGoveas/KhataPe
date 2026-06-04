package dev.ajithgoveas.khatape.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Defines standardized size abstractions for the Avatar component.
 */
sealed class AvatarSize(
    val dimension: Dp,
    val cornerRadius: Dp,
    val textStyle: @Composable () -> TextStyle
) {
    object XS : AvatarSize(24.dp, 6.dp, { MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp) })
    object S : AvatarSize(32.dp, 10.dp, { MaterialTheme.typography.labelLarge })
    object M : AvatarSize(48.dp, 16.dp, { MaterialTheme.typography.titleLarge })
    object L : AvatarSize(64.dp, 20.dp, { MaterialTheme.typography.headlineMedium })
    object XL : AvatarSize(96.dp, 32.dp, { MaterialTheme.typography.displaySmall })
}

@Composable
fun AvatarIcon(
    name: String,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.M,
    containerColor: Color? = null,
    contentColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    // Visual Logic: Resolve theme-aware colors
    val finalContainerColor = containerColor ?: MaterialTheme.colorScheme.primary
    val finalContentColor = contentColor ?: if (containerColor == null) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        // High contrast fallback if custom background provided
        MaterialTheme.colorScheme.onSurface
    }

    // Premium Gradient (Immersive Bridge logic)
    val gradient = Brush.linearGradient(
        colors = listOf(
            finalContainerColor,
            finalContainerColor.copy(alpha = 0.32f)
        )
    )

    Box(
        modifier = modifier
            .size(size.dimension)
            .clip(RoundedCornerShape(size.cornerRadius))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = size.textStyle().copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.sp
            ),
            color = finalContentColor
        )
    }
}