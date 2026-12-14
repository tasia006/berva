package org.example.berva.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.berva.core.data.dao.OutputInfoDAO
import org.example.berva.core.data.dao.WaterVolumeGoalDAO
import org.example.berva.core.data.entity.WaterVolumeGoal
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.util.VolumeFormatter
import kotlin.coroutines.cancellation.CancellationException

class ConsumptionAnalyticsRepositoryImpl(
    private val outputInfoDao: OutputInfoDAO,
    private val waterGoalDao: WaterVolumeGoalDAO
) : ConsumptionAnalyticsRepository {

    override suspend fun setWaterGoal(goalLiters: Double, currentTimestamp: Long) {
        runCatching {
            val currentGoal = waterGoalDao.getActiveGoalForDaySync(currentTimestamp)
                ?: VolumeFormatter.DEFAULT_WATER_LIMIT_LITERS
            if (currentGoal != goalLiters) {
                val newGoal = WaterVolumeGoal(
                    goalLiters = goalLiters,
                    timestamp = currentTimestamp
                )
                waterGoalDao.insertGoal(newGoal)
            }
        }.onFailure { error ->
            if (error is CancellationException) throw error
        }
    }

    override fun getWaterGoalForDay(endOfDayTimestamp: Long): Flow<Double> {
        return waterGoalDao.getActiveGoalForDay(endOfDayTimestamp)
    }

    override fun getWaterSumForPeriod(startTimestamp: Long, endTimestamp: Long): Flow<Double?> {
        return outputInfoDao.getWaterSumForPeriod(startTimestamp, endTimestamp).map { it ?: 0.0 }
    }

    override fun getEarliestWaterRecordTimestamp(): Flow<Long?> {
        return outputInfoDao.getEarliestRecordTimestamp()
    }

    override fun getWaterSumPerModelForPeriod(startTimestamp: Long, endTimestamp: Long): Flow<Map<String, Double>> {
        return outputInfoDao.getWaterSumPerModelForPeriod(startTimestamp, endTimestamp)
    }

    override fun getWeeklyWaterSumPerDay(weekStart: Long, weekEnd: Long): Flow<Map<Long, Double>> {
        return outputInfoDao.getWeeklyWaterSumPerDay(weekStart, weekEnd)
    }

}
