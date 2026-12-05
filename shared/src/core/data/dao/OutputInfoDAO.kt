package org.example.berva.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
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

    @Query("""
    SELECT SUM(o.mid_water_vol) 
    FROM outputs_info o
    INNER JOIN ai_models m ON o.model_id = m.id
    WHERE m.name = :modelName 
      AND o.timestamp >= :startOfPeriodTimestamp
      AND o.timestamp <= :endOfPeriodTimestamp
""")
    fun getWaterSumForModelAndPeriod(
        modelName: String,
        startOfPeriodTimestamp: Long,
        endOfPeriodTimestamp: Long
    ): Flow<Double?>

    @Query("SELECT MIN(timestamp) FROM outputs_info")
    fun getEarliestRecordTimestamp(): Flow<Long?>

}