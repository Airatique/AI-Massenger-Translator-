package com.example.data

import com.example.data.ai.GeminiTranslationProvider
import com.example.model.AudioStatus
import com.example.model.Conversation
import com.example.model.ConversationContext
import com.example.model.Message
import com.example.model.MessageTranslation
import com.example.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object ChatRepository {
    private val translationProvider = GeminiTranslationProvider()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    private val userSomchai = User(
        id = "user_somchai",
        displayName = "Somchai Prasert (สมชาย)",
        email = "somchai@thailand.com",
        nativeLanguage = "th",
        preferredTranslationLanguage = "ru",
        avatarUrl = "https://picsum.photos/seed/somchai/200"
    )

    private val userSarah = User(
        id = "user_sarah",
        displayName = "Sarah Jenkins",
        email = "sarah@london.uk",
        nativeLanguage = "en",
        preferredTranslationLanguage = "ru",
        avatarUrl = "https://picsum.photos/seed/sarah/200"
    )

    private val initialMessagesSomchai = mutableListOf(
        Message(
            id = "m1",
            conversationId = "conv_somchai",
            senderId = "user_somchai",
            originalText = "คิดถึงนะ",
            originalLanguage = "th",
            createdAt = System.currentTimeMillis() - 3600000,
            translation = MessageTranslation(
                messageId = "m1",
                targetLanguage = "ru",
                translatedText = "Скучаю по тебе.",
                provider = "Gemini 3.5 Flash",
                latencyMs = 180
            )
        ),
        Message(
            id = "m2",
            conversationId = "conv_somchai",
            senderId = "user_me",
            originalText = "Я тоже скучаю. Позвоню тебе вечером.",
            originalLanguage = "ru",
            createdAt = System.currentTimeMillis() - 1800000,
            translation = MessageTranslation(
                messageId = "m2",
                targetLanguage = "th",
                translatedText = "คิดถึงเหมือนกันครับ จะโทรหาตอนเย็นนะ",
                provider = "Gemini 3.5 Flash",
                latencyMs = 210
            )
        ),
        Message(
            id = "m3",
            conversationId = "conv_somchai",
            senderId = "user_somchai",
            originalText = "เดี๋ยวถึงบ้านแล้วจะโทรหานะ",
            originalLanguage = "th",
            createdAt = System.currentTimeMillis() - 300000,
            isVoiceMessage = true,
            voiceDurationSec = 5,
            audioStatus = AudioStatus.READY,
            translation = MessageTranslation(
                messageId = "m3",
                targetLanguage = "ru",
                translatedText = "Позвоню тебе, когда доберусь домой.",
                provider = "Gemini 3.5 Flash",
                latencyMs = 320
            )
        )
    )

    private val conversationsState = MutableStateFlow<List<Conversation>>(
        listOf(
            Conversation(
                id = "conv_somchai",
                participant = userSomchai,
                lastMessage = initialMessagesSomchai.lastOrNull(),
                unreadCount = 0,
                updatedAt = System.currentTimeMillis() - 300000
            ),
            Conversation(
                id = "conv_sarah",
                participant = userSarah,
                lastMessage = Message(
                    id = "m_sarah_1",
                    conversationId = "conv_sarah",
                    senderId = "user_sarah",
                    originalText = "Hello! Are we meeting for coffee today?",
                    originalLanguage = "en",
                    createdAt = System.currentTimeMillis() - 86400000,
                    translation = MessageTranslation(
                        messageId = "m_sarah_1",
                        targetLanguage = "ru",
                        translatedText = "Привет! Мы встречаемся сегодня на кофе?",
                        provider = "Gemini 3.5 Flash"
                    )
                ),
                unreadCount = 1,
                updatedAt = System.currentTimeMillis() - 86400000
            )
        )
    )

    val conversations: StateFlow<List<Conversation>> = conversationsState.asStateFlow()

    private val messagesMap = mutableMapOf<String, MutableStateFlow<List<Message>>>(
        "conv_somchai" to MutableStateFlow(initialMessagesSomchai)
    )

    fun getMessagesFlow(conversationId: String): StateFlow<List<Message>> {
        return messagesMap.getOrPut(conversationId) {
            MutableStateFlow(emptyList())
        }.asStateFlow()
    }

    fun sendMessage(conversationId: String, senderId: String, text: String, myLanguage: String, targetLanguage: String) {
        val flow = messagesMap.getOrPut(conversationId) { MutableStateFlow(emptyList()) }
        val msgId = "msg_${System.currentTimeMillis()}"
        val newMsg = Message(
            id = msgId,
            conversationId = conversationId,
            senderId = senderId,
            originalText = text,
            originalLanguage = myLanguage,
            createdAt = System.currentTimeMillis()
        )

        flow.value = flow.value + newMsg
        updateConversationLastMessage(conversationId, newMsg)

        // Asynchronously request AI translation
        repositoryScope.launch {
            val context = ConversationContext(
                conversationId = conversationId,
                userANativeLang = myLanguage,
                userBNativeLang = targetLanguage,
                recentMessages = flow.value.takeLast(4).map { it.senderId to it.originalText }
            )
            val result = translationProvider.translate(text, myLanguage, targetLanguage, context)
            val translation = MessageTranslation(
                messageId = msgId,
                targetLanguage = targetLanguage,
                translatedText = result.translatedText,
                provider = result.provider,
                latencyMs = result.latencyMs
            )

            val updatedList = flow.value.map { m ->
                if (m.id == msgId) m.copy(translation = translation) else m
            }
            flow.value = updatedList
            updateConversationLastMessage(conversationId, updatedList.last())
        }
    }

    fun sendVoiceMessage(conversationId: String, senderId: String, durationSec: Int, myLanguage: String, targetLanguage: String) {
        val flow = messagesMap.getOrPut(conversationId) { MutableStateFlow(emptyList()) }
        val msgId = "voice_${System.currentTimeMillis()}"
        val sampleVoiceText = if (myLanguage == "ru") "Привет! Я записал тебе голосовое сообщение." else "สวัสดีครับ ผมส่งข้อความเสียงให้นะ"
        
        val newMsg = Message(
            id = msgId,
            conversationId = conversationId,
            senderId = senderId,
            originalText = sampleVoiceText,
            originalLanguage = myLanguage,
            createdAt = System.currentTimeMillis(),
            isVoiceMessage = true,
            voiceDurationSec = durationSec,
            audioStatus = AudioStatus.PROCESSING
        )

        flow.value = flow.value + newMsg
        updateConversationLastMessage(conversationId, newMsg)

        repositoryScope.launch {
            val result = translationProvider.translate(sampleVoiceText, myLanguage, targetLanguage)
            val translation = MessageTranslation(
                messageId = msgId,
                targetLanguage = targetLanguage,
                translatedText = result.translatedText,
                provider = result.provider,
                latencyMs = result.latencyMs
            )

            val updatedList = flow.value.map { m ->
                if (m.id == msgId) m.copy(audioStatus = AudioStatus.READY, translation = translation) else m
            }
            flow.value = updatedList
            updateConversationLastMessage(conversationId, updatedList.last())
        }
    }

    private fun updateConversationLastMessage(conversationId: String, message: Message) {
        conversationsState.value = conversationsState.value.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(lastMessage = message, updatedAt = message.createdAt)
            } else conv
        }
    }
}
