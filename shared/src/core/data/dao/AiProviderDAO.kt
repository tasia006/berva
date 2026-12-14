package org.example.berva.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import org.example.berva.core.data.entity.AiProvider

@Dao
interface AiProviderDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProvider(provider: AiProvider): Long

    @Query("SELECT id FROM ai_providers WHERE name = :name LIMIT 1")
    suspend fun getProviderIdByName(name: String): Long?

    @Transaction
    suspend fun getOrInsertProvider(name: String): Long {
        val existingId = getProviderIdByName(name)
        if (existingId != null) return existingId
        val insertedId = insertProvider(AiProvider(name = name))
        if (insertedId != -1L) return insertedId
        return getProviderIdByName(name) ?: error("Failed to insert or retrieve provider: $name")
    }
}