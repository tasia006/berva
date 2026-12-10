package org.example.berva

import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.home.presentation.HomeViewModel
import org.example.berva.home.presentation.state.HomeState
import org.example.berva.settings.domain.repository.UserPreferencesRepository
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val homeViewModel: HomeViewModel by viewModel()
    private val userPreferencesRepository: UserPreferencesRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            homeViewModel.uiState.value is HomeState.Loading
        }

        setContent {
            App()
        }
    }

    override fun onStop() {
        super.onStop()
        updateAppIconForCurrentTheme()
    }

    private fun updateAppIconForCurrentTheme() {
        val currentTheme = userPreferencesRepository.getTheme()

        val pm = packageManager
        val mainComponent = ComponentName(this, "org.example.berva.MainActivity")
        val pinkComponent = ComponentName(this, "org.example.berva.MainActivityPink")

        val targetMainState = if (currentTheme == AppTheme.CLASSIC) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }

        val targetPinkState = if (currentTheme == AppTheme.PINK) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }

        if (pm.getComponentEnabledSetting(mainComponent) != targetMainState) {
            pm.setComponentEnabledSetting(mainComponent, targetMainState, PackageManager.DONT_KILL_APP)
        }
        if (pm.getComponentEnabledSetting(pinkComponent) != targetPinkState) {
            pm.setComponentEnabledSetting(pinkComponent, targetPinkState, PackageManager.DONT_KILL_APP)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
