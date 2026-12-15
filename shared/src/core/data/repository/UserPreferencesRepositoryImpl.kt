package org.example.berva.core.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.example.berva.core.data.storage.KeyValueStorage
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.repository.UserPreferencesRepository
import org.example.berva.core.domain.system.SystemLanguageProvider

class UserPreferencesRepositoryImpl(
    private val storage: KeyValueStorage,
    private val systemLanguage: SystemLanguageProvider
) : UserPreferencesRepository {

    private val _languageFlow = MutableStateFlow(loadLanguage())
    override val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

    override fun saveLanguage(language: AppLanguage) {
        storage.putString(KEY_LANGUAGE, language.code)
        _languageFlow.value = language
    }

    private fun loadLanguage(): AppLanguage {
        AppLanguage.fromTag(storage.getString(KEY_LANGUAGE))?.let { return it }

        val detected = AppLanguage.fromTag(systemLanguage.languageTag()) ?: AppLanguage.ENGLISH
        storage.putString(KEY_LANGUAGE, detected.code)
        return detected
    }

    private companion object {
        const val KEY_LANGUAGE = "language_code"
    }
}