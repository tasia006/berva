package org.example.berva.core.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AiResponsePayloadDto(
    val provider: String,
    val model: String,
    val tokens: Int = 0,
    val latencyMs: Long = 0,
    val waterConsumption: WaterConsumptionDto? = null,
    val timestamp: Long
)

@Serializable
data class WaterConsumptionDto(
    val min: Double = 0.0,
    val max: Double = 0.0,
    val mean: Double = 0.0
)