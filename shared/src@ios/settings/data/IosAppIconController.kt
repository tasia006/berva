package org.example.berva.settings.data

import org.example.berva.settings.domain.model.AppIcon
import org.example.berva.settings.domain.model.AppIconController

class IosAppIconController : AppIconController {
    override val isSupported: Boolean = false
    override fun apply(icon: AppIcon) {}
}
