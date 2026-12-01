package org.example.berva.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.example.berva.core.data.entity.AiModel

@Dao
interface AiModelDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertModel(model: AiModel): Long

    @Query("SELECT id FROM ai_models WHERE name = :name LIMIT 1")
    suspend fun getModelIdByName(name: String): Long?
}