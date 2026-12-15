package org.example.berva.analytics.presentation.components

import androidx.compose.material3.DatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

@Composable
actual fun rememberLocalizedDatePickerState(
    initialSelectedDateMillis: Long?,
    selectableDates: SelectableDates
): DatePickerState {
    val locale = LocalConfiguration.current.locales[0]

    return remember(locale, initialSelectedDateMillis, selectableDates) {
        DatePickerState(
            locale = locale,
            initialSelectedDateMillis = initialSelectedDateMillis,
            selectableDates = selectableDates
        )
    }
}