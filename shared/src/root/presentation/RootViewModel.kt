package org.example.berva.root.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.repository.UserPreferencesRepository

class RootViewModel(
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    val language: StateFlow<AppLanguage> = userPreferencesRepository.languageFlow
}