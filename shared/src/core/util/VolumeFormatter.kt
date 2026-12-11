package org.example.berva.core.util

import androidx.compose.runtime.Composable
import org.example.berva.resources.Res
import org.example.berva.resources.liters
import org.example.berva.resources.mililiters
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round

object VolumeFormatter {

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
}
