package org.example.berva.core.domain.repository

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.model.AppTheme

class AndroidUserPreferencesRepository(context: Context) : UserPreferencesRepository {
    private val prefs = context.getSharedPreferences("berva_settings", Context.MODE_PRIVATE)

    private val _themeFlow = MutableStateFlow(getTheme())
    override val themeFlow: StateFlow<AppTheme> = _themeFlow.asStateFlow()

    override fun getTheme(): AppTheme {
        val themeOrdinal = prefs.getInt("app_theme", AppTheme.CLASSIC.ordinal)
        return AppTheme.entries.getOrElse(themeOrdinal) { AppTheme.CLASSIC }
    }

    override fun saveTheme(theme: AppTheme) {
        prefs.edit { putInt("app_theme", theme.ordinal) }
        _themeFlow.value = theme
    }

    private val _languageFlow = MutableStateFlow(getLanguage())
    override val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

    override fun getLanguage(): AppLanguage {
        if (!prefs.contains("app_language")) {
            return AppLanguage.fromSystemLocale()
        }
        val langOrdinal = prefs.getInt("app_language", AppLanguage.ENGLISH.ordinal)
        return AppLanguage.entries.getOrElse(langOrdinal) { AppLanguage.fromSystemLocale() }
    }

    override fun saveLanguage(language: AppLanguage) {
        prefs.edit { putInt("app_language", language.ordinal) }
        _languageFlow.value = language
    }
}
