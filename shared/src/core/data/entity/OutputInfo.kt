package org.example.berva.core.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "outputs_info",
    foreignKeys = [
        ForeignKey(
            entity = AiModel::class,
            parentColumns = ["id"],
            childColumns = ["model_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["model_id"]),
        Index(value = ["timestamp"])])

data class OutputInfo (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "model_id")
    val modelId: Long,

    @ColumnInfo(name = "output_tokens")
    val outputTokens: Int,

    @ColumnInfo(name = "latency_ms")
    val latencyMs: Long,

    @ColumnInfo(name = "min_water_vol")
    val minWaterVol: Double,

    @ColumnInfo(name = "max_water_vol")
    val maxWaterVol: Double,

    @ColumnInfo(name = "mid_water_vol")
    val midWaterVol: Double,

    val timestamp: Long
)