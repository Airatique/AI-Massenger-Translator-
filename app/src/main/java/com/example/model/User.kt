package com.example.model

data class User(
    val id: String,
    val displayName: String,
    val email: String,
    val nativeLanguage: String = "ru", // ru, th, en
    val preferredTranslationLanguage: String = "th", // target translation lang
    val avatarUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val languageDisplayName: String
        get() = when (nativeLanguage.lowercase()) {
            "ru" -> "Русский (RU)"
            "th" -> "ไทย (TH)"
            "en" -> "English (EN)"
            else -> nativeLanguage.uppercase()
        }
}
