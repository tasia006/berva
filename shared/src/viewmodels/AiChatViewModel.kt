package org.example.berva.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.berva.domain.model.AiService
import org.example.berva.resources.Res

// commonMain
class AiChatViewModel(private val service: AiService) : ViewModel() {
    private val _script = MutableStateFlow<String?>(null)
    val script = _script.asStateFlow()

    init {
        viewModelScope.launch {
            _script.value = Res.readBytes(service.scriptPath).decodeToString()
        }
    }

    fun onMessageReceived(json: String) {
        println(json)
    }
}