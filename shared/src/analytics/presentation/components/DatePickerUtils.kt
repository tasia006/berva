package org.example.berva.analytics.presentation.components

import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.runtime.Composable

@Composable
expect fun rememberLocalizedDatePickerState(
    initialSelectedDateMillis: Long? = null,
    selectableDates: SelectableDates = DatePickerDefaults.AllDates
): DatePickerState