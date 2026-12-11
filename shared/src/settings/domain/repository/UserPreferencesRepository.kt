package org.example.berva.settings.domain.repository

import kotlinx.coroutines.flow.Flow
import org.example.berva.core.domain.model.AppLanguage

interface UserPreferencesRepository {

//    val themeFlow: Flow<AppTheme>

//    fun getTheme(): AppTheme
//    fun saveTheme(theme: AppTheme)

    val languageFlow: Flow<AppLanguage>

    fun getLanguage(): AppLanguage
    fun saveLanguage(language: AppLanguage)
}