package org.example.berva.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface ConsumptionAnalyticsRepository {

    suspend fun setWaterGoalForToday(goalLiters: Double)
    fun getWaterGoalForToday(): Flow<Double?>
    fun getWaterGoalForDay(endOfDayTimestamp: Long): Flow<Double?>

    fun getTodayProgressPercentage(): Flow<Double?>

    fun getWaterSumForDay(endOfDayTimestamp: Long): Flow<Double?>
    fun getWaterSumForPeriod(startTimestamp: Long, endTimestamp: Long): Flow<Double?>

    fun getWaterSumForModelAndDay(modelName: String, endOfDayTimestamp: Long): Flow<Double?>
    fun getWaterSumForModelAndPeriod(modelName: String,
                                     startTimestamp: Long,
                                     endTimestamp: Long): Flow<Double?>
}