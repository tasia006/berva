package org.example.berva.analytics.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.berva.analytics.presentation.components.CalendarPopUp
import org.example.berva.analytics.presentation.components.DateSelectionBar
import org.example.berva.analytics.presentation.state.AnalyticsIntent
import org.example.berva.analytics.presentation.state.AnalyticsState
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.root.presentation.NavigationTab
import org.example.berva.root.presentation.components.BottomNavigationBar

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    modifier: Modifier = Modifier
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dimensions = LocalDimensions.current
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val state = uiState) {
            is AnalyticsState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is AnalyticsState.Success -> {
                if (showDatePicker) {
                    CalendarPopUp(
                        minDateTimestamp = state.minDateTimestamp,
                        initialSelectedDateMillis = state.currentDate,
                        onDateSelected = { selectedMillis ->
                            viewModel.onIntent(AnalyticsIntent.SelectDate(selectedMillis))
                        },
                        onDismiss = { showDatePicker = false }
                    )
                }
                DateSelectionBar(
                    formattedDate = state.dateToDisplay,
                    onPreviousDayClick = { viewModel.onIntent(AnalyticsIntent.SelectPreviousDate)},
                    onNextDayClick = { viewModel.onIntent(AnalyticsIntent.SelectNextDate) },
                    onDateClick = { showDatePicker = true },
                    isNextDayEnabled = state.isNextDateAvailable,
                    isPreviousDayEnabled = state.isPreviousDateAvailable,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.paddingMedium)
                        .padding(top = dimensions.paddingLarge)
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun AnalyticsScreenFullPreview() {
    AppTheme {
        Scaffold(
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BottomNavigationBar(
                        selectedTab = NavigationTab.Analytics,
                        onTabSelected = {}
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                contentAlignment = Alignment.TopCenter
            ) {
                DateSelectionBar(
                    formattedDate = "04 Dec 2026",
                    onPreviousDayClick = {},
                    onNextDayClick = {},
                    onDateClick = {},
                    isNextDayEnabled = true,
                    isPreviousDayEnabled = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp)
                )
            }
        }
    }
}