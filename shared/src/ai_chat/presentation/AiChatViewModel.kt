package org.example.berva.ai_chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.berva.ai_chat.domain.model.AiServiceConfig
import org.example.berva.ai_chat.domain.repository.ScriptRepository
import org.example.berva.ai_chat.presentation.state.AiChatIntent
import org.example.berva.ai_chat.presentation.state.AiChatState
import org.example.berva.core.di.AppContainer
import org.example.berva.core.domain.model.AiService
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

            try {
                val script = scriptRepository.getScript(service.scriptPath)
                _uiState.value = AiChatState.Success(script)
            } catch (e: Exception) {
//                TODO: create an informational pop-up
                _uiState.value = AiChatState.Error(e.message ?: "failed to load script")
            }
        }
    }

    private fun handleMessage(json: String) {
        viewModelScope.launch {
            aiOutputRepository.processAndSaveOutput(json)
        }
        println(json)
    }

//    creating a factory pass to viewModel() and safely create AiChatViewModel object
//    in RootScreen
    companion object {
        fun factory(container: AppContainer, modelType: AiService) = viewModelFactory {
            initializer {
                AiChatViewModel(
                    service = modelType.service,
                    scriptRepository = container.scriptRepository,
                    aiOutputRepository = container.aiOutputRepository,
                )
            }
        }
    }
}