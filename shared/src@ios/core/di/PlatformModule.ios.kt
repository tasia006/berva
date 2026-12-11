package org.example.berva.core.di

import org.example.berva.core.data.database.getDatabaseBuilder
import org.example.berva.settings.data.IosAppIconController
import org.example.berva.settings.domain.model.AppIconController
import org.example.berva.settings.domain.repository.IosUserPreferencesRepository
import org.example.berva.settings.domain.repository.UserPreferencesRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule = module {
    single { getDatabaseBuilder() }
    singleOf(::IosUserPreferencesRepository) bind UserPreferencesRepository::class
    singleOf(::IosAppIconController) bind AppIconController::class
}