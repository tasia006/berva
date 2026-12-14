package org.example.berva.analytics.model

import androidx.compose.runtime.Immutable

@Immutable
data class BarModel (
    val value: Double,
    val maxVal: Double,
    val label: String,
    val isHighlighted: Boolean = false,
    val id: String = label
)