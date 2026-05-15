package dev.ajithgoveas.khatape.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ajithgoveas.khatape.ui.theme.PrimaryBrand

data class TransactionSchedule(
    val dateMillis: Long,
    val includeTime: Boolean = false,
    val reminderEnabled: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhataDatePicker(
    initialDateMillis: Long = System.currentTimeMillis(),
    onConfirm: (TransactionSchedule) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDateMillis
    )

    val dateFormatter = remember { DatePickerDefaults.dateFormatter() }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            // Using a Tonal Button for the primary action to make it "pop"
            Button(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onConfirm(TransactionSchedule(dateMillis = millis))
                    }
                    onDismiss()
                },
                enabled = datePickerState.selectedDateMillis != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBrand,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(end = 12.dp, bottom = 8.dp)
            ) {
                Text("Set Date", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    "Cancel",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        shape = RoundedCornerShape(32.dp),
        colors = DatePickerDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp)
        )
    ) {
        Column {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                title = null,
                headline = {
                    DatePickerDefaults.DatePickerHeadline(
                        selectedDateMillis = datePickerState.selectedDateMillis,
                        displayMode = datePickerState.displayMode,
                        dateFormatter = dateFormatter,
                        modifier = Modifier.padding(
                            start = 24.dp,
                            end = 24.dp,
                            top = 24.dp,
                            bottom = 8.dp
                        )
                    )
                },
                colors = DatePickerDefaults.colors(
                    // Applying the "Pop" color to the actual calendar UI
                    selectedDayContainerColor = PrimaryBrand,
                    selectedDayContentColor = Color.White,
                    todayContentColor = PrimaryBrand,
                    todayDateBorderColor = PrimaryBrand,
                    headlineContentColor = MaterialTheme.colorScheme.onSurface,
                    selectedYearContainerColor = PrimaryBrand
                )
            )
        }
    }
}
