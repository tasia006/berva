package org.example.berva

import androidx.compose.ui.window.ComposeUIViewController
import org.example.berva.core.di.initKoin

private val koinInitialized = initKoin()

fun ViewController() = ComposeUIViewController { App() }