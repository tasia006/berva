package org.example.berva.core.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.DayOfWeek

interface ConsumptionAnalyticsRepository {

    suspend fun setWaterGoal(goalLiters: Double, currentTimestamp: Long)
    fun getWaterGoalForDay(endOfDayTimestamp: Long): Flow<Double>

    fun getWaterSumForPeriod(startTimestamp: Long, endTimestamp: Long): Flow<Double?>

    fun getEarliestWaterRecordTimestamp(): Flow<Long?>

    fun getWaterSumPerModelForPeriod(startTimestamp: Long, endTimestamp: Long): Flow<Map<String, Double>>

    fun getWeeklyWaterSumPerDay(weekStart: Long, weekEnd: Long): Flow< Map<DayOfWeek, Double > >
}