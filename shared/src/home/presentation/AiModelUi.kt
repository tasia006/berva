package org.example.berva.home.presentation

import org.example.berva.core.domain.model.AiModelType
import org.example.berva.resources.Res
import org.example.berva.resources.ic_chatgpt
import org.example.berva.resources.ic_deepseek
import org.example.berva.resources.ic_gemini
import org.jetbrains.compose.resources.DrawableResource


data class AiModelUi(
    val type: AiModelType,
    val displayName: String,
    val iconRes: DrawableResource,
    val url: String
)

fun AiModelType.toUiModel(): AiModelUi = when (this) {
    AiModelType.DEEPSEEK -> AiModelUi(
        type = this,
        displayName = "DeepSeek",
        iconRes = Res.drawable.ic_deepseek,
        url = this.service.startUrl
    )
    AiModelType.CHATGPT -> AiModelUi(
        type = this,
        displayName = "ChatGPT",
        iconRes = Res.drawable.ic_chatgpt,
        url = this.service.startUrl
    )
    AiModelType.GEMINI -> AiModelUi(
        type = this,
        displayName = "Gemini",
        iconRes = Res.drawable.ic_gemini,
        url = this.service.startUrl
    )
}