# Rish Offline Copilot for Android

This repository is now adapted as a **ToolNeuron-inspired Android scaffold**: an offline-first Kotlin/Compose shell for private LLM chat, local tool calling, RAG-style knowledge packs, voice I/O, vision analysis, and image generation stubs.

## Why this adaptation

The upstream [ToolNeuron](https://github.com/Siddhesh2377/ToolNeuron) project emphasizes a broad offline assistant experience: local chat, plugin/tool execution, knowledge retrieval, multimodal AI, and privacy-first Android workflows. This repo remains a lightweight scaffold, but it now mirrors that product direction more closely.

## What changed in this scaffold

- Added a **ToolNeuron-style plugin registry** with offline stubs for:
  - calculator
  - dictionary
  - file manager
  - notepad
  - date & time
  - system info
  - dev utils
- Expanded intent routing so prompts can map into those plugins.
- Updated the local language-model stub to advertise available offline plugins.
- Added more knowledge-pack snippets describing private RAG and plugin-based orchestration.
- Refreshed Compose UI and welcome copy to present the app as a ToolNeuron-inspired offline copilot shell.

## Architecture snapshot

```text
UI (Compose chat shell)
  -> ChatViewModel
    -> RishOrchestrator
      -> InputClassifier
      -> LocalToolRegistry
      -> KnowledgePackRepository
      -> LocalLanguageModel / LocalVisionModel / LocalImageGenerator
      -> STT / TTS / Moderation / Integrity verification
```

## Current state

This is still **scaffolding**, not a full ToolNeuron port. It does not bundle real llama.cpp, Stable Diffusion, OCR/VLM, encrypted storage, or production RAG indexing yet. Instead, it gives you a cleaner starting point for implementing those features in the same offline product shape.

## Suggested next steps

1. Replace `StubLanguageModel` with a real GGUF-backed local LLM adapter.
2. Replace the in-memory knowledge store with indexed document ingestion.
3. Implement actual file, note, and system plugins behind the registry.
4. Persist chats, notes, and model metadata locally.
5. Add instrumentation tests for routing, plugin execution, and Compose flows.
