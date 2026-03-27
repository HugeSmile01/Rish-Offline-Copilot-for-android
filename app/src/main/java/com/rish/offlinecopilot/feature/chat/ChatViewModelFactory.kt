package com.rish.offlinecopilot.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rish.offlinecopilot.core.orchestrator.RishOrchestrator

class ChatViewModelFactory(
    private val orchestrator: RishOrchestrator,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChatViewModel(orchestrator) as T
    }
}
