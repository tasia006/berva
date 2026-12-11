package org.example.berva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.example.berva.home.presentation.HomeViewModel
import org.example.berva.home.presentation.state.HomeState
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val homeViewModel: HomeViewModel by viewModel()
//    private val userPreferencesRepository: UserPreferencesRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
//        val currentTheme = userPreferencesRepository.getTheme()
//        applySplashTheme(currentTheme)
//
//        val splashScreen = installSplashScreen()
//
//        super.onCreate(savedInstanceState)
//        setupTransparentEdgeToEdge()
//
//        lifecycleScope.launch {
//            repeatOnLifecycle(Lifecycle.State.STARTED) {
//                userPreferencesRepository.themeFlow.collect { applySplashTheme(it) }
//            }
//        }

//        splashScreen.setKeepOnScreenCondition {
//            homeViewModel.uiState.value is HomeState.Loading
//        }
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        setupTransparentEdgeToEdge()

        splashScreen.setKeepOnScreenCondition {
            homeViewModel.uiState.value is HomeState.Loading
        }

//        setContent is a function which transfers android window management to jetpack compose
        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
