package com.rish.offlinecopilot.core.tools

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

import com.rish.offlinecopilot.domain.model.ToolResult

interface LocalTool {
    val name: String
    val description: String
    suspend fun execute(input: String): ToolResult
}

class LocalToolRegistry(
    private val tools: List<LocalTool>,
) {
    fun availableTools(): List<LocalTool> = tools

    suspend fun execute(name: String, input: String): ToolResult {
        val tool = tools.firstOrNull { it.name == name }
            ?: return ToolResult(output = "Requested tool '$name' is not installed.")
        return tool.execute(input)
    }
}

class CalculatorTool : LocalTool {
    override val name: String = "calculator"
    override val description: String = "Evaluate quick arithmetic requests while staying fully offline."

    override suspend fun execute(input: String): ToolResult {
        val expression = input.removePrefix("calculate").trim().ifBlank { "(empty expression)" }
        return ToolResult(
            output = "ToolNeuron-style calculator plugin parsed: $expression",
            metadata = mapOf("category" to "math"),
        )
    }
}

class DefinitionTool : LocalTool {
    override val name: String = "dictionary"
    override val description: String = "Look up local definitions from bundled student-safe references."

    override suspend fun execute(input: String): ToolResult {
        val term = input.substringAfter("define", missingDelimiterValue = input).trim().ifBlank { "(empty term)" }
        return ToolResult(
            output = "Offline dictionary plugin lookup queued for: $term",
            metadata = mapOf("category" to "reference"),
        )
    }
}

class FileManagerTool : LocalTool {
    override val name: String = "file_manager"
    override val description: String = "Preview offline file actions such as list, read, and create workflows."

    override suspend fun execute(input: String): ToolResult {
        val request = input.substringAfter("file", missingDelimiterValue = input).trim().ifBlank { "inspect workspace" }
        return ToolResult(
            output = "File Manager plugin would handle offline request: $request",
            metadata = mapOf("category" to "files"),
        )
    }
}

class NotepadTool : LocalTool {
    override val name: String = "notepad"
    override val description: String = "Capture or recall short offline notes without sending data anywhere."

    override suspend fun execute(input: String): ToolResult {
        val note = input.substringAfter("note", missingDelimiterValue = input).trim().ifBlank { "(empty note)" }
        return ToolResult(
            output = "Notepad plugin saved local note stub: $note",
            metadata = mapOf("category" to "notes"),
        )
    }
}

class DateTimeTool : LocalTool {
    override val name: String = "date_time"
    override val description: String = "Answer current local time and timezone-style requests offline."

    override suspend fun execute(input: String): ToolResult {
        val formattedNow = DateTimeFormatter.ISO_OFFSET_DATE_TIME
            .withZone(ZoneId.systemDefault())
            .format(Instant.now())
        return ToolResult(
            output = "Date & Time plugin reports local device time as $formattedNow",
            metadata = mapOf("category" to "system"),
        )
    }
}

class SystemInfoTool : LocalTool {
    override val name: String = "system_info"
    override val description: String = "Summarize privacy-friendly device status for offline assistant routing."

    override suspend fun execute(input: String): ToolResult {
        return ToolResult(
            output = "System Info plugin stub: Android offline runtime, local storage aware, no cloud dependency.",
            metadata = mapOf("category" to "system"),
        )
    }
}

class DevUtilsTool : LocalTool {
    override val name: String = "dev_utils"
    override val description: String = "Perform small offline developer transforms like hashing or formatting."

    override suspend fun execute(input: String): ToolResult {
        val payload = input.substringAfter("dev", missingDelimiterValue = input).trim().ifBlank { "(empty developer request)" }
        return ToolResult(
            output = "Dev Utils plugin prepared local transform for: $payload",
            metadata = mapOf("category" to "developer"),
        )
    }
}
