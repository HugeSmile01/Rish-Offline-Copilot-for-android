package com.rish.offlinecopilot.app

import com.rish.offlinecopilot.core.knowledge.KnowledgePackRepository
import com.rish.offlinecopilot.core.media.LocalSpeechToTextEngine
import com.rish.offlinecopilot.core.media.LocalTextToSpeechEngine
import com.rish.offlinecopilot.core.model.LocalImageGenerator
import com.rish.offlinecopilot.core.model.LocalLanguageModel
import com.rish.offlinecopilot.core.model.LocalVisionModel
import com.rish.offlinecopilot.core.orchestrator.RishOrchestrator
import com.rish.offlinecopilot.core.routing.InputClassifier
import com.rish.offlinecopilot.core.safety.LocalModerationEngine
import com.rish.offlinecopilot.core.security.ModelIntegrityVerifier
import com.rish.offlinecopilot.core.tools.LocalToolRegistry

data class AppContainer(
    val orchestrator: RishOrchestrator,
    val inputClassifier: InputClassifier,
    val knowledgePackRepository: KnowledgePackRepository,
    val toolRegistry: LocalToolRegistry,
    val languageModel: LocalLanguageModel,
    val visionModel: LocalVisionModel,
    val imageGenerator: LocalImageGenerator,
    val speechToTextEngine: LocalSpeechToTextEngine,
    val textToSpeechEngine: LocalTextToSpeechEngine,
    val moderationEngine: LocalModerationEngine,
    val modelIntegrityVerifier: ModelIntegrityVerifier,
)
