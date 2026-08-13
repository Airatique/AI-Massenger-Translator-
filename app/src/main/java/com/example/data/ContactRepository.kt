package com.example.data

import com.example.model.Contact
import com.example.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ContactRepository {
    private val contactsList = MutableStateFlow<List<Contact>>(
        listOf(
            Contact(
                id = "c1",
                user = User(
                    id = "user_somchai",
                    displayName = "Somchai Prasert (สมชาย)",
                    email = "somchai@thailand.com",
                    nativeLanguage = "th",
                    preferredTranslationLanguage = "ru",
                    avatarUrl = "https://picsum.photos/seed/somchai/200"
                ),
                isOnline = true,
                statusText = "Bangkok, Thailand • พูดภาษาไทย"
            ),
            Contact(
                id = "c2",
                user = User(
                    id = "user_sarah",
                    displayName = "Sarah Jenkins",
                    email = "sarah@london.uk",
                    nativeLanguage = "en",
                    preferredTranslationLanguage = "ru",
                    avatarUrl = "https://picsum.photos/seed/sarah/200"
                ),
                isOnline = false,
                statusText = "London, UK • Speaks English"
            ),
            Contact(
                id = "c3",
                user = User(
                    id = "user_mariya",
                    displayName = "Mariya Ivanova",
                    email = "mariya@moscow.ru",
                    nativeLanguage = "ru",
                    preferredTranslationLanguage = "th",
                    avatarUrl = "https://picsum.photos/seed/mariya/200"
                ),
                isOnline = true,
                statusText = "Москва, Россия • На связи"
            )
        )
    )

    val contacts: StateFlow<List<Contact>> = contactsList.asStateFlow()

    fun addContact(emailOrId: String): Boolean {
        val newContact = Contact(
            id = "c_${System.currentTimeMillis()}",
            user = User(
                id = "user_${System.currentTimeMillis()}",
                displayName = emailOrId.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = emailOrId,
                nativeLanguage = "th",
                preferredTranslationLanguage = "ru"
            ),
            isOnline = true,
            statusText = "Новый контакт"
        )
        contactsList.value = contactsList.value + newContact
        return true
    }
}
