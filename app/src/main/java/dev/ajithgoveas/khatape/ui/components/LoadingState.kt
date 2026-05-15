package dev.ajithgoveas.khatape.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.theme.PrimaryBrand

@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    loadingText: String? = "Syncing your ledger..." // Default helpful text
) {
    Box(
        modifier = modifier.fillMaxSize(), // Usually used as a full-screen overlay
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Enhanced Indicator with a background track and rounded caps
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = PrimaryBrand,
                strokeWidth = 5.dp,
                trackColor = PrimaryBrand.copy(alpha = 0.1f),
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
