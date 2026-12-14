package org.example.berva.core.domain.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.model.AppTheme
import platform.Foundation.NSUserDefaults

class IosUserPreferencesRepository : UserPreferencesRepository {
    private val defaults = NSUserDefaults.standardUserDefaults

    private val _themeFlow = MutableStateFlow(getTheme())
    override val themeFlow: StateFlow<AppTheme> = _themeFlow.asStateFlow()

    private val _languageFlow = MutableStateFlow(getLanguage())
    override val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

    override fun getTheme(): AppTheme {
        val themeOrdinal = defaults.integerForKey("app_theme").toInt()
        return AppTheme.entries.getOrElse(themeOrdinal) { AppTheme.CLASSIC }
    }

    override fun saveTheme(theme: AppTheme) {
        defaults.setInteger(theme.ordinal.toLong(), forKey = "app_theme")
        _themeFlow.value = theme
    }

    override fun getLanguage(): AppLanguage {
        if (defaults.objectForKey("app_language") == null) {
            return AppLanguage.fromSystemLocale()
        }
        val langOrdinal = defaults.integerForKey("app_language").toInt()
        return AppLanguage.entries.getOrElse(langOrdinal) { AppLanguage.fromSystemLocale() }
    }

    override fun saveLanguage(language: AppLanguage) {
        defaults.setInteger(language.ordinal.toLong(), forKey = "app_language")
        _languageFlow.value = language
    }
}
