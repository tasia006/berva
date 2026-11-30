package org.example.berva.ai_chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.berva.ai_chat.domain.model.AiModel
import org.example.berva.resources.Res

class AiChatViewModel(private val service: AiModel) : ViewModel() {
    private val _script = MutableStateFlow<String?>(null)
    val script = _script.asStateFlow()

    init {
//        coroutine to read file
        viewModelScope.launch {
            _script.value = Res.readBytes(service.scriptPath).decodeToString()
        }
    }

    fun onMessageReceived(json: String) {
        println(json)
    }
}