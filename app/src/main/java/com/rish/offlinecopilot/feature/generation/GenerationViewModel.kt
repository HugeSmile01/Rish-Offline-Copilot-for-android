package com.rish.offlinecopilot.feature.generation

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

class GenerationViewModel(
    private val orchestrator: RishOrchestrator,
) : ViewModel() {
    private val _response = MutableStateFlow<AssistantResponse?>(null)
    val response: StateFlow<AssistantResponse?> = _response.asStateFlow()

    fun generateImage(prompt: String) {
        viewModelScope.launch {
            _response.value = orchestrator.handleInput(
                UserInputEnvelope(
                    type = InputType.TEXT,
                    text = "draw $prompt",
                    requestedOutputs = setOf(OutputMode.TEXT, OutputMode.IMAGE),
                ),
            )
        }
    }
}
