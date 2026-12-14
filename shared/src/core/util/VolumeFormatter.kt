package org.example.berva.core.util

import androidx.compose.runtime.Composable
import org.example.berva.core.domain.model.VolumeUnit
import org.example.berva.resources.Res
import org.example.berva.resources.liters
import org.example.berva.resources.mililiters
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round

object VolumeFormatter {
    const val MIN_WATER_LIMIT_LITERS = 0.02
    const val MAX_WATER_LIMIT_LITERS = 20.0
    const val DEFAULT_WATER_LIMIT_LITERS = 2.0

    @Composable
    fun formatVolume(volumeLiters: Double): String {
        return if (volumeLiters < 0.1) {
            val ml = round(volumeLiters * 1000.0 * 10.0) / 10.0
            "$ml ${stringResource(Res.string.mililiters)}"
        } else {
            val liters = round(volumeLiters * 100.0) / 100.0
            "$liters ${stringResource(Res.string.liters)}"
        }
    }

    @Composable
    fun formatVolumeWithUnit(volumeLiters: Double, unit: VolumeUnit): String {
        return if (unit == VolumeUnit.MILLILITERS) {
            val ml = (volumeLiters * 1000).toInt()
            "$ml ${stringResource(Res.string.mililiters)}"
        } else {
            "$volumeLiters ${stringResource(Res.string.liters)}"
        }
    }
}
