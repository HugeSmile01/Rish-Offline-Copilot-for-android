package com.rish.offlinecopilot.core.routing

import com.rish.offlinecopilot.domain.model.ExecutionPlan
import com.rish.offlinecopilot.domain.model.IntentType
import com.rish.offlinecopilot.domain.model.UserInputEnvelope

class InputClassifier {
    fun createPlan(input: UserInputEnvelope): ExecutionPlan {
        val prompt = input.text.orEmpty().trim()
        val intent = when {
            input.imagePath != null -> IntentType.VISION_ANALYSIS
            prompt.startsWith("draw", ignoreCase = true) -> IntentType.IMAGE_GENERATION
            prompt.startsWith("calculate", ignoreCase = true) -> IntentType.TOOL_CALL
            prompt.contains("define ", ignoreCase = true) -> IntentType.TOOL_CALL
            prompt.isNotBlank() -> IntentType.QUESTION_ANSWERING
            else -> IntentType.UNKNOWN
        }

        val toolName = when {
            prompt.startsWith("calculate", ignoreCase = true) -> "calculator"
            prompt.contains("define ", ignoreCase = true) -> "dictionary"
            else -> null
        }

        return ExecutionPlan(
            intent = intent,
            normalizedPrompt = prompt,
            shouldUseRag = intent == IntentType.QUESTION_ANSWERING || intent == IntentType.CHAT,
            requestedOutputs = input.requestedOutputs,
            toolName = toolName,
        )
    }
}
