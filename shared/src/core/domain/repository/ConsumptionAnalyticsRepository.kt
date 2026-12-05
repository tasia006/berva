package org.example.berva.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface ConsumptionAnalyticsRepository {

    suspend fun setWaterGoalForToday(goalLiters: Double)
    fun getWaterGoalForToday(): Flow<Double?>
    fun getWaterGoalForDay(timestamp: Long): Flow<Double?>

    fun getTodayProgressPercentage(): Flow<Double?>

    fun getWaterSumForDay(timestamp: Long): Flow<Double?>
    fun getWaterSumForPeriod(startTimestamp: Long, endTimestamp: Long): Flow<Double?>

    fun getWaterSumForModelAndDay(modelName: String, timestamp: Long): Flow<Double?>
    fun getWaterSumForModelAndPeriod(modelName: String,
                                     startTimestamp: Long,
                                     endTimestamp: Long): Flow<Double?>

    fun getEarliestWaterRecordTimestamp(): Flow<Long?>
}