package com.example.data.ai

import com.example.model.ConversationContext
import com.example.model.TranslationResult

interface TranslationProvider {
    val providerName: String
    suspend fun translate(
        text: String,
        sourceLanguage: String?,
        targetLanguage: String,
        context: ConversationContext? = null
    ): TranslationResult
}
