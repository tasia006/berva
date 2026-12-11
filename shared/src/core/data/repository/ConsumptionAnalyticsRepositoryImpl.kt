package org.example.berva.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.toLocalDateTime
import org.example.berva.core.data.dao.OutputInfoDAO
import org.example.berva.core.data.dao.WaterVolumeGoalDAO
import org.example.berva.core.data.entity.WaterVolumeGoal
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.util.TimestampUtils.zone
import kotlin.time.Instant

class ConsumptionAnalyticsRepositoryImpl(
    private val outputInfoDao: OutputInfoDAO,
    private val waterGoalDao: WaterVolumeGoalDAO
) : ConsumptionAnalyticsRepository {

    override suspend fun setWaterGoal(goalLiters: Double, currentTimestamp: Long) {
        val newGoal = WaterVolumeGoal(
            goalLiters = goalLiters,
            timestamp = currentTimestamp
        )
        waterGoalDao.insertGoal(newGoal)
    }

    override fun getWaterGoalForDay(endOfDayTimestamp: Long): Flow<Double?> {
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
        return outputInfoDao.getWeeklyWaterSumPerDay(weekStart, weekEnd).map { rawMap ->
            val zone = zone()
            val resultMap = mutableMapOf<Long, Double>()
            rawMap.forEach { (timestamp, waterVolume) ->
                val dayIndex = Instant.fromEpochMilliseconds(timestamp)
                    .toLocalDateTime(zone)
                    .date
                    .dayOfWeek.ordinal.toLong()
                resultMap[dayIndex] = (resultMap[dayIndex] ?: 0.0) + waterVolume
            }
            resultMap
        }
    }

}