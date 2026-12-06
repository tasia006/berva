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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.berva.core.domain.model.AiService
import org.example.berva.core.presentation.components.PrimaryButton
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.core.util.isExpandedWidth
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
    val isExpandedWidth = isExpandedWidth

// saving value to bundle so that animation doesn't restart with screen rotation
// mutableStateOf allows to redraw elements which use isScreenLoaded with the new value
//    var isScreenLoaded by rememberSaveable { mutableStateOf(false) }

// launchedEffect starts as the component appears on the screen
// change of the "key" argument is one more trigger for the function execution,
// since we only need it to run once the app is launched we pass Unit
//    LaunchedEffect(Unit) {
//        isScreenLoaded = true
//    }

    // for future tabletop adaptivity
    // val isTabletop = windowPosture.isTabletop()

    val isSuccess = uiState is HomeState.Success

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        WaveBackground(
            isEntered = isSuccess,
            modifier = Modifier.fillMaxSize()
        )

        when (val state = uiState) {
            is HomeState.Loading -> { }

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
                                horizontal = dimensions.padding.large,
                                vertical = dimensions.padding.large
                            ),
                        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TopZone(
                            modifier = Modifier.weight(1f),
                            displayWaterVolume = state.displayWaterVolume,
                            displayPercentage = state.displayPercentage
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
                            .padding(horizontal = dimensions.padding.medium)
                            .padding(
//                                top = dimensions.padding.small,
                                bottom = dimensions.navBar.clearance
                            ),
                        verticalArrangement = Arrangement.SpaceAround,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TopZone(
                            modifier = Modifier.fillMaxWidth(),
                            displayWaterVolume = state.displayWaterVolume,
                            displayPercentage = state.displayPercentage
                        )
                        BottomZone(
                            onModelSelect = onModelSelect,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopZone(
    modifier: Modifier = Modifier,
    displayWaterVolume: String,
    displayPercentage: Double
) {
    val dimensions = LocalDimensions.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.large)
    ) {

        Text(
            text = stringResource(Res.string.home_top_string),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        AnimatedVolumeProgressBar(
            percentage = displayPercentage
        )

        Text(
            text = stringResource(resource = Res.string.home_bottom_string, displayWaterVolume),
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
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.medium)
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
