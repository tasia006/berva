package org.example.berva.core.domain.model

enum class VolumeUnit(private val factorPerLiter: Double) {
    LITERS(1.0),
    MILLILITERS(1000.0);

    fun toLiters(value: Double): Double = value / factorPerLiter
    fun fromLiters(liters: Double): Double = liters * factorPerLiter
}