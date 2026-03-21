package com.rish.offlinecopilot.domain.model

enum class InputType {
    TEXT,
    VOICE,
    IMAGE,
}

enum class IntentType {
    CHAT,
    QUESTION_ANSWERING,
    TOOL_CALL,
    VISION_ANALYSIS,
    IMAGE_GENERATION,
    UNKNOWN,
}

enum class OutputMode {
    TEXT,
    IMAGE,
    VOICE,
}

data class UserInputEnvelope(
    val type: InputType,
    val text: String? = null,
    val imagePath: String? = null,
    val audioPath: String? = null,
    val requestedOutputs: Set<OutputMode> = setOf(OutputMode.TEXT),
)

data class SafetyPolicy(
    val studentSafe: Boolean = true,
    val allowProfanity: Boolean = false,
    val allowSensitiveImageGeneration: Boolean = false,
)

data class ExecutionPlan(
    val intent: IntentType,
    val normalizedPrompt: String,
    val shouldUseRag: Boolean,
    val requestedOutputs: Set<OutputMode>,
    val toolName: String? = null,
)

data class AssistantResponse(
    val text: String? = null,
    val imagePath: String? = null,
    val spokenText: String? = null,
    val moderationNotes: List<String> = emptyList(),
    val sources: List<String> = emptyList(),
)

data class KnowledgeSnippet(
    val title: String,
    val body: String,
    val sourceId: String,
)

data class ToolResult(
    val output: String,
    val metadata: Map<String, String> = emptyMap(),
)

data class ModelVerification(
    val modelId: String,
    val verified: Boolean,
    val details: String,
)
