package org.example.berva.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.example.berva.core.data.entity.WaterVolumeGoal
import org.example.berva.core.util.VolumeFormatter

@Dao
interface WaterVolumeGoalDAO {
    @Insert
    suspend fun insertGoal(goal: WaterVolumeGoal)

    @Query("""
        SELECT COALESCE(
            (SELECT goal_liters FROM water_goals WHERE timestamp <= :endOfDayTimestamp ORDER BY timestamp DESC LIMIT 1),
            ${VolumeFormatter.DEFAULT_WATER_LIMIT_LITERS}
        )
    """)
    fun getActiveGoalForDay(endOfDayTimestamp: Long): Flow<Double>

    @Query("""
        SELECT goal_liters FROM water_goals WHERE timestamp <= :endOfDayTimestamp ORDER BY timestamp DESC LIMIT 1
    """)
    suspend fun getActiveGoalForDaySync(endOfDayTimestamp: Long): Double?
}