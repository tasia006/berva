package org.example.berva.core.presentation.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSUserDefaults

private val LocalAppLanguageTag = staticCompositionLocalOf { "" }

@Composable
actual fun ProvideAppLocale(languageTag: String, content: @Composable () -> Unit) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(languageTag), forKey = "AppleLanguages")
    CompositionLocalProvider(LocalAppLanguageTag provides languageTag, content = content)
}