package com.example.model

enum class TranslationDisplayMode(val labelRu: String) {
    BOTH("Перевод + Оригинал"),
    TRANSLATION_ONLY("Только перевод"),
    ORIGINAL_ONLY("Только оригинал")
}

data class MessageTranslation(
    val messageId: String,
    val targetLanguage: String,
    val translatedText: String,
    val provider: String = "Gemini AI",
    val latencyMs: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class TranslationResult(
    val translatedText: String,
    val detectedLanguage: String? = null,
    val provider: String = "Gemini",
    val model: String = "gemini-3.5-flash",
    val latencyMs: Long = 0,
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
)

data class ConversationContext(
    val conversationId: String,
    val userANativeLang: String,
    val userBNativeLang: String,
    val recentMessages: List<Pair<String, String>> = emptyList() // senderId to originalText
)
