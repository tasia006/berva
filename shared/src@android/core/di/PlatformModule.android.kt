package org.example.berva.core.di

import org.example.berva.core.data.database.getDatabaseBuilder
import org.example.berva.core.data.storage.KeyValueStorage
import org.example.berva.core.data.storage.SharedPrefsKeyValueStorage
import org.example.berva.core.data.system.AndroidSystemLanguageProvider
import org.example.berva.core.domain.system.SystemLanguageProvider
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule = module {
    single { getDatabaseBuilder(get()) }
    singleOf(::SharedPrefsKeyValueStorage) bind KeyValueStorage::class
    singleOf(::AndroidSystemLanguageProvider) bind SystemLanguageProvider::class
}