package org.example.berva.settings.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import org.example.berva.settings.domain.model.AppIcon
import org.example.berva.settings.domain.model.AppIconController
import org.example.berva.settings.domain.model.ICON_SYNC_ENABLED

class AndroidAppIconController(private val context: Context) : AppIconController {
    private val pm get() = context.packageManager

    private val AppIcon.alias get() = when (this) {
        AppIcon.Classic -> "org.example.berva.MainActivityClassic"
        AppIcon.Pink -> "org.example.berva.MainActivityPink"
    }
    private val AppIcon.enabledInManifest get() = this == AppIcon.Classic

    private fun component(icon: AppIcon) = ComponentName(context.packageName, icon.alias)

    private fun isEnabled(icon: AppIcon) = when (pm.getComponentEnabledSetting(component(icon))) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
        else -> icon.enabledInManifest
    }

    private fun setEnabled(icon: AppIcon, enabled: Boolean) = pm.setComponentEnabledSetting(
        component(icon),
        if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP,
    )

    override val isSupported: Boolean get() = ICON_SYNC_ENABLED

    override fun apply(icon: AppIcon) {
        runCatching {
            if (AppIcon.entries.filter(::isEnabled) != listOf(icon)) {
                setEnabled(icon, true)
                AppIcon.entries.filter { it != icon }.forEach { setEnabled(it, false) }
            }
        }.onFailure { Log.w(TAG, "icon switch failed", it) }
    }

    private companion object { const val TAG = "AppIcon" }
}
