package org.example.berva.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.example.berva.core.data.dao.OutputInfoDAO
import org.example.berva.core.data.dao.WaterVolumeGoalDAO
import org.example.berva.core.data.entity.WaterVolumeGoal
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.util.TimestampUtils.endOfDay
import org.example.berva.core.util.TimestampUtils.startOfDay
import kotlin.time.Clock

class ConsumptionAnalyticsRepositoryImpl(
    private val outputInfoDao: OutputInfoDAO,
    private val waterGoalDao: WaterVolumeGoalDAO
) : ConsumptionAnalyticsRepository {

    override suspend fun setWaterGoalForToday(goalLiters: Double) {
        val newGoal = WaterVolumeGoal(
            goalLiters = goalLiters,
            timestamp = Clock.System.now().toEpochMilliseconds()
        )
        waterGoalDao.insertGoal(newGoal)
    }

    override fun getWaterGoalForToday(): Flow<Double?> {
        val now = Clock.System.now().toEpochMilliseconds()
        return getWaterGoalForDay(endOfDay(now))
    }

    override fun getWaterGoalForDay(timestamp: Long): Flow<Double?> {
        return waterGoalDao.getActiveGoalForDay(endOfDay(timestamp)).map { it ?: 2.0 }
    }

    override fun getTodayProgressPercentage(): Flow<Double?> {
        val now = Clock.System.now().toEpochMilliseconds()
//        combine observes multiple flows and if any of them have a new value
//        lambda is being executed
        return combine(
            getWaterSumForDay(now),
            getWaterGoalForToday()
        ) { usedWaterLiters, goalLiters ->

            val used = usedWaterLiters ?: 0.0
            val goal = goalLiters ?: 2.0

            if (goal == 0.0) 0.0
            else (used / goal)
        }
    }

    override fun getWaterSumForDay(timestamp: Long): Flow<Double?> {
        return getWaterSumForPeriod(startOfDay(timestamp), endOfDay(timestamp)).map { it ?: 0.0 }
    }

    override fun getWaterSumForPeriod(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<Double?> {
        return outputInfoDao.getWaterSumForPeriod(startTimestamp, endTimestamp).map { it ?: 0.0 }
    }

    override fun getWaterSumForModelAndDay(
        modelName: String,
        timestamp: Long
    ): Flow<Double?> {
        return getWaterSumForModelAndPeriod(modelName, startOfDay(timestamp), endOfDay(timestamp))
    }

    override fun getWaterSumForModelAndPeriod(
        modelName: String,
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<Double?> {
        return outputInfoDao.getWaterSumForModelAndPeriod(modelName, startTimestamp, endTimestamp).map { it ?: 0.0 }
    }

    override fun getEarliestWaterRecordTimestamp(): Flow<Long?> {
        return outputInfoDao.getEarliestRecordTimestamp()
    }

}