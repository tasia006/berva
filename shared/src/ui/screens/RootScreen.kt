package org.example.berva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.berva.navigation.NavigationTab
import org.example.berva.ui.components.common.BottomNavigationBar
import org.example.berva.ui.theme.LocalDimensions
import org.example.berva.ui.viewmodels.RootViewModel

@Composable
fun RootScreen(
    modifier: Modifier = Modifier,
    viewModel: RootViewModel = viewModel { RootViewModel() }
){
    val dimensions = LocalDimensions.current

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeAiModel by viewModel.activeAiModel.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (activeAiModel == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = dimensions.bottomNavBottomPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        BottomNavigationBar(
                            selectedTab = selectedTab,
                            onTabSelected = viewModel::onTabSelected,
                            contentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = dimensions.paddingMedium)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                val currentAiModel = activeAiModel
                if (currentAiModel != null) {
                    AiChatScreen(
                        modelType = currentAiModel,
                        onBackClick = viewModel::onChatClosed
                    )
                } else {
                    when (selectedTab) {
                        NavigationTab.Home -> HomeScreen(
                            onModelSelect = viewModel::onModelSelected
                        )

                        NavigationTab.Analytics -> AnalyticsScreen()
                        NavigationTab.Settings -> SettingsScreen()
                    }
                }
            }
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}