package org.example.berva.core.presentation.locale

import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
actual fun ProvideAppLocale(languageTag: String, content: @Composable () -> Unit) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current

    val configuration = remember(baseConfiguration, languageTag) {
        val locale = Locale.forLanguageTag(languageTag)
        Locale.setDefault(locale)
        Configuration(baseConfiguration).apply { setLocale(locale) }
    }

    val context = remember(baseContext, configuration) {
        val localizedResources = baseContext.createConfigurationContext(configuration).resources
        object : ContextWrapper(baseContext) {
            override fun getResources(): Resources = localizedResources
        }
    }

    CompositionLocalProvider(
        LocalConfiguration provides configuration,
        LocalContext provides context,
        content = content
    )
}