package dev.ajithgoveas.khatape.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AvatarIcon(
    name: String,
    modifier: Modifier = Modifier,
    containerColor: Color? = null
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val finalContainerColor = containerColor ?: MaterialTheme.colorScheme.primary
    val contentColor =
        if (containerColor == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    val gradient = Brush.linearGradient(
        colors = listOf(
            finalContainerColor,
            finalContainerColor.copy(alpha = 0.8f)
        )
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.sp
            ),
            color = contentColor
        )
    }
}
