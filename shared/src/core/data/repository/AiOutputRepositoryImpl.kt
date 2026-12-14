package org.example.berva.core.data.repository

import kotlinx.serialization.json.Json
import org.example.berva.core.data.dao.AiModelDAO
import org.example.berva.core.data.dao.AiProviderDAO
import org.example.berva.core.data.dao.OutputInfoDAO
import org.example.berva.core.data.dto.AiResponsePayloadDto
import org.example.berva.core.data.entity.OutputInfo
import org.example.berva.core.domain.repository.AiOutputRepository
import kotlin.coroutines.cancellation.CancellationException

class AiOutputRepositoryImpl(
    private val providerDao: AiProviderDAO,
    private val modelDao: AiModelDAO,
    private val outputInfoDao: OutputInfoDAO
) : AiOutputRepository {
    private val jsonParser = Json { ignoreUnknownKeys = true }

    override suspend fun processAndSaveOutput(json: String) {

        runCatching{
            val payload = jsonParser.decodeFromString<AiResponsePayloadDto>(json)

            val providerName = payload.provider.lowercase()
            val providerId = providerDao.getOrInsertProvider(providerName)

            val modelName = payload.model.lowercase()
            val modelId = modelDao.getOrInsertModel(providerId, modelName)

            val water = payload.waterConsumption
            val outputInfo = OutputInfo(
                modelId = modelId,
                outputTokens = payload.tokens,
                latencyMs = payload.latencyMs,
                minWaterVol = water?.min ?: 0.0,
                maxWaterVol = water?.max ?: 0.0,
                midWaterVol = water?.mean ?: 0.0,
                timestamp = payload.timestamp
            )

            outputInfoDao.insertOutput(outputInfo)

        }.onFailure { error ->
            if (error is CancellationException) throw error
        }

    }
}