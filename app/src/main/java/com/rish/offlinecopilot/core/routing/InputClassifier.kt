package com.rish.offlinecopilot.core.routing

import com.rish.offlinecopilot.domain.model.ExecutionPlan
import com.rish.offlinecopilot.domain.model.IntentType
import com.rish.offlinecopilot.domain.model.UserInputEnvelope

class InputClassifier {
    fun createPlan(input: UserInputEnvelope): ExecutionPlan {
        val prompt = input.text.orEmpty().trim()
        val normalizedPrompt = prompt.lowercase()
        val intent = when {
            input.imagePath != null -> IntentType.VISION_ANALYSIS
            normalizedPrompt.startsWith("draw") || normalizedPrompt.startsWith("generate image") -> IntentType.IMAGE_GENERATION
            resolveToolName(normalizedPrompt) != null -> IntentType.TOOL_CALL
            prompt.isNotBlank() -> IntentType.QUESTION_ANSWERING
            else -> IntentType.UNKNOWN
        }

        val toolName = resolveToolName(normalizedPrompt)

        return ExecutionPlan(
            intent = intent,
            normalizedPrompt = prompt,
            shouldUseRag = intent == IntentType.QUESTION_ANSWERING || intent == IntentType.CHAT,
            requestedOutputs = input.requestedOutputs,
            toolName = toolName,
        )
    }

    private fun resolveToolName(prompt: String): String? = when {
        prompt.startsWith("calculate") || prompt.contains("math") -> "calculator"
        prompt.contains("define ") || prompt.startsWith("dictionary") -> "dictionary"
        prompt.startsWith("file") || prompt.contains("list files") || prompt.contains("read file") -> "file_manager"
        prompt.startsWith("note") || prompt.contains("save note") -> "notepad"
        prompt.contains("time") || prompt.contains("date") || prompt.contains("timezone") -> "date_time"
        prompt.contains("system info") || prompt.contains("battery") || prompt.contains("storage") -> "system_info"
        prompt.startsWith("dev") || prompt.contains("hash") || prompt.contains("format json") -> "dev_utils"
        else -> null
    }
}
