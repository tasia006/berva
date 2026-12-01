package org.example.berva.core.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index
@Entity(tableName = "ai_models",
        foreignKeys = [
            ForeignKey(
                entity = AiProvider::class,
                parentColumns = ["id"],
                childColumns = ["provider_id"],
                onDelete = ForeignKey.CASCADE
            )
        ],
    indices =
        [Index(value = ["name"], unique = true),
        Index(value = ["provider_id"])],
)
data class AiModel (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    @ColumnInfo(name = "provider_id")
    val providerId: Long,
    val name: String
)