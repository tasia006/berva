package org.example.berva.settings.domain.repository

import org.example.berva.core.presentation.theme.AppTheme
import platform.Foundation.NSUserDefaults

class IosUserPreferencesRepository : UserPreferencesRepository {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getTheme(): AppTheme {
        val themeOrdinal = defaults.integerForKey("app_theme").toInt()
        return AppTheme.entries.getOrElse(themeOrdinal) { AppTheme.CLASSIC }
    }

    override fun saveTheme(theme: AppTheme) {
        defaults.setInteger(theme.ordinal.toLong(), forKey = "app_theme")
    }
}