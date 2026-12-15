package org.example.berva.core.di

import org.example.berva.ai_chat.data.repository.ScriptRepositoryImpl
import org.example.berva.ai_chat.domain.repository.ScriptRepository
import org.example.berva.ai_chat.presentation.AiChatViewModel
import org.example.berva.analytics.presentation.AnalyticsViewModel
import org.example.berva.core.data.database.BervaDB
import org.example.berva.core.data.database.createBervaDatabase
import org.example.berva.core.data.repository.AiOutputRepositoryImpl
import org.example.berva.core.data.repository.ConsumptionAnalyticsRepositoryImpl
import org.example.berva.core.data.repository.UserPreferencesRepositoryImpl
import org.example.berva.core.domain.model.AiService
import org.example.berva.core.domain.repository.AiOutputRepository
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.domain.repository.UserPreferencesRepository
import org.example.berva.home.presentation.HomeViewModel
import org.example.berva.root.presentation.RootViewModel
import org.example.berva.settings.presentation.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module


val appModule = module {
    // fetches RoomDatabase.Builder<BervaDB>
    single { createBervaDatabase(get()) }

//    registering DB DAOs
    single { get<BervaDB>().outputInfoDao() }
    single { get<BervaDB>().waterVolumeGoalDao() }
    single { get<BervaDB>().aiProviderDao() }
    single { get<BervaDB>().aiModelDao() }

    // "singleOf" allows koin to look at the repository implenetation
    //  constructor and automatically passes the needed values (DAOs)

//    "bind" ties interface to its implementation - when interface is being called,
//    methods from implemetation class are being passed automatically
    singleOf(::ConsumptionAnalyticsRepositoryImpl) bind ConsumptionAnalyticsRepository::class
    singleOf(::AiOutputRepositoryImpl) bind AiOutputRepository::class
    singleOf(::ScriptRepositoryImpl) bind ScriptRepository::class
    singleOf(::UserPreferencesRepositoryImpl) bind UserPreferencesRepository::class

//    "viewmodelOf" looks which repositories are requiered for each viewmodel
//    and passes corresponding ones (from those singleOf created upper)
    viewModelOf(::HomeViewModel)
    viewModelOf(::AnalyticsViewModel)
    viewModelOf(::RootViewModel)
    viewModelOf(::SettingsViewModel)
    viewModel { (aiModel: AiService) ->
        AiChatViewModel(
            service = aiModel.service,
            scriptRepository = get(),
            aiOutputRepository = get()
        )
    }
}