package org.example.berva.ai_chat.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.example.berva.ai_chat.domain.repository.ScriptRepository
import org.example.berva.resources.Res
import kotlin.coroutines.cancellation.CancellationException

class ScriptRepositoryImpl : ScriptRepository {

        override suspend fun getScript(scriptPath: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            Res.readBytes(scriptPath).decodeToString()
        }.onFailure {error ->
            if (error is CancellationException) throw error
        }
    }
}