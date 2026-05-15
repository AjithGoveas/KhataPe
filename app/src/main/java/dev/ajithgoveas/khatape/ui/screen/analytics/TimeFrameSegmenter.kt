package dev.ajithgoveas.khatape.ui.screen.analytics

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TimeframeSegmentedControl(selectedIndex: Int, onUpdate: (Int) -> Unit) {
    val options = listOf("Week", "Month", "6 Months", "Year")
    Surface(
        color = Color(0xFF232329),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            options.forEachIndexed { index, title ->
                val isSelected = selectedIndex == index
                val bgColor by animateColorAsState(if (isSelected) Color.White else Color.Transparent)
                val textColor by animateColorAsState(if (isSelected) Color.Black else Color(0xFF8888A0))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(bgColor)
                        .clickable { onUpdate(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(title, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}