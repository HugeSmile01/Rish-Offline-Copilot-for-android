package com.rish.offlinecopilot.core.knowledge

import com.rish.offlinecopilot.domain.model.KnowledgeSnippet

interface KnowledgePackRepository {
    suspend fun search(query: String): List<KnowledgeSnippet>
}

class InMemoryKnowledgePackRepository : KnowledgePackRepository {
    private val snippets = listOf(
        KnowledgeSnippet(
            title = "Photosynthesis",
            body = "Photosynthesis converts light energy into chemical energy in plants.",
            sourceId = "student-pack-biology",
        ),
        KnowledgeSnippet(
            title = "Molecules",
            body = "Molecules are groups of atoms bonded together.",
            sourceId = "student-pack-chemistry",
        ),
        KnowledgeSnippet(
            title = "Tool plugin architecture",
            body = "Offline assistants can expose calculator, file, note, time, and system plugins through a local registry.",
            sourceId = "toolneuron-adaptation-notes",
        ),
        KnowledgeSnippet(
            title = "Private RAG workflow",
            body = "Knowledge packs let the assistant ground answers in bundled local snippets without cloud retrieval.",
            sourceId = "toolneuron-adaptation-notes",
        ),
    )

    override suspend fun search(query: String): List<KnowledgeSnippet> {
        return snippets.filter { snippet ->
            val haystack = "${snippet.title} ${snippet.body}".lowercase()
            query.lowercase().split(" ").any { token -> token.isNotBlank() && haystack.contains(token) }
        }
    }
}
