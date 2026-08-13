package com.example.model

data class Contact(
    val id: String,
    val user: User,
    val isOnline: Boolean = true,
    val statusText: String? = null
)
