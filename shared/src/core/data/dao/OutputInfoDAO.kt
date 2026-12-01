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

    @Query("SELECT SUM(mid_water_ml) FROM outputs_info WHERE timestamp >= :startOfDayTimestamp")
    fun getTodayWaterSum(startOfDayTimestamp: Long): Flow<Double?>

    @Query("""
    SELECT SUM(mid_water_ml) 
    FROM outputs_info 
    WHERE timestamp >= :startOfDayTimestamp AND timestamp <= :endOfDayTimestamp
""")
    fun getWaterSumForDay(
        startOfDayTimestamp: Long,
        endOfDayTimestamp: Long
    ): Flow<Double?>

    @Query("""
    SELECT SUM(o.mid_water_ml) 
    FROM outputs_info o
    INNER JOIN ai_models m ON o.model_id = m.id
    WHERE m.name = :modelName 
      AND o.timestamp >= :startOfDayTimestamp 
      AND o.timestamp <= :endOfDayTimestamp
""")
    fun getWaterSumForModelNameAndDay(
        modelName: String,
        startOfDayTimestamp: Long,
        endOfDayTimestamp: Long
    ): Flow<Double?>

}