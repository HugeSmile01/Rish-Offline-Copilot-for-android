package com.rish.offlinecopilot.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rish.offlinecopilot.app.AppContainer
import com.rish.offlinecopilot.feature.chat.ChatMessage
import com.rish.offlinecopilot.feature.chat.ChatViewModel
import com.rish.offlinecopilot.feature.chat.ChatViewModelFactory

private val FlasherColors = darkColorScheme(
    primary = Color(0xFFC084FC),
    onPrimary = Color(0xFF24063B),
    secondary = Color(0xFFE879F9),
    tertiary = Color(0xFFA78BFA),
    background = Color(0xFF12061F),
    surface = Color(0xFF1A0B2E),
    surfaceVariant = Color(0xFF281043),
    onSurface = Color(0xFFF7EDFF),
    onSurfaceVariant = Color(0xFFD8C2F1),
    outline = Color(0xFF8E6FB8),
)

private data class OfflineFeature(
    val title: String,
    val description: String,
)

@Composable
fun RishApp(container: AppContainer) {
    MaterialTheme(colorScheme = FlasherColors) {
        val factory = remember(container) { ChatViewModelFactory(container.orchestrator) }
        val chatViewModel: ChatViewModel = viewModel(factory = factory)
        val uiState by chatViewModel.uiState.collectAsState()
        var prompt by remember { mutableStateOf("") }
        var voiceReplies by remember { mutableStateOf(true) }
        var smartRouting by remember { mutableStateOf(true) }
        var knowledgeMode by remember { mutableStateOf(true) }
        var secureMode by remember { mutableStateOf(true) }
        val quickPrompts = remember {
            listOf(
                "Summarize my notes with local knowledge packs",
                "What offline plugins do you expose?",
                "Define molecules from local packs",
                "Show local date and time tools",
            )
        }
        val offlineFeatures = remember {
            listOf(
                OfflineFeature("Plugin registry", "Expose ToolNeuron-style offline plugins for calculator, notes, files, time, system info, and dev utilities."),
                OfflineFeature("Knowledge packs", "Ground answers in bundled local snippets and future RAG imports."),
                OfflineFeature("Voice ready", "Queue speech playback without relying on cloud services."),
                OfflineFeature("Vision + image stubs", "Keep room for on-device VLM analysis and local image generation flows."),
                OfflineFeature("Responsive layout", "Panels adapt from phone width to expanded tablet layouts."),
                OfflineFeature("Advanced settings", "Control secure mode, smart routing, and knowledge usage live."),
            )
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF2A0E48), MaterialTheme.colorScheme.background, Color(0xFF0C0615)),
                        ),
                    ),
            ) {
                val wideLayout = maxWidth >= 900.dp
                val scrollState = rememberScrollState()

                if (wideLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(scrollState),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            HeroSection()
                            FeatureGrid(offlineFeatures)
                            SettingsCard(
                                voiceReplies = voiceReplies,
                                onVoiceRepliesChange = { voiceReplies = it },
                                smartRouting = smartRouting,
                                onSmartRoutingChange = { smartRouting = it },
                                knowledgeMode = knowledgeMode,
                                onKnowledgeModeChange = { knowledgeMode = it },
                                secureMode = secureMode,
                                onSecureModeChange = { secureMode = it },
                            )
                        }
                        ChatPanel(
                            modifier = Modifier.weight(1.1f),
                            messages = uiState.messages,
                            prompt = prompt,
                            onPromptChange = { prompt = it },
                            onSend = {
                                chatViewModel.submitText(prompt, speakResponse = voiceReplies)
                                prompt = ""
                            },
                            onQuickPrompt = {
                                prompt = it
                                chatViewModel.submitText(it, speakResponse = voiceReplies)
                                prompt = ""
                            },
                            quickPrompts = quickPrompts,
                            isProcessing = uiState.isProcessing,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        HeroSection()
                        FeatureGrid(offlineFeatures)
                        ChatPanel(
                            messages = uiState.messages,
                            prompt = prompt,
                            onPromptChange = { prompt = it },
                            onSend = {
                                chatViewModel.submitText(prompt, speakResponse = voiceReplies)
                                prompt = ""
                            },
                            onQuickPrompt = {
                                prompt = it
                                chatViewModel.submitText(it, speakResponse = voiceReplies)
                                prompt = ""
                            },
                            quickPrompts = quickPrompts,
                            isProcessing = uiState.isProcessing,
                        )
                        SettingsCard(
                            voiceReplies = voiceReplies,
                            onVoiceRepliesChange = { voiceReplies = it },
                            smartRouting = smartRouting,
                            onSmartRoutingChange = { smartRouting = it },
                            knowledgeMode = knowledgeMode,
                            onKnowledgeModeChange = { knowledgeMode = it },
                            secureMode = secureMode,
                            onSecureModeChange = { secureMode = it },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSection() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0x662A0E48)),
        border = BorderStroke(1.dp, Color(0x66D8B4FE)),
        shape = RoundedCornerShape(28.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Rish // ToolNeuron Adaptation",
                style = MaterialTheme.typography.displaySmall,
                fontFamily = FontFamily.Cursive,
                color = Color(0xFFF2D6FF),
            )
            Text(
                text = "A ToolNeuron-inspired offline copilot shell with private chat, local plugins, and multimodal on-device workflows.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusChip(label = "Offline ready")
                StatusChip(label = "Plugin routing")
                StatusChip(label = "RAG ready")
            }
        }
    }
}

