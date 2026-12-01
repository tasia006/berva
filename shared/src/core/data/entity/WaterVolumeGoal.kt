package org.example.berva.core.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "water_goals",
    indices = [Index(value = ["timestamp"])]
)
data class WaterVolumeGoal (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "goal_liters")
    val goalLiters: Double = 2.0,

    val timestamp: Long
)