package com.rish.offlinecopilot.app

import android.content.Context
import com.rish.offlinecopilot.core.knowledge.InMemoryKnowledgePackRepository
import com.rish.offlinecopilot.core.media.NoOpSpeechToTextEngine
import com.rish.offlinecopilot.core.media.NoOpTextToSpeechEngine
import com.rish.offlinecopilot.core.model.StubImageGenerator
import com.rish.offlinecopilot.core.model.StubLanguageModel
import com.rish.offlinecopilot.core.model.StubVisionModel
import com.rish.offlinecopilot.core.orchestrator.RishOrchestrator
import com.rish.offlinecopilot.core.routing.InputClassifier
import com.rish.offlinecopilot.core.safety.LocalModerationEngine
import com.rish.offlinecopilot.core.safety.PassThroughModerationEngine
import com.rish.offlinecopilot.core.security.HashBasedModelIntegrityVerifier
import com.rish.offlinecopilot.core.tools.CalculatorTool
import com.rish.offlinecopilot.core.tools.DateTimeTool
import com.rish.offlinecopilot.core.tools.DefinitionTool
import com.rish.offlinecopilot.core.tools.DevUtilsTool
import com.rish.offlinecopilot.core.tools.FileManagerTool
import com.rish.offlinecopilot.core.tools.LocalToolRegistry
import com.rish.offlinecopilot.core.tools.NotepadTool
import com.rish.offlinecopilot.core.tools.SystemInfoTool

class ServiceLocator(context: Context) {
    private val knowledgePackRepository = InMemoryKnowledgePackRepository()
    private val moderationEngine: LocalModerationEngine = PassThroughModerationEngine()
    private val integrityVerifier = HashBasedModelIntegrityVerifier(context)
    private val toolRegistry = LocalToolRegistry(
        tools = listOf(
            CalculatorTool(),
            DefinitionTool(),
            FileManagerTool(),
            NotepadTool(),
            DateTimeTool(),
            SystemInfoTool(),
            DevUtilsTool(),
        ),
    )
    private val languageModel = StubLanguageModel(toolRegistry)
    private val visionModel = StubVisionModel()
    private val imageGenerator = StubImageGenerator()
    private val speechToText = NoOpSpeechToTextEngine()
    private val textToSpeech = NoOpTextToSpeechEngine()
    private val inputClassifier = InputClassifier()

    val appContainer = AppContainer(
        orchestrator = RishOrchestrator(
            inputClassifier = inputClassifier,
            languageModel = languageModel,
            visionModel = visionModel,
            imageGenerator = imageGenerator,
            speechToTextEngine = speechToText,
            textToSpeechEngine = textToSpeech,
            moderationEngine = moderationEngine,
            knowledgePackRepository = knowledgePackRepository,
            toolRegistry = toolRegistry,
            modelIntegrityVerifier = integrityVerifier,
        ),
        inputClassifier = inputClassifier,
        knowledgePackRepository = knowledgePackRepository,
        toolRegistry = toolRegistry,
        languageModel = languageModel,
        visionModel = visionModel,
        imageGenerator = imageGenerator,
        speechToTextEngine = speechToText,
        textToSpeechEngine = textToSpeech,
        moderationEngine = moderationEngine,
        modelIntegrityVerifier = integrityVerifier,
    )
}
