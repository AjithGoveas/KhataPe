package dev.ajithgoveas.khatape.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen

@Composable
fun DirectionToggleCard(
    selectedDirection: TransactionDirection,
    onDirectionChange: (TransactionDirection) -> Unit,
    modifier: Modifier = Modifier
) {
    val isCredit = selectedDirection == TransactionDirection.CREDIT

    val targetBias by animateFloatAsState(
        targetValue = if (isCredit) -1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "PillBias"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant // Flat gray container
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = BiasAlignment(horizontalBias = targetBias, verticalBias = 0f)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(12.dp),
                color = if (isCredit) IncomeGreen else MaterialTheme.colorScheme.onBackground, // High contrast black/white for debit
                shadowElevation = 2.dp
            ) {}

            Row(modifier = Modifier.fillMaxSize()) {
                ToggleButton(
                    label = "YOU PAID",
                    isSelected = isCredit,
                    modifier = Modifier.weight(1f),
                    onClick = { onDirectionChange(TransactionDirection.CREDIT) }
                )
                ToggleButton(
                    label = "THEY PAID",
                    isSelected = !isCredit,
                    modifier = Modifier.weight(1f),
                    onClick = { onDirectionChange(TransactionDirection.DEBIT) }
                )
            }
        }
    }
}

@Composable
private fun ToggleButton(
    label: String,
    isSelected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val textColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "TextColor"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )
    }
}