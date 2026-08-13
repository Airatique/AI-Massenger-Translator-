package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioStatus
import com.example.model.Message
import com.example.model.TranslationDisplayMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessageBubble(
    message: Message,
    isFromMe: Boolean,
    displayMode: TranslationDisplayMode = TranslationDisplayMode.BOTH,
    modifier: Modifier = Modifier
) {
    val alignment = if (isFromMe) Alignment.End else Alignment.Start
    val bubbleShape = if (isFromMe) {
        RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
    }

    val backgroundColor = if (isFromMe) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = if (isFromMe) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = bubbleShape,
            color = backgroundColor,
            shadowElevation = 1.dp,
            modifier = Modifier
                .width(280.dp)
                .testTag("message_bubble_${message.id}")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Voice message controls if isVoiceMessage
                if (message.isVoiceMessage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = { },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(contentColor.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play voice",
                                tint = contentColor
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Голосовое сообщение • 0:0${message.voiceDurationSec}",
                                fontSize = 12.sp,
                                color = contentColor.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            // Simple waveform placeholder line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(contentColor.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Text Display depending on TranslationDisplayMode
                val showOriginal = displayMode == TranslationDisplayMode.BOTH || displayMode == TranslationDisplayMode.ORIGINAL_ONLY
                val showTranslation = (displayMode == TranslationDisplayMode.BOTH || displayMode == TranslationDisplayMode.TRANSLATION_ONLY) && message.translation != null

                if (showTranslation && message.translation != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = message.translation.translatedText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor
                        )
                    }

                    if (showOriginal) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = message.originalText,
                            fontSize = 12.sp,
                            color = contentColor.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    Text(
                        text = message.originalText,
                        fontSize = 15.sp,
                        color = contentColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Footer with time & translation badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (message.translation != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI translated",
                                modifier = Modifier.size(12.dp),
                                tint = contentColor.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = message.translation.provider,
                                fontSize = 10.sp,
                                color = contentColor.copy(alpha = 0.8f)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                    Text(
                        text = timeFormat.format(Date(message.createdAt)),
                        fontSize = 10.sp,
                        color = contentColor.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
