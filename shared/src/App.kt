package org.example.berva

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.painterResource

import org.example.berva.resources.Res
import org.example.berva.resources.compose_multiplatform
import org.example.berva.ui.screens.RootScreen
import org.example.berva.ui.theme.AppTheme

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    AppTheme {
        RootScreen()

    }
}
