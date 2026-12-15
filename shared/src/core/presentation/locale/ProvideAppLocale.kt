package org.example.berva.core.presentation.locale

import androidx.compose.runtime.Composable

@Composable
expect fun ProvideAppLocale(languageTag: String, content: @Composable () -> Unit)