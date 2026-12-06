package org.example.berva.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.MapColumn
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.example.berva.core.data.entity.OutputInfo

@Dao
interface OutputInfoDAO {
    @Insert
    suspend fun insertOutput(output: OutputInfo)

    @Query("""
    SELECT SUM(mid_water_vol) 
    FROM outputs_info 
    WHERE timestamp >= :startOfPeriodTimestamp AND timestamp <= :endOfPeriodTimestamp
""")
    fun getWaterSumForPeriod(
        startOfPeriodTimestamp: Long,
        endOfPeriodTimestamp: Long
    ): Flow<Double?>

    @Query("SELECT MIN(timestamp) FROM outputs_info")
    fun getEarliestRecordTimestamp(): Flow<Long?>

    @Query("""
    SELECT 
        m.name AS modelName, 
        COALESCE(SUM(o.mid_water_vol), 0.0) AS totalWater
    FROM ai_models m
    LEFT JOIN outputs_info o ON m.id = o.model_id 
        AND o.timestamp >= :startTimestamp 
        AND o.timestamp <= :endTimestamp
    GROUP BY m.id
""")
    fun getWaterSumPerModelForPeriod(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<Map<@MapColumn(columnName = "modelName") String, @MapColumn(columnName = "totalWater") Double>>

    @Query("""
    SELECT 
        (o.timestamp - :weekStart) / 86400000 AS dayIndex,
        SUM(o.mid_water_vol) AS totalWater
    FROM outputs_info o
    WHERE o.timestamp >= :weekStart AND o.timestamp <= :weekEnd
    GROUP BY dayIndex
""")
    fun getWeeklyWaterSumPerDay(
        weekStart: Long,
        weekEnd: Long
    ): Flow<Map<@MapColumn(columnName = "dayIndex") Long, @MapColumn(columnName = "totalWater") Double>>

}