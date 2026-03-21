package com.rish.offlinecopilot.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rish.offlinecopilot.app.AppContainer
import com.rish.offlinecopilot.feature.chat.ChatViewModel
import com.rish.offlinecopilot.feature.chat.ChatViewModelFactory

@Composable
fun RishApp(container: AppContainer) {
    MaterialTheme {
        val factory = remember(container) { ChatViewModelFactory(container.orchestrator) }
        val chatViewModel: ChatViewModel = viewModel(factory = factory)
        var prompt by remember { mutableStateOf("") }
        val response by chatViewModel.response.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Rish",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Offline AI scaffold for chat, voice, vision, tools, and generation.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ask something") },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { chatViewModel.submitText(prompt) }) {
                    Text("Chat")
                }
                Button(onClick = { chatViewModel.submitText(prompt, speakResponse = true) }) {
                    Text("Chat + TTS")
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Response", style = MaterialTheme.typography.titleMedium)
                    Text(text = response?.text ?: "No response yet.")
                    response?.imagePath?.let { Text(text = "Image: $it") }
                    if (!response?.sources.isNullOrEmpty()) {
                        Text(text = "Sources: ${response?.sources?.joinToString()}")
                    }
                }
            }
        }
    }
}
