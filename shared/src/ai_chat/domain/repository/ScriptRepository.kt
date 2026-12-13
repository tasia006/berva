package org.example.berva.ai_chat.domain.repository

interface ScriptRepository {
//    getScript fetches the script from js-bundle and decodes it to string;
//    suspend allows to run function asynchronously to avoid thread block
    suspend fun getScript(scriptPath: String): Result<String>
}