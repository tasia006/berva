package org.example.berva.settings.domain.repository

import org.example.berva.core.presentation.theme.AppTheme

interface UserPreferencesRepository {
    fun getTheme(): AppTheme
    fun saveTheme(theme: AppTheme)
}