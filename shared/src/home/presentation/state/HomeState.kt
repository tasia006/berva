package org.example.berva.home.presentation.state

sealed interface HomeState {
    data object Loading : HomeState

    data class Success(
        val displayVolumeUnit: String,
        val displayPercentage: Double,
        val displayVolume: Double
    ) : HomeState
}