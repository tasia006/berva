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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.berva.core.domain.model.AiService
import org.example.berva.core.presentation.components.ErrorDialog
import org.example.berva.core.presentation.components.PrimaryButton
import org.example.berva.core.presentation.components.ScreenLoadingIndicator
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.core.util.VolumeFormatter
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
            is HomeState.Loading -> {
                ScreenLoadingIndicator()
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
                                horizontal = dimensions.padding.large,
                                vertical = dimensions.padding.large
                            ),
                        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TopZone(
                            modifier = Modifier.weight(1f),
                            consumedVolume = state.consumedVolume,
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
                                bottom = dimensions.navBar.clearance
                            ),
                        verticalArrangement = Arrangement.SpaceAround,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TopZone(
                            modifier = Modifier.fillMaxWidth(),
                            consumedVolume = state.consumedVolume,
                            displayPercentage = state.displayPercentage
                        )
                        BottomZone(
                            onModelSelect = onModelSelect,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            is HomeState.Error -> {
                var showDialog by rememberSaveable { mutableStateOf(true) }
                if (showDialog) {
                    ErrorDialog(
                        message = state.message,
                        onDismiss = { showDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopZone(
    modifier: Modifier = Modifier,
    consumedVolume: Double,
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
            text = stringResource(
                resource = Res.string.home_bottom_string,
                VolumeFormatter.formatVolume(consumedVolume)
            ),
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
        modifier = modifier.widthIn(max = dimensions.maxFormWidth),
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
