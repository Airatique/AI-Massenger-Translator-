package com.example.data

import com.example.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AuthRepository {
    private val currentUserState = MutableStateFlow<User?>(
        User(
            id = "user_me",
            displayName = "Алексей Смирнов",
            email = "alexey@example.com",
            nativeLanguage = "ru",
            preferredTranslationLanguage = "th",
            avatarUrl = "https://picsum.photos/seed/alexey/200"
        )
    )

    val currentUser: StateFlow<User?> = currentUserState.asStateFlow()

    fun login(email: String, pass: String): Boolean {
        currentUserState.value = User(
            id = "user_me",
            displayName = if (email.contains("alex")) "Алексей Смирнов" else email.substringBefore("@"),
            email = email,
            nativeLanguage = "ru",
            preferredTranslationLanguage = "th"
        )
        return true
    }

    fun register(email: String, pass: String, name: String, nativeLang: String): Boolean {
        currentUserState.value = User(
            id = "user_${System.currentTimeMillis()}",
            displayName = name,
            email = email,
            nativeLanguage = nativeLang,
            preferredTranslationLanguage = if (nativeLang == "ru") "th" else "ru"
        )
        return true
    }

    fun updateLanguages(nativeLang: String, targetLang: String) {
        val curr = currentUserState.value ?: return
        currentUserState.value = curr.copy(
            nativeLanguage = nativeLang,
            preferredTranslationLanguage = targetLang
        )
    }

    fun logout() {
        currentUserState.value = null
    }
}
