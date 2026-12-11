package org.example.berva

import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import org.example.berva.core.domain.model.AppTheme

fun ComponentActivity.applySplashTheme(theme: AppTheme) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val res = if (theme == AppTheme.PINK) R.style.Theme_App_Starting_Pink
                  else R.style.Theme_App_Starting
        splashScreen.setSplashScreenTheme(res)
    }
}

fun ComponentActivity.setupTransparentEdgeToEdge() {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.auto(
            Color.TRANSPARENT,
            Color.TRANSPARENT
        ),
        navigationBarStyle = SystemBarStyle.auto(
            Color.TRANSPARENT,
            Color.TRANSPARENT
        )
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isNavigationBarContrastEnforced = false
    }
}
