package org.example.berva.core.domain.repository

import kotlinx.coroutines.flow.StateFlow
import org.example.berva.core.domain.model.AppLanguage

interface UserPreferencesRepository {
    val languageFlow: StateFlow<AppLanguage>
    fun saveLanguage(language: AppLanguage)
}