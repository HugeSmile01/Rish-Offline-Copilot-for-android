package com.rish.offlinecopilot.core.media

interface LocalSpeechToTextEngine {
    suspend fun transcribe(audioPath: String): String
}

interface LocalTextToSpeechEngine {
    suspend fun synthesizeToQueue(text: String)
}

class NoOpSpeechToTextEngine : LocalSpeechToTextEngine {
    override suspend fun transcribe(audioPath: String): String {
        return "Transcribed offline speech from $audioPath"
    }
}

class NoOpTextToSpeechEngine : LocalTextToSpeechEngine {
    override suspend fun synthesizeToQueue(text: String) = Unit
}
