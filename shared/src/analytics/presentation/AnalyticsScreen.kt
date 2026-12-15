package org.example.berva.analytics.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.berva.analytics.presentation.components.BarChart
import org.example.berva.analytics.presentation.components.CalendarPopUp
import org.example.berva.analytics.presentation.components.DateSelectionBar
import org.example.berva.analytics.presentation.state.AnalyticsIntent
import org.example.berva.analytics.presentation.state.AnalyticsState
import org.example.berva.core.presentation.components.ErrorDialog
import org.example.berva.core.presentation.components.ScreenLoadingIndicator
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.core.util.TimestampUtils.timestampToString
import org.example.berva.core.util.isExpandedWidth
import org.example.berva.resources.Res
import org.example.berva.resources.analytics_weekly_chart_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    modifier: Modifier = Modifier
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val dimensions = LocalDimensions.current
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    when (val state = uiState) {
        is AnalyticsState.Loading -> {
            ScreenLoadingIndicator(modifier = modifier)
        }

        is AnalyticsState.Success -> {
            if (showDatePicker) {
                CalendarPopUp(
                    language = state.language,
                    minDateTimestamp = state.dateBarState.minDateTimestamp,
                    initialSelectedDateMillis = state.dateBarState.currentDate,
                    onDateSelected = { selectedMillis ->
                        viewModel.onIntent(AnalyticsIntent.SelectDate(selectedMillis))
                    },
                    onDismiss = { showDatePicker = false }
                )
            }
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = if (isExpandedWidth) dimensions.spacing.huge
                                    else dimensions.padding.medium)
                    .padding(top = dimensions.padding.large),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DateSelectionBar(
                    formattedDate = timestampToString(state.dateBarState.currentDate, state.language),
                    onPreviousDayClick = { viewModel.onIntent(AnalyticsIntent.SelectPreviousDate) },
                    onNextDayClick = { viewModel.onIntent(AnalyticsIntent.SelectNextDate) },
                    onDateClick = { showDatePicker = true },
                    isNextDayEnabled = state.dateBarState.isNextAvailable,
                    isPreviousDayEnabled = state.dateBarState.isPreviousAvailable,
                    modifier = Modifier.fillMaxWidth()
                )

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val chartHeight = (maxHeight * dimensions.chart.heightRatio).coerceIn(dimensions.chart.minHeight, dimensions.chart.maxHeight)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = maxHeight)
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = dimensions.navBar.clearance),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BarChart(
                            title = stringResource(state.dailyChartState.titleRes),
                            bars = state.dailyChartState.bars,
                            barWidth = dimensions.chart.barWidthDefault,
                            emptyOverlayMessage = state.dailyChartState.overlayMessageRes?.let { stringResource(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chartHeight)
                        )

                        BarChart(
                            title = stringResource(Res.string.analytics_weekly_chart_title),
                            bars = state.weeklyChartState.bars,
                            barWidth = dimensions.chart.barWidthCompact,
                            emptyOverlayMessage = state.weeklyChartState.overlayMessageRes?.let { stringResource(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chartHeight)
                        )
                    }
                }
            }
        }
        is AnalyticsState.Error -> {
            var showDialog by rememberSaveable { mutableStateOf(true) }
            if (showDialog) {
                ErrorDialog(
                    message = state.message,
                    onDismiss = { showDialog = false }
                )
            }
        }
    }
}