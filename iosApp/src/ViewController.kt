package org.example.berva

import androidx.compose.ui.window.ComposeUIViewController
import org.example.berva.core.di.createAppContainer

private val container = createAppContainer()

fun ViewController() = ComposeUIViewController { App(container) }
