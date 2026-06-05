package dev.ajithgoveas.khatape.ui.screen.viewExpense

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import kotlinx.coroutines.delay

@Composable
fun SettledSuccessOverlay(onDismiss: () -> Unit) {
    var isVisible by remember { mutableStateOf(false) }
    val khataColors = LocalKhataColors.current

    // Native Compose Spring for perfect bounce physics
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "IconScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "BackdropAlpha"
    )

    LaunchedEffect(Unit) {
        isVisible = true
        delay(1800)
        isVisible = false
        delay(300)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Immersive backdrop adapting to light/dark themes natively
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
            .alpha(alpha),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Outer Pulse Ring
                Surface(
                    modifier = Modifier.size(120.dp),
                    shape = CircleShape,
                    color = khataColors.income.copy(alpha = 0.15f)
                ) {}

                // Inner Solid Checkmark
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    color = khataColors.income
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Success",
                        modifier = Modifier.padding(16.dp),
                        tint = Color.White // Explicitly White to pop inside the green
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Settled Successfully",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}