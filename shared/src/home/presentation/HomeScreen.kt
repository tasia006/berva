package org.example.berva.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import org.example.berva.core.domain.model.AiService
import org.example.berva.core.presentation.components.PrimaryButton
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.home.presentation.components.AnimatedVolumeProgressBar
import org.example.berva.home.presentation.components.WaveBackground
import org.example.berva.home.presentation.state.HomeState
import org.example.berva.resources.Res
import org.example.berva.resources.home_bottom_string
import org.example.berva.resources.home_top_string
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun HomeScreen(
    onModelSelect: (AiService) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dimensions = LocalDimensions.current
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val windowSizeClass = adaptiveInfo.windowSizeClass
//    val windowPosture = adaptiveInfo.windowPosture

    val isExpandedWidth = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

// saving value to bundle so that animation doesn't restart with screen rotation
// mutableStateOf allows to redraw elements which use isScreenLoaded with the new value
    var isScreenLoaded by rememberSaveable { mutableStateOf(false) }

// launchedEffect starts as the component appears on the screen
// change of the "key" argument is one more trigger for the function execution,
// since we only need it to run once the app is launched we pass Unit
    LaunchedEffect(Unit) {
        isScreenLoaded = true
    }

    // for future tabletop adaptivity
    // val isTabletop = windowPosture.isTabletop()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        WaveBackground(
            isEntered = isScreenLoaded,
            modifier = Modifier.fillMaxSize()
        )

        when (val state = uiState) {
            is HomeState.Loading -> {
                CircularProgressIndicator(modifier.align(Alignment.Center))
            }

            is HomeState.Success -> {

                if (isExpandedWidth) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            //                    we set screen height as minimum for the scroll to work
                            //                    properly if there's a lot of content
                            .heightIn(min = maxHeight)
                            //                    rememberScrollable allows to save the state of scroll
                            //                    regardless screen rotation
                            .verticalScroll(rememberScrollState())
                            .padding(
                                horizontal = dimensions.paddingLarge,
                                vertical = dimensions.paddingLarge
                            ),
                        horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMedium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TopZone(
                            isStarted = isScreenLoaded,
                            modifier = Modifier.weight(1f),
                            displayVolumeUnit = state.displayVolumeUnit,
                            displayPercentage = state.displayPercentage,
                            displayVolume = state.displayVolume
                        )
                        BottomZone(
                            onModelSelect = onModelSelect,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = maxHeight)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = dimensions.paddingMedium)
                            .padding(
                                top = dimensions.paddingLarge * 2,
                                bottom = dimensions.bottomNavClearance * 1.75f
                            ),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TopZone(
                            isStarted = isScreenLoaded,
                            modifier = Modifier.fillMaxWidth(),
                            displayVolumeUnit = state.displayVolumeUnit,
                            displayPercentage = state.displayPercentage,
                            displayVolume = state.displayVolume
                        )
                        BottomZone(
                            onModelSelect = onModelSelect,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = dimensions.paddingLarge * 1.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopZone(
    isStarted: Boolean,
    modifier: Modifier = Modifier,
    displayVolumeUnit: String,
    displayPercentage: Double,
    displayVolume: Double
) {
    val dimensions = LocalDimensions.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingLarge)
    ) {

        Text(
            text = stringResource(Res.string.home_top_string),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        AnimatedVolumeProgressBar(
            percentage = displayPercentage,
            isStarted = isStarted
        )

        Text(
            text = stringResource(resource = Res.string.home_bottom_string, displayVolume, displayVolumeUnit),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
    }
}
@Composable
private fun BottomZone(
    onModelSelect: (AiService) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalDimensions.current

    val uiModels = remember { AiService.entries.map { it.toUiModel() } }

    Column(
        modifier = modifier.widthIn(max = 480.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingMedium)
    ) {
        uiModels.forEach { modelUi ->
            val isAvailable = modelUi.type == AiService.CHATGPT
            PrimaryButton(
                text = modelUi.displayName,
                onClick = { onModelSelect(modelUi.type) },
                enabled = isAvailable,
                icon = painterResource(modelUi.iconRes),
                iconTint = MaterialTheme.colorScheme.onPrimary,
                elevation = dimensions.elevation,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
