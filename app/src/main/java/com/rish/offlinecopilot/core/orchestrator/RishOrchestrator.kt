package com.rish.offlinecopilot.core.orchestrator

import com.rish.offlinecopilot.core.knowledge.KnowledgePackRepository
import com.rish.offlinecopilot.core.media.LocalSpeechToTextEngine
import com.rish.offlinecopilot.core.media.LocalTextToSpeechEngine
import com.rish.offlinecopilot.core.model.LocalImageGenerator
import com.rish.offlinecopilot.core.model.LocalLanguageModel
import com.rish.offlinecopilot.core.model.LocalVisionModel
import com.rish.offlinecopilot.core.routing.InputClassifier
import com.rish.offlinecopilot.core.safety.LocalModerationEngine
import com.rish.offlinecopilot.core.security.ModelIntegrityVerifier
import com.rish.offlinecopilot.core.tools.LocalToolRegistry
import com.rish.offlinecopilot.domain.model.AssistantResponse
import com.rish.offlinecopilot.domain.model.IntentType
import com.rish.offlinecopilot.domain.model.ModelVerification
import com.rish.offlinecopilot.domain.model.OutputMode
import com.rish.offlinecopilot.domain.model.UserInputEnvelope

class RishOrchestrator(
    private val inputClassifier: InputClassifier,
    private val languageModel: LocalLanguageModel,
    private val visionModel: LocalVisionModel,
    private val imageGenerator: LocalImageGenerator,
    private val speechToTextEngine: LocalSpeechToTextEngine,
    private val textToSpeechEngine: LocalTextToSpeechEngine,
    private val moderationEngine: LocalModerationEngine,
    private val knowledgePackRepository: KnowledgePackRepository,
    private val toolRegistry: LocalToolRegistry,
    private val modelIntegrityVerifier: ModelIntegrityVerifier,
) {
    suspend fun handleInput(input: UserInputEnvelope): AssistantResponse {
        val normalizedInput = normalizeInput(input)
        val plan = inputClassifier.createPlan(normalizedInput)
        val verification = verifyDependencies(plan.intent)

        if (!verification.verified) {
            return AssistantResponse(
                text = "Required model failed integrity verification: ${verification.details}",
                moderationNotes = listOf("Execution blocked for safety."),
            )
        }

        val draftResponse = when (plan.intent) {
            IntentType.VISION_ANALYSIS -> {
                val analysis = visionModel.describeImage(normalizedInput.imagePath.orEmpty(), plan.normalizedPrompt)
                AssistantResponse(text = analysis)
            }

            IntentType.IMAGE_GENERATION -> {
                val imagePath = imageGenerator.generate(plan.normalizedPrompt)
                AssistantResponse(
                    text = "Generated image offline.",
                    imagePath = imagePath,
                )
            }

            IntentType.TOOL_CALL -> {
                val toolResult = toolRegistry.execute(plan.toolName.orEmpty(), plan.normalizedPrompt)
                AssistantResponse(text = toolResult.output)
            }

            IntentType.QUESTION_ANSWERING,
            IntentType.CHAT,
            IntentType.UNKNOWN,
            -> {
                val context = if (plan.shouldUseRag) {
                    knowledgePackRepository.search(plan.normalizedPrompt)
                } else {
                    emptyList()
                }
                val answer = languageModel.generate(
                    prompt = plan.normalizedPrompt,
                    context = context.map { "${it.title}: ${it.body}" },
                )
                AssistantResponse(
                    text = answer,
                    sources = context.map { it.sourceId },
                )
            }
        }

        val moderated = moderationEngine.moderate(draftResponse)
        val spokenText = if (plan.requestedOutputs.contains(OutputMode.VOICE)) {
            textToSpeechEngine.synthesizeToQueue(moderated.text.orEmpty())
            moderated.text
        } else {
            null
        }

        return moderated.copy(spokenText = spokenText)
    }

    private suspend fun normalizeInput(input: UserInputEnvelope): UserInputEnvelope {
        if (input.type != com.rish.offlinecopilot.domain.model.InputType.VOICE) {
            return input
        }

        val transcription = speechToTextEngine.transcribe(input.audioPath.orEmpty())
        return input.copy(text = transcription)
    }

    private fun verifyDependencies(intentType: IntentType): ModelVerification {
        val modelId = when (intentType) {
            IntentType.VISION_ANALYSIS -> "vlm-default"
            IntentType.IMAGE_GENERATION -> "sd-default"
            else -> "llm-default"
        }
        return modelIntegrityVerifier.verify(modelId)
    }
}
