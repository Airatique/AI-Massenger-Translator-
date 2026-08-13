package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuthRepository
import com.example.data.SettingsRepository
import com.example.model.TranslationDisplayMode
import com.example.ui.components.UserAvatar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToDiagnostics: () -> Unit,
    onLogout: () -> Unit
) {
    val settings by SettingsRepository.settings.collectAsState()
    val currentUser by AuthRepository.currentUser.collectAsState()

    var showDisplayModeMenu by remember { mutableStateOf(false) }
    var showMyLangMenu by remember { mutableStateOf(false) }
    var showTargetLangMenu by remember { mutableStateOf(false) }

    val languages = listOf(
        "ru" to "Русский (RU)",
        "th" to "ไทย (Thai)",
        "en" to "English (EN)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки AI Messenger", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // User profile card
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        name = currentUser?.displayName ?: "Пользователь",
                        avatarUrl = currentUser?.avatarUrl,
                        size = 56.dp,
                        isOnline = true
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = currentUser?.displayName ?: "Пользователь",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentUser?.email ?: "",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "ЯЗЫК И ПЕРЕВОД",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
            )

            // My Language Setting
            SettingItem(
                title = "Мой родной язык (My Language)",
                subtitle = languages.find { it.first == settings.myLanguage }?.second ?: "Русский",
                icon = Icons.Default.Language,
                onClick = { showMyLangMenu = true }
            )
            DropdownMenu(
                expanded = showMyLangMenu,
                onDismissRequest = { showMyLangMenu = false }
            ) {
                languages.forEach { (code, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            SettingsRepository.setMyLanguage(code)
                            showMyLangMenu = false
                        }
                    )
                }
            }

            // Target Translation Language Setting
            SettingItem(
                title = "Язык перевода (Translate incoming to)",
                subtitle = languages.find { it.first == settings.targetTranslationLanguage }?.second ?: "Thai",
                icon = Icons.Default.Translate,
                onClick = { showTargetLangMenu = true }
            )
            DropdownMenu(
                expanded = showTargetLangMenu,
                onDismissRequest = { showTargetLangMenu = false }
            ) {
                languages.forEach { (code, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            SettingsRepository.setTargetLanguage(code)
                            showTargetLangMenu = false
                        }
                    )
                }
            }

            // Display Mode Setting
            SettingItem(
                title = "Режим отображения текста",
                subtitle = settings.displayMode.labelRu,
                icon = Icons.Default.AutoAwesome,
                onClick = { showDisplayModeMenu = true }
            )
            DropdownMenu(
                expanded = showDisplayModeMenu,
                onDismissRequest = { showDisplayModeMenu = false }
            ) {
                TranslationDisplayMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = { Text(mode.labelRu) },
                        onClick = {
                            SettingsRepository.setDisplayMode(mode)
                            showDisplayModeMenu = false
                        }
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                text = "AI И ЗВОНКИ",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
            )

            // Auto-translate Switch
            SettingSwitchItem(
                title = "Автоперевод сообщений",
                subtitle = "Автоматически переводить входящие текст и голоса",
                icon = Icons.Default.AutoAwesome,
                checked = settings.autoTranslateMessages,
                onCheckedChange = { SettingsRepository.toggleAutoTranslate(it) }
            )

            // Live Call Subtitles Switch
            SettingSwitchItem(
                title = "AI Live Subtitles в звонках",
                subtitle = "Отображать субтитры перевода во время аудио/видео звонков",
                icon = Icons.Default.Subtitles,
                checked = settings.liveCallSubtitles,
                onCheckedChange = { SettingsRepository.toggleLiveSubtitles(it) }
            )

            // AI Provider
            SettingItem(
                title = "AI Модель перевода",
                subtitle = settings.preferredAiProvider,
                icon = Icons.Default.RecordVoiceOver,
                onClick = { }
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                text = "ДОПОЛНИТЕЛЬНО",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
            )

            // Developer Diagnostics (Hidden / Secondary Screen in Settings)
            SettingItem(
                title = "Developer Diagnostics",
                subtitle = "Статус подключения Gemini, Firebase, WebRTC, задержка AI",
                icon = Icons.Default.BugReport,
                onClick = onNavigateToDiagnostics,
                modifier = Modifier.testTag("settings_diagnostics_button")
            )

            // Logout
            SettingItem(
                title = "Выйти из аккаунта",
                subtitle = currentUser?.email ?: "",
                icon = Icons.Default.Logout,
                onClick = {
                    AuthRepository.logout()
                    onLogout()
                },
                titleColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("settings_logout_button")
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    titleColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (titleColor == MaterialTheme.colorScheme.error) titleColor else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = titleColor
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun SettingSwitchItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
