package org.example.berva.analytics.presentation.components

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import org.example.berva.core.util.TimestampUtils.localStartOfDayFromUtc
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.core.util.TimestampUtils.utcMidnightFromLocal


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarPopUp(
    minDateTimestamp: Long,
    initialSelectedDateMillis: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {

    val todayUtc = utcMidnightFromLocal(startOfDay())
    val minUtc = utcMidnightFromLocal(minDateTimestamp)

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = utcMidnightFromLocal(initialSelectedDateMillis),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis in minUtc..todayUtc
            }
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { utcMillis ->
                        onDateSelected(localStartOfDayFromUtc(utcMillis))
                    }
                    onDismiss()
                }
            ) {
                Text("Ok", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontWeight = FontWeight.SemiBold)
            }
        }
        ) {
            DatePicker(state = datePickerState)
        }
}