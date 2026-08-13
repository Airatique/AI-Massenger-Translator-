package com.example.data

import com.example.model.AppSettings
import com.example.model.TranslationDisplayMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SettingsRepository {
    private val settingsState = MutableStateFlow(AppSettings())

    val settings: StateFlow<AppSettings> = settingsState.asStateFlow()

    fun updateSettings(newSettings: AppSettings) {
        settingsState.value = newSettings
    }

    fun setDisplayMode(mode: TranslationDisplayMode) {
        settingsState.value = settingsState.value.copy(displayMode = mode)
    }

    fun setMyLanguage(lang: String) {
        settingsState.value = settingsState.value.copy(myLanguage = lang)
    }

    fun setTargetLanguage(lang: String) {
        settingsState.value = settingsState.value.copy(targetTranslationLanguage = lang)
    }

    fun toggleAutoTranslate(enabled: Boolean) {
        settingsState.value = settingsState.value.copy(autoTranslateMessages = enabled)
    }

    fun toggleLiveSubtitles(enabled: Boolean) {
        settingsState.value = settingsState.value.copy(liveCallSubtitles = enabled)
    }
}