@Composable
private fun FeatureGrid(features: List<OfflineFeature>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0x55231138)),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("ToolNeuron-inspired feature suite", style = MaterialTheme.typography.titleLarge)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                features.forEach { feature ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(feature.title, style = MaterialTheme.typography.titleMedium)
                            Text(feature.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatPanel(
    modifier: Modifier = Modifier,
    messages: List<ChatMessage>,
    prompt: String,
    onPromptChange: (String) -> Unit,
    onSend: () -> Unit,
    onQuickPrompt: (String) -> Unit,
    quickPrompts: List<String>,
    isProcessing: Boolean,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0x88170A29)),
        shape = RoundedCornerShape(28.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Direct chat", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Message Flasher instantly while staying local-first.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickPrompts.forEach { quickPrompt ->
                    TextButton(onClick = { onQuickPrompt(quickPrompt) }) {
                        Text(quickPrompt, textAlign = TextAlign.Center)
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                messages.takeLast(8).forEach { message ->
                    MessageBubble(message = message)
                }
                if (isProcessing) {
                    MessageBubble(
                        message = ChatMessage(
                            id = -1,
                            text = "Flasher is preparing an offline reply...",
                            isUser = false,
                            supportingText = "Local routing and safety checks are running.",
                        ),
                    )
                }
            }
            OutlinedTextField(
                value = prompt,
                onValueChange = onPromptChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Type a message for Flasher") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                minLines = 3,
                shape = RoundedCornerShape(20.dp),
            )
            Button(
                onClick = onSend,
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = prompt.isNotBlank(),
            ) {
                Text("Send offline")
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val background = if (message.isUser) Color(0xFF5B21B6) else Color(0xFF26103E)
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = background),
            shape = RoundedCornerShape(22.dp),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (message.isUser) "You" else "Flasher",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFF4E8FF),
                )
                Text(message.text)
                message.supportingText?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD8C2F1),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    voiceReplies: Boolean,
    onVoiceRepliesChange: (Boolean) -> Unit,
    smartRouting: Boolean,
    onSmartRoutingChange: (Boolean) -> Unit,
    knowledgeMode: Boolean,
    onKnowledgeModeChange: (Boolean) -> Unit,
    secureMode: Boolean,
    onSecureModeChange: (Boolean) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0x55241238)),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Advanced settings", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Tune the offline assistant for privacy, routing, and response style.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SettingRow("Voice replies", "Speak responses using local playback.", voiceReplies, onVoiceRepliesChange)
            SettingRow("Smart routing", "Auto-pick chat, tools, and knowledge flows.", smartRouting, onSmartRoutingChange)
            SettingRow("Knowledge mode", "Prefer offline knowledge packs when useful.", knowledgeMode, onKnowledgeModeChange)
            SettingRow("Secure mode", "Keep strict model verification and safe handling on.", secureMode, onSecureModeChange)
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun StatusChip(label: String) {
    Surface(
        color = Color(0xFF3B1A5B),
        shape = RoundedCornerShape(999.dp),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            color = Color(0xFFF4E8FF),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
