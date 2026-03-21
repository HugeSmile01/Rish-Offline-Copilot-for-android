package com.rish.offlinecopilot.core.safety

import com.rish.offlinecopilot.domain.model.AssistantResponse

interface LocalModerationEngine {
    fun moderate(response: AssistantResponse): AssistantResponse
}

class PassThroughModerationEngine : LocalModerationEngine {
    override fun moderate(response: AssistantResponse): AssistantResponse {
        val notes = response.moderationNotes + "Local moderation passed."
        return response.copy(moderationNotes = notes)
    }
}
