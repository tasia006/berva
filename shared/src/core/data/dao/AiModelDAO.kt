package org.example.berva.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import org.example.berva.core.data.entity.AiModel

@Dao
interface AiModelDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertModel(model: AiModel): Long

    @Query("SELECT id FROM ai_models WHERE name = :name LIMIT 1")
    suspend fun getModelIdByName(name: String): Long?

    @Transaction
    suspend fun getOrInsertModel(providerId: Long, name: String): Long {
        val existingId = getModelIdByName(name)
        if (existingId != null) return existingId
        val insertedId = insertModel(AiModel(providerId = providerId, name = name))
        if (insertedId != -1L) return insertedId
        return getModelIdByName(name) ?: error("Failed to insert or retrieve model: $name")
    }
}