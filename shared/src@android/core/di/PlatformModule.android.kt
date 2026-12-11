package org.example.berva.core.di

import org.example.berva.core.data.database.getDatabaseBuilder
import org.example.berva.settings.data.AndroidAppIconController
import org.example.berva.settings.data.AppIconSync
import org.example.berva.settings.domain.model.AppIconController
import org.example.berva.settings.domain.repository.AndroidUserPreferencesRepository
import org.example.berva.settings.domain.repository.UserPreferencesRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule = module {
    single { getDatabaseBuilder(get()) }
    singleOf(::AndroidUserPreferencesRepository) bind UserPreferencesRepository::class
    singleOf(::AndroidAppIconController) bind AppIconController::class
    singleOf(::AppIconSync)
}