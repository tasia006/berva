package org.example.berva.core.domain.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.example.berva.core.domain.model.AppLanguage
import platform.Foundation.NSUserDefaults

class IosUserPreferencesRepository : UserPreferencesRepository {
    private val defaults = NSUserDefaults.standardUserDefaults

    private val _languageFlow = MutableStateFlow(getLanguage())
    override val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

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
