package org.example.berva.root.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.berva.ai_chat.presentation.AiChatScreen
import org.example.berva.ai_chat.presentation.AiChatViewModel
import org.example.berva.analytics.presentation.AnalyticsScreen
import org.example.berva.analytics.presentation.AnalyticsViewModel
import org.example.berva.core.di.AppContainer
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.home.presentation.HomeScreen
import org.example.berva.home.presentation.HomeViewModel
import org.example.berva.root.presentation.components.BottomNavigationBar
import org.example.berva.root.presentation.state.RootIntent
import org.example.berva.settings.presentation.SettingsScreen
import org.example.berva.settings.presentation.SettingsViewModel
import org.example.berva.settings.presentation.state.SettingsIntent

// TODO: implement navigation-compose one day...
@Composable
fun RootScreen(container: AppContainer?,
               modifier: Modifier = Modifier,
               viewModel: RootViewModel = viewModel { RootViewModel() }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val saveableStateHolder = rememberSaveableStateHolder()

    Box(modifier = modifier.fillMaxSize()) {
        val aiModel = uiState.selectedModel
        if (aiModel != null && container != null) {
//            we create aichatviewmodel component through factory
//            because if we access constructor directly aichatviewmodel will be recreated
//            with every recomposition;
//            while viewModel() accesses ViewModelStore and stores viewmodel in its cache
            val chatViewModel: AiChatViewModel = viewModel(
                key = aiModel.name,
                factory = AiChatViewModel.factory(container, aiModel)
            )

            AiChatScreen(
                modelType = aiModel,
                viewModel = chatViewModel,
                onBackClick = { viewModel.onIntent(RootIntent.CloseChat) }
            )
        } else {
            MainScaffold(
                selectedTab = uiState.selectedTab,
                onTabSelected = { tab -> viewModel.onIntent(RootIntent.SelectTab(tab)) },
                {
                    saveableStateHolder.SaveableStateProvider(key = uiState.selectedTab) {
                        when (uiState.selectedTab) {
                            NavigationTab.Home -> {
                                if (container != null) {
                                    val homeViewModel: HomeViewModel = viewModel(
                                        factory = HomeViewModel.factory(container)
                                    )
                                    HomeScreen(
                                        onModelSelect = { model ->
                                            viewModel.onIntent(
                                                RootIntent.SelectModel(
                                                    model
                                                )
                                            )
                                        },
                                        viewModel = homeViewModel
                                    )
                                }
                            }

                            NavigationTab.Analytics -> {
                                if (container != null) {
                                    val analyticsViewModel: AnalyticsViewModel = viewModel(
                                        factory = AnalyticsViewModel.factory(container)
                                    )
                                    AnalyticsScreen(viewModel = analyticsViewModel)
                                }
                            }

                            NavigationTab.Settings -> {
                                val settingsViewModel: SettingsViewModel = viewModel()
                                val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

                                SettingsScreen(
                                    state = settingsState.copy(currentTheme = uiState.currentTheme),
                                    onIntent = { intent ->
                                        settingsViewModel.onIntent(intent)
                                        when (intent) {
                                            is SettingsIntent.SelectTheme -> {
                                                viewModel.onIntent(RootIntent.SelectTheme(intent.theme))
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
        StatusBarBackground(modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun MainScaffold(
    selectedTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    content: @Composable () -> Unit
) {
    val dimensions = LocalDimensions.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = dimensions.navBar.bottomPadding),
                contentAlignment = Alignment.Center
            ) {
                BottomNavigationBar(
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = dimensions.padding.medium)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            content()
        }
    }
}

@Composable
private fun StatusBarBackground(
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(MaterialTheme.colorScheme.secondary)
    )
}