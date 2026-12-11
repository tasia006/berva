package org.example.berva.core.domain.repository

import kotlinx.coroutines.flow.Flow
import org.example.berva.core.domain.model.AppLanguage

interface UserPreferencesRepository {

    val languageFlow: Flow<AppLanguage>

    fun getLanguage(): AppLanguage
    fun saveLanguage(language: AppLanguage)
}
