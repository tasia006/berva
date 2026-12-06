package org.example.berva.home.presentation.state

import androidx.compose.runtime.Immutable

@Immutable
sealed interface HomeState {
    data object Loading : HomeState

    data class Success(
        val displayPercentage: Double,
        val displayWaterVolume: String
    ) : HomeState
}