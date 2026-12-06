package org.example.berva.core.util

import kotlin.math.round

object VolumeFormatter {

    fun formatVolume(volumeLiters: Double): String {
        return if (volumeLiters < 0.1) {
            val ml = round(volumeLiters * 1000.0 * 10.0) / 10.0
            "$ml mL"
        } else {
            val liters = round(volumeLiters * 100.0) / 100.0
            "$liters L"
        }
    }
}