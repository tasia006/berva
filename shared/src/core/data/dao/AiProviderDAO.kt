package org.example.berva.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.example.berva.core.data.entity.AiProvider

@Dao
interface AiProviderDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProvider(provider: AiProvider): Long

    @Query("SELECT id FROM ai_providers WHERE name = :name LIMIT 1")
    suspend fun getProviderIdByName(name: String): Long?
}