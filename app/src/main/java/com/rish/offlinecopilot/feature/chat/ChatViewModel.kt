package com.rish.offlinecopilot.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rish.offlinecopilot.core.orchestrator.RishOrchestrator
import com.rish.offlinecopilot.domain.model.AssistantResponse
import com.rish.offlinecopilot.domain.model.InputType
import com.rish.offlinecopilot.domain.model.OutputMode
import com.rish.offlinecopilot.domain.model.UserInputEnvelope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val orchestrator: RishOrchestrator,
) : ViewModel() {
    private val _response = MutableStateFlow<AssistantResponse?>(null)
    val response: StateFlow<AssistantResponse?> = _response.asStateFlow()

    fun submitText(prompt: String, speakResponse: Boolean = false) {
        viewModelScope.launch {
            _response.value = orchestrator.handleInput(
                UserInputEnvelope(
                    type = InputType.TEXT,
                    text = prompt,
                    requestedOutputs = buildSet {
                        add(OutputMode.TEXT)
                        if (speakResponse) add(OutputMode.VOICE)
                    },
                ),
            )
        }
    }
}
