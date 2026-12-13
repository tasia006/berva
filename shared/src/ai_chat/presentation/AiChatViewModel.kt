package org.example.berva.ai_chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.berva.ai_chat.domain.model.AiServiceConfig
import org.example.berva.ai_chat.domain.repository.ScriptRepository
import org.example.berva.ai_chat.presentation.state.AiChatIntent
import org.example.berva.ai_chat.presentation.state.AiChatState
import org.example.berva.core.domain.repository.AiOutputRepository

class AiChatViewModel(
    private val service : AiServiceConfig,
    private val scriptRepository: ScriptRepository,
    private val aiOutputRepository: AiOutputRepository
) : ViewModel() {

    //    private variable which keeps the current state and changes whenever state does
    //    MutableStateFlow notifies all the subscribers whenever value changes
    private val _uiState = MutableStateFlow<AiChatState>(AiChatState.Loading)

    //    a way to access the state variable
    val uiState: StateFlow<AiChatState> = _uiState.asStateFlow()

    //    loading script first things first when class is being initialized
    init {
        loadScript()
    }

    //    how to handle different events
    fun onIntent(intent: AiChatIntent) {
        when (intent) {
            is AiChatIntent.MessageReceived -> handleMessage(intent.json)
        }
    }

    private fun loadScript() {
        viewModelScope.launch {

            _uiState.value = AiChatState.Loading

            scriptRepository.getScript(service.scriptPath)
            _uiState.value = scriptRepository.getScript(service.scriptPath).fold(
                onSuccess = { text -> AiChatState.Success(text) },
                onFailure = { error -> AiChatState.Error(error.message ?: "error") }
            )
        }
    }

    private fun handleMessage(json: String) {
        viewModelScope.launch {
            runCatching {
                aiOutputRepository.processAndSaveOutput(json)
            }.onFailure { error ->
                println("[AiChatViewModel] Failed to parse/save AI output: ${error.message}")
            }
        }
    }
}