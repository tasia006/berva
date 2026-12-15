package org.example.berva.root.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.example.berva.ai_chat.domain.model.AiService
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.root.presentation.components.BottomNavigationBar

@Composable
fun RootScreen(
    onModelSelect: (AiService) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val selectedTab = when {
        currentDestination?.hasRoute<TabScreen.Analytics>() == true -> NavigationTab.Analytics
        currentDestination?.hasRoute<TabScreen.Settings>() == true -> NavigationTab.Settings
        else -> NavigationTab.Home
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = LocalDimensions.current.navBar.bottomPadding),
                    contentAlignment = Alignment.Center
                ) {
                    BottomNavigationBar(
                        selectedTab = selectedTab,
                        onTabSelected = { tab ->
                            val target: TabScreen = when (tab) {
                                NavigationTab.Home -> TabScreen.Home
                                NavigationTab.Analytics -> TabScreen.Analytics
                                NavigationTab.Settings -> TabScreen.Settings
                            }
                            tabNavController.navigate(target) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = LocalDimensions.current.padding.medium)
                    )
                }
            }
        ) { innerPadding ->
            TabNavHost(
                navController = tabNavController,
                onModelSelect = onModelSelect,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            )
        }
    }
}