package com.rish.offlinecopilot.core.tools

import com.rish.offlinecopilot.domain.model.ToolResult

interface LocalTool {
    val name: String
    suspend fun execute(input: String): ToolResult
}

class LocalToolRegistry(
    private val tools: List<LocalTool>,
) {
    suspend fun execute(name: String, input: String): ToolResult {
        val tool = tools.firstOrNull { it.name == name }
            ?: return ToolResult(output = "Requested tool '$name' is not installed.")
        return tool.execute(input)
    }
}

class CalculatorTool : LocalTool {
    override val name: String = "calculator"

    override suspend fun execute(input: String): ToolResult {
        val expression = input.removePrefix("calculate").trim()
        return ToolResult(output = "Offline calculator stub received expression: $expression")
    }
}

class DefinitionTool : LocalTool {
    override val name: String = "dictionary"

    override suspend fun execute(input: String): ToolResult {
        val term = input.substringAfter("define", missingDelimiterValue = input).trim()
        return ToolResult(output = "Offline dictionary stub definition lookup for: $term")
    }
}
