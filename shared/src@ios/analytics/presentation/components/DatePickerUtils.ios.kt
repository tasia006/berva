package org.example.berva.analytics.presentation.components

import androidx.compose.material3.DatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable

@Composable
actual fun rememberLocalizedDatePickerState(
    initialSelectedDateMillis: Long?,
    selectableDates: SelectableDates
): DatePickerState {
    return rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedDateMillis,
        selectableDates = selectableDates
    )
}
