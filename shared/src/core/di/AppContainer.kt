package org.example.berva.core.di

import androidx.room.RoomDatabase
import org.example.berva.ai_chat.data.repository.ScriptRepositoryImpl
import org.example.berva.ai_chat.domain.repository.ScriptRepository
import org.example.berva.core.data.database.BervaDB
import org.example.berva.core.data.database.createBervaDatabase
import org.example.berva.core.data.repository.AiOutputRepositoryImpl
import org.example.berva.core.data.repository.ConsumptionAnalyticsRepositoryImpl
import org.example.berva.core.domain.repository.AiOutputRepository
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.settings.domain.repository.UserPreferencesRepository

// AppContainer is a DI class for the whole app, which keeps
// all the repositories (but initializes each only as it is being called)
class AppContainer(
    private val databaseBuilder: RoomDatabase.Builder<BervaDB>,
    val userPreferencesRepository: UserPreferencesRepository
) {

    private val database: BervaDB by lazy { createBervaDatabase(databaseBuilder) }

    val consumptionAnalyticsRepository: ConsumptionAnalyticsRepository by lazy {
        ConsumptionAnalyticsRepositoryImpl(
            outputInfoDao = database.outputInfoDao(),
            waterGoalDao = database.waterVolumeGoalDao()
        )
    }

    val aiOutputRepository: AiOutputRepository by lazy {
        AiOutputRepositoryImpl(
            providerDao = database.aiProviderDao(),
            modelDao = database.aiModelDao(),
            outputInfoDao = database.outputInfoDao(),
        )
    }

    val scriptRepository: ScriptRepository by lazy { ScriptRepositoryImpl() }
}