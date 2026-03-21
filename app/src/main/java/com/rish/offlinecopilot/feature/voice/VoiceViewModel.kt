package com.rish.offlinecopilot.feature.voice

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

class VoiceViewModel(
    private val orchestrator: RishOrchestrator,
) : ViewModel() {
    private val _response = MutableStateFlow<AssistantResponse?>(null)
    val response: StateFlow<AssistantResponse?> = _response.asStateFlow()

    fun submitRecording(audioPath: String) {
        viewModelScope.launch {
            _response.value = orchestrator.handleInput(
                UserInputEnvelope(
                    type = InputType.VOICE,
                    audioPath = audioPath,
                    requestedOutputs = setOf(OutputMode.TEXT, OutputMode.VOICE),
                ),
            )
        }
    }
}
