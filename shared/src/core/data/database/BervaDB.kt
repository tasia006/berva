package org.example.berva.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import org.example.berva.core.data.dao.AiModelDAO
import org.example.berva.core.data.dao.AiProviderDAO
import org.example.berva.core.data.dao.OutputInfoDAO
import org.example.berva.core.data.dao.WaterVolumeGoalDAO
import org.example.berva.core.data.entity.AiModel
import org.example.berva.core.data.entity.AiProvider
import org.example.berva.core.data.entity.OutputInfo
import org.example.berva.core.data.entity.WaterVolumeGoal

@Database(
    entities = [
        AiProvider::class,
        AiModel::class,
        OutputInfo::class,
        WaterVolumeGoal::class
    ],
    version = 1
)

abstract class BervaDB : RoomDatabase() {
    abstract fun aiProviderDao(): AiProviderDAO
    abstract fun aiModelDao(): AiModelDAO
    abstract fun outputInfoDao(): OutputInfoDAO
    abstract fun waterVolumeGoalDao(): WaterVolumeGoalDAO
}