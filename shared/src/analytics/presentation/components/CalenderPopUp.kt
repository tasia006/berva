package org.example.berva.analytics.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.core.util.TimestampUtils.localStartOfDayFromUtc
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.core.util.TimestampUtils.timestampToString
import org.example.berva.core.util.TimestampUtils.utcMidnightFromLocal
import org.example.berva.core.util.isCompactHeight
import org.example.berva.resources.Res
import org.example.berva.resources.action_cancel
import org.example.berva.resources.action_ok
import org.example.berva.resources.select_date
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarPopUp(
    minDateTimestamp: Long,
    initialSelectedDateMillis: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val dimensions = LocalDimensions.current
    val currentLanguage = AppLanguage.fromSystemLocale()
    val todayUtc = utcMidnightFromLocal(startOfDay())
    val minUtc = utcMidnightFromLocal(minDateTimestamp)

    val selectableDates = remember(minUtc, todayUtc) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis in minUtc..todayUtc
            }
        }
    }

    val datePickerState = rememberLocalizedDatePickerState(
        initialSelectedDateMillis = utcMidnightFromLocal(initialSelectedDateMillis),
        selectableDates = selectableDates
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
                Text(stringResource(Res.string.action_ok), fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.action_cancel), fontWeight = FontWeight.SemiBold)
            }
        },
        modifier = Modifier
            .safeDrawingPadding()
            .padding(dimensions.padding.medium)
    ) {
        val isCompactHeight = isCompactHeight

        Column(
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            DatePicker(
                state = datePickerState,
                title = if (isCompactHeight) null else {
                    {
                        Text(
                            text = stringResource(Res.string.select_date),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(
                                start = dimensions.padding.large,
                                top = dimensions.padding.medium,
                                end = dimensions.padding.medium
                            )
                        )
                    }
                },
                headline = {
                    val selectedMillis = datePickerState.selectedDateMillis
                    val dateText = if (selectedMillis != null) {
                        timestampToString(localStartOfDayFromUtc(selectedMillis), currentLanguage)
                    } else {
                        stringResource(Res.string.select_date)
                    }
                    Text(
                        text = dateText,
                        style = if (isCompactHeight) MaterialTheme.typography.titleMedium
                                else MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(
                            start = if (isCompactHeight) dimensions.padding.medium else dimensions.padding.large,
                            end = dimensions.padding.medium,
                            top = if (isCompactHeight) dimensions.padding.small else 0.dp,
                            bottom = if (isCompactHeight) dimensions.padding.small else dimensions.padding.medium
                        )
                    )
                }
            )
        }
    }
}