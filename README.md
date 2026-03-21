# Rish Offline Copilot for Android

Rish is a starter Android project scaffold for a **fully offline, student-friendly AI copilot**. This repository provides an end-to-end Kotlin architecture for text, voice, and image input; local orchestration across on-device models and tools; and multimodal output with safety and privacy guardrails.

## Goals

- 100% offline-first execution
- Modular pipelines for text, voice, image, tools, RAG, and safety
- Swappable on-device model adapters
- Minimal Material 3 / Material You UI shell
- Secure-by-default boundaries for model execution and local data

## Proposed module layout

```text
app/
  src/main/java/com/rish/offlinecopilot/
    MainActivity.kt
    RishApplication.kt
    app/
      AppContainer.kt
      ServiceLocator.kt
    domain/
      model/
      usecase/
    core/
      orchestrator/
      routing/
      safety/
      security/
      knowledge/
      tools/
      model/
      media/
    feature/chat/
    feature/voice/
    feature/vision/
    feature/generation/
    ui/
```

## End-to-end flow

1. The UI captures a `UserInputEnvelope`.
2. `InputClassifier` derives a local `IntentType`.
3. `RishOrchestrator` builds an `ExecutionPlan`.
4. Safety and integrity checks run before model/tool execution.
5. Optional local RAG enriches the prompt.
6. Local tools or model adapters run in-process or in isolated workers.
7. Text, image, and speech outputs are assembled into `AssistantResponse`.
8. The UI renders the result and optionally plays TTS.

## Current scaffold contents

- Android app shell with Compose entry point
- Domain models for inputs, intents, plans, outputs, and policies
- Core orchestrator and routing stubs
- Local adapter interfaces for LLM, VLM, STT, TTS, moderation, RAG, and image generation
- Starter feature ViewModels for chat, voice, vision, and image generation
- Security and model integrity placeholders
- README and starter files for future implementation

## Next implementation steps

1. Connect actual on-device engines:
   - STT engine
   - TTS engine
   - llama.cpp binding
   - VLM / OCR binding
   - Stable Diffusion backend
2. Replace in-memory knowledge provider with indexed local packs.
3. Move heavy execution into foreground services / workers where needed.
4. Add persistence for conversations, downloads, and imported model packs.
5. Add instrumentation tests and benchmark profiles for low-end devices.

## Build notes

This repository intentionally contains **scaffolding and Kotlin stubs**, not production-ready model integrations. You can use it as the foundation for implementing the fully offline Rish architecture described in the product brief.
