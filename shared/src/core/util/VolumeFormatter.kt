package org.example.berva.core.util

import androidx.compose.runtime.Composable
import org.example.berva.core.domain.model.VolumeUnit
import org.example.berva.resources.Res
import org.example.berva.resources.liters
import org.example.berva.resources.mililiters
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round
import kotlin.math.roundToInt

val VolumeUnit.symbolRes: StringResource
    get() = when (this) {
        VolumeUnit.LITERS -> Res.string.liters
        VolumeUnit.MILLILITERS -> Res.string.mililiters
    }

@Composable
fun formatVolume(volumeLiters: Double): String {
    return if (volumeLiters < 0.1) {
        val ml = round(VolumeUnit.MILLILITERS.fromLiters(volumeLiters) * 10.0) / 10.0
        "$ml ${stringResource(VolumeUnit.MILLILITERS.symbolRes)}"
    } else {
        val liters = round(volumeLiters * 100.0) / 100.0
        "$liters ${stringResource(VolumeUnit.LITERS.symbolRes)}"
    }
}

@Composable
fun formatVolumeWithUnit(volumeLiters: Double, unit: VolumeUnit): String {
    return when (unit) {
        VolumeUnit.MILLILITERS -> {
            val ml = unit.fromLiters(volumeLiters).roundToInt()
            "$ml ${stringResource(unit.symbolRes)}"
        }
        VolumeUnit.LITERS -> {
            val liters = round(volumeLiters * 100.0) / 100.0
            "$liters ${stringResource(unit.symbolRes)}"
        }
    }
}