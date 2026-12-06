package org.example.berva.analytics.model

import androidx.compose.runtime.Immutable

@Immutable
data class BarModel (
    val value: Double,
    val displayValue: String,
    val label: String,
    val isHighlighted: Boolean = false
)