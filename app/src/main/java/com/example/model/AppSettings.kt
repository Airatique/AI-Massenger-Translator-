package com.example.model

data class AppSettings(
    val myLanguage: String = "ru", // ru, th, en
    val targetTranslationLanguage: String = "th", // ru, th, en
    val displayMode: TranslationDisplayMode = TranslationDisplayMode.BOTH,
    val autoTranslateMessages: Boolean = true,
    val translateVoiceMessages: Boolean = true,
    val liveCallSubtitles: Boolean = true,
    val preferredAiProvider: String = "Gemini 3.5 Flash",
    val developerModeEnabled: Boolean = true
)
