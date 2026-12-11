package org.example.berva.analytics.presentation.components

import androidx.compose.material3.DatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.example.berva.core.domain.model.AppLanguage
import java.util.Locale


@Composable
actual fun rememberLocalizedDatePickerState(
    initialSelectedDateMillis: Long?,
    selectableDates: SelectableDates
): DatePickerState {
    val languageCode = AppLanguage.fromSystemLocale().code
    val locale = remember(languageCode) { Locale.forLanguageTag(languageCode) }

    return remember(locale, initialSelectedDateMillis, selectableDates) {
        DatePickerState(
            locale = locale,
            initialSelectedDateMillis = initialSelectedDateMillis,
            selectableDates = selectableDates
        )
    }
}