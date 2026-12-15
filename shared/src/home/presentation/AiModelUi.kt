package org.example.berva.home.presentation

import androidx.compose.runtime.Immutable
import org.example.berva.ai_chat.domain.model.AiService
import org.example.berva.resources.Res
import org.example.berva.resources.ic_chatgpt
import org.example.berva.resources.ic_deepseek
import org.example.berva.resources.ic_gemini
import org.jetbrains.compose.resources.DrawableResource

@Immutable
data class AiModelUi(
    val type: AiService,
    val displayName: String,
    val iconRes: DrawableResource,
    val url: String
)

// mapping with the use of extension function to keep the
// structure but separate responsibility
fun AiService.toUiModel(): AiModelUi = when (this) {
    AiService.DEEPSEEK -> AiModelUi(
        type = this,
        displayName = "DeepSeek",
        iconRes = Res.drawable.ic_deepseek,
        url = this.service.startUrl
    )
    AiService.CHATGPT -> AiModelUi(
        type = this,
        displayName = "ChatGPT",
        iconRes = Res.drawable.ic_chatgpt,
        url = this.service.startUrl
    )
    AiService.GEMINI -> AiModelUi(
        type = this,
        displayName = "Gemini",
        iconRes = Res.drawable.ic_gemini,
        url = this.service.startUrl
    )
}