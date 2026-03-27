package com.rish.offlinecopilot.core.model

import com.rish.offlinecopilot.core.tools.LocalToolRegistry

interface LocalLanguageModel {
    suspend fun generate(prompt: String, context: List<String>): String
}

interface LocalVisionModel {
    suspend fun describeImage(imagePath: String, prompt: String): String
}

interface LocalImageGenerator {
    suspend fun generate(prompt: String): String
}

class StubLanguageModel(
    private val toolRegistry: LocalToolRegistry,
) : LocalLanguageModel {
    override suspend fun generate(prompt: String, context: List<String>): String {
        val contextSummary = if (context.isEmpty()) {
            "No local knowledge pack context was used."
        } else {
            "Used ${context.size} local knowledge snippets."
        }
        val pluginSummary = toolRegistry.availableTools().joinToString { it.name }
        return buildString {
            append("ToolNeuron-inspired offline response for: ")
            append(prompt.ifBlank { "empty prompt" })
            append(". ")
            append(contextSummary)
            append(" Available offline plugins: ")
            append(pluginSummary)
            append('.')
        }
    }
}

class StubVisionModel : LocalVisionModel {
    override suspend fun describeImage(imagePath: String, prompt: String): String {
        return "Offline VLM stub analyzed image at $imagePath with prompt '${prompt.ifBlank { "describe this image" }}'."
    }
}

class StubImageGenerator : LocalImageGenerator {
    override suspend fun generate(prompt: String): String {
        return "/local/generated/${prompt.lowercase().replace(" ", "_")}.png"
    }
}
