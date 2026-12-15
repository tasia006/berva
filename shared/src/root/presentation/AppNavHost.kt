package org.example.berva.root.presentation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.berva.ai_chat.domain.model.AiService
import org.example.berva.ai_chat.presentation.AiChatScreen
import org.example.berva.ai_chat.presentation.AiChatViewModel
import org.example.berva.core.presentation.theme.AppAnimation
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AppNavHost(
    rootNavController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = rootNavController,
            startDestination = Screen.MainTabs,
            modifier = Modifier.fillMaxSize()
        ) {
            composable<Screen.MainTabs> {
                RootScreen(
                    onModelSelect = { model ->
                        rootNavController.navigate(Screen.AiChat(model.name))
                    }
                )
            }

            composable<Screen.AiChat>(
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = AppAnimation.ChatModal
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = AppAnimation.ChatModal
                    )
                }
            ) { backStackEntry ->
                val route: Screen.AiChat = backStackEntry.toRoute()
                val aiModel = AiService.valueOf(route.modelName)
                val chatViewModel: AiChatViewModel = koinViewModel(
                    key = aiModel.name,
                    parameters = { parametersOf(aiModel) }
                )

                AiChatScreen(
                    modelType = aiModel,
                    viewModel = chatViewModel,
                    onBackClick = { rootNavController.popBackStack() }
                )
            }
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(MaterialTheme.colorScheme.secondary)
                .align(Alignment.TopCenter)
        )
    }
}