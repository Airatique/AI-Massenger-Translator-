package com.example.model

enum class CallType {
    AUDIO,
    VIDEO
}

enum class CallStatus {
    DIALING,
    RINGING,
    CONNECTED,
    ENDED,
    REJECTED
}

data class LiveSubtitle(
    val id: String,
    val speakerId: String,
    val speakerName: String,
    val originalText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val isFinal: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class CallSession(
    val callId: String,
    val participant: User,
    val type: CallType,
    val status: CallStatus = CallStatus.DIALING,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = true,
    val isVideoEnabled: Boolean = true,
    val isFrontCamera: Boolean = true,
    val isAiSubtitlesEnabled: Boolean = true,
    val currentSubtitles: List<LiveSubtitle> = emptyList(),
    val durationSec: Int = 0
)
