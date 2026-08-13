package com.example.model

enum class AudioStatus {
    NONE,
    UPLOADING,
    PROCESSING,
    TRANSCRIBING,
    TRANSLATING,
    READY,
    FAILED
}

data class Message(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val originalText: String,
    val originalLanguage: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isVoiceMessage: Boolean = false,
    val voiceDurationSec: Int = 0,
    val audioStatus: AudioStatus = AudioStatus.NONE,
    val translation: MessageTranslation? = null
)
