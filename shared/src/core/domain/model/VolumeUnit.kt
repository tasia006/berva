package org.example.berva.core.domain.model

import org.example.berva.resources.Res
import org.example.berva.resources.liters
import org.example.berva.resources.mililiters
import org.jetbrains.compose.resources.StringResource

enum class VolumeUnit(val symbolRes: StringResource) {
    LITERS(Res.string.liters),
    MILLILITERS(Res.string.mililiters)
}