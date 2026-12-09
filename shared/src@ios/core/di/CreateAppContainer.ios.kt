package org.example.berva.core.di

import org.example.berva.core.data.database.getDatabaseBuilder
import org.example.berva.settings.domain.repository.IosUserPreferencesRepository

fun createAppContainer() = AppContainer(
    getDatabaseBuilder(),
    userPreferencesRepository = IosUserPreferencesRepository()
)