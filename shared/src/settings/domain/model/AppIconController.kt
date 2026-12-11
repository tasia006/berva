package org.example.berva.settings.domain.model

import org.example.berva.core.domain.model.AppTheme

const val ICON_SYNC_ENABLED = true

enum class AppIcon { Classic, Pink }

fun AppTheme.toIcon(): AppIcon = when (this) {
    AppTheme.CLASSIC -> AppIcon.Classic
    AppTheme.PINK -> AppIcon.Pink
}

interface AppIconController {
    val isSupported: Boolean
    fun apply(icon: AppIcon)
}
