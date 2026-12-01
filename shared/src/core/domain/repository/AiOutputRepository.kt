package org.example.berva.core.domain.repository

interface AiOutputRepository {
    suspend fun processAndSaveOutput(json: String)
}