package org.example.berva.core.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(tableName = "ai_providers",
    indices = [Index(value = ["name"], unique = true)])
data class AiProvider (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)