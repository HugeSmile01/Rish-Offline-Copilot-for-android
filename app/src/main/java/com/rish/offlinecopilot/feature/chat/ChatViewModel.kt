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

data class ChatMessage(
    val id: Long,
    val text: String,
    val isUser: Boolean,
    val supportingText: String? = null,
)

data class ChatUiState(
    val isProcessing: Boolean = false,
    val messages: List<ChatMessage> = defaultWelcomeMessages,
    val latestResponse: AssistantResponse? = null,
)

private val defaultWelcomeMessages = listOf(
    ChatMessage(
        id = 1,
        text = "Welcome to the ToolNeuron-inspired offline copilot shell.",
        isUser = false,
        supportingText = "Private-first chat, plugin routing, and local knowledge packs are ready.",
    ),
)

class ChatViewModel(
    private val orchestrator: RishOrchestrator,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun submitText(prompt: String, speakResponse: Boolean = false) {
        val trimmedPrompt = prompt.trim()
        if (trimmedPrompt.isBlank()) return

        val userMessage = ChatMessage(
            id = System.currentTimeMillis(),
            text = trimmedPrompt,
            isUser = true,
            supportingText = if (speakResponse) "Voice reply enabled" else null,
        )

        _uiState.value = _uiState.value.copy(
            isProcessing = true,
            messages = _uiState.value.messages + userMessage,
        )

        viewModelScope.launch {
            val response = orchestrator.handleInput(
                UserInputEnvelope(
                    type = InputType.TEXT,
                    text = trimmedPrompt,
                    requestedOutputs = buildSet {
                        add(OutputMode.TEXT)
                        if (speakResponse) add(OutputMode.VOICE)
                    },
                ),
            )

            val assistantMessage = ChatMessage(
                id = System.currentTimeMillis() + 1,
                text = response.text ?: "The offline copilot is ready but did not produce text.",
                isUser = false,
                supportingText = buildList {
                    if (!response.sources.isNullOrEmpty()) {
                        add("Sources: ${response.sources.joinToString()}")
                    }
                    response.imagePath?.let { add("Generated asset: $it") }
                    response.spokenText?.let { add("Voice response queued offline") }
                }.joinToString(separator = " • ").ifBlank { null },
            )

            _uiState.value = _uiState.value.copy(
                isProcessing = false,
                latestResponse = response,
                messages = _uiState.value.messages + assistantMessage,
            )
        }
    }
}
