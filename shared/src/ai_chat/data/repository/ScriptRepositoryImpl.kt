package org.example.berva.ai_chat.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.example.berva.ai_chat.domain.repository.ScriptRepository
import org.example.berva.resources.Res

class ScriptRepositoryImpl : ScriptRepository {
    override suspend fun getScript(scriptPath: String): String = withContext(Dispatchers.IO) {
        Res.readBytes(scriptPath).decodeToString()
    }
}