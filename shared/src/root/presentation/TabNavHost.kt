package org.example.berva.root.presentation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.example.berva.ai_chat.domain.model.AiService
import org.example.berva.analytics.presentation.AnalyticsScreen
import org.example.berva.analytics.presentation.AnalyticsViewModel
import org.example.berva.core.presentation.theme.AppAnimation
import org.example.berva.home.presentation.HomeScreen
import org.example.berva.home.presentation.HomeViewModel
import org.example.berva.settings.presentation.SettingsScreen
import org.example.berva.settings.presentation.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TabNavHost(
    navController: NavHostController,
    onModelSelect: (AiService) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TabScreen.Home,
        modifier = modifier,
        enterTransition = {
            val initialOrder = initialState.destination.toTabOrder()
            val targetOrder = targetState.destination.toTabOrder()
            val isMovingRight = targetOrder > initialOrder

            slideInHorizontally(
                initialOffsetX = { fullWidth -> if (isMovingRight) fullWidth else -fullWidth },
                animationSpec = AppAnimation.TabSlide
            )
        },
        exitTransition = {
            val initialOrder = initialState.destination.toTabOrder()
            val targetOrder = targetState.destination.toTabOrder()
            val isMovingRight = targetOrder > initialOrder

            slideOutHorizontally(
                targetOffsetX = { fullWidth -> if (isMovingRight) -fullWidth else fullWidth },
                animationSpec = AppAnimation.TabSlide
            )
        },
        popEnterTransition = {
            val initialOrder = initialState.destination.toTabOrder()
            val targetOrder = targetState.destination.toTabOrder()
            val isMovingRight = targetOrder > initialOrder

            slideInHorizontally(
                initialOffsetX = { fullWidth -> if (isMovingRight) fullWidth else -fullWidth },
                animationSpec = AppAnimation.TabSlide
            )
        },
        popExitTransition = {
            val initialOrder = initialState.destination.toTabOrder()
            val targetOrder = targetState.destination.toTabOrder()
            val isMovingRight = targetOrder > initialOrder

            slideOutHorizontally(
                targetOffsetX = { fullWidth -> if (isMovingRight) -fullWidth else fullWidth },
                animationSpec = AppAnimation.TabSlide
            )
        }
    ) {
        composable<TabScreen.Home> {
            val homeViewModel: HomeViewModel = koinViewModel()
            HomeScreen(
                viewModel = homeViewModel,
                onModelSelect = onModelSelect
            )
        }

        composable<TabScreen.Analytics> {
            val analyticsViewModel: AnalyticsViewModel = koinViewModel()
            AnalyticsScreen(viewModel = analyticsViewModel)
        }

        composable<TabScreen.Settings> {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            SettingsScreen(
                state = settingsState,
                onIntent = settingsViewModel::onIntent
            )
        }
    }
}

private fun NavDestination?.toTabOrder(): Int = when {
    this?.hasRoute<TabScreen.Analytics>() == true -> NavigationTab.Analytics.ordinal
    this?.hasRoute<TabScreen.Home>() == true -> NavigationTab.Home.ordinal
    this?.hasRoute<TabScreen.Settings>() == true -> NavigationTab.Settings.ordinal
    else -> NavigationTab.Home.ordinal
}