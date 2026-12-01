package org.example.berva.ai_chat.data.repository

import org.example.berva.ai_chat.domain.repository.ScriptRepository
import org.example.berva.resources.Res

class ScriptRepositoryImpl : ScriptRepository {
    override suspend fun getScript(scriptPath: String): String {
        return Res.readBytes(scriptPath).decodeToString()
    }
}