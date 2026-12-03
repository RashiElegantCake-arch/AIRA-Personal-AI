package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.entity.ChatMessageEntity
import com.example.domain.model.AppLanguage
import com.example.domain.model.ConnectionMode
import com.example.ui.AiraMainUiState
import com.example.ui.components.ConnectionStatusBadge
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.theme.AiraBorder
import com.example.ui.theme.AiraCard
import com.example.ui.theme.AiraCardHigh
import com.example.ui.theme.AiraDeepPurple
import com.example.ui.theme.AiraErrorRose
import com.example.ui.theme.AiraLavender
import com.example.ui.theme.AiraOfflineAmber
import com.example.ui.theme.AiraOnSoftPink
import com.example.ui.theme.AiraPurpleContainer
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraTextMuted
import com.example.ui.theme.AiraTextPrimary
import com.example.ui.theme.AiraTextSecondary
import com.example.ui.theme.AiraVoid
import com.example.voice.SpeechInputState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    uiState: AiraMainUiState,
    initialDraftPrompt: String?,
    onConsumeDraftPrompt: () -> Unit,
    onSendMessage: (String) -> Unit,
    onRetryLastMessage: () -> Unit,
    onUseOfflineFallback: () -> Unit,
    onDismissAiError: () -> Unit,
    onSpeakMessage: (String, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onClearSpeechState: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenVoiceMode: () -> Unit,
    onClearHistory: () -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = null
            onStartListening()
        } else {
            permissionDeniedNote = "Microphone permission denied. You can still type in Sinhala or English."
        }
    }

    LaunchedEffect(initialDraftPrompt) {
        if (!initialDraftPrompt.isNullOrBlank()) {
            inputText = initialDraftPrompt
            onConsumeDraftPrompt()
        }
    }

    LaunchedEffect(uiState.speechState) {
        when (val s = uiState.speechState) {
            is SpeechInputState.Success -> {
                inputText = s.recognizedText
                onClearSpeechState()
            }
            else -> Unit
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.isGeneratingReply) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(AiraVoid)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top Chat Header
            Surface(
                color = AiraCard.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, AiraBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ConnectionStatusBadge(mode = uiState.connectionMode)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenVoiceMode,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("chat_voice_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = "Open Voice Mode",
                                    tint = AiraSoftPink
                                )
                            }
                            if (uiState.messages.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearHistory,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("chat_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteSweep,
                                        contentDescription = "Clear chat history",
                                        tint = AiraTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LanguageSelectorPill(
                            selected = uiState.userProfile.preferredLanguage,
                            onSelect = onSelectLanguage
                        )
                        if (uiState.isTtsSpeaking) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AiraSoftPink.copy(alpha = 0.2f),
                                onClick = onStopSpeaking
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = "Stop speaking",
                                        tint = AiraSoftPink,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Stop TTS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AiraSoftPink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Connection / AI Notice Banner
            val bannerText = when (uiState.connectionMode) {
                ConnectionMode.ONLINE_READY ->
                    "Connected to AIRA Cloudflare AI • Supports සිංහල & English"
                ConnectionMode.OFFLINE_NO_NETWORK ->
                    "No internet detected — switched automatically to Offline Mode (Room)."
                ConnectionMode.OFFLINE_MANUAL ->
                    "Offline Mode active — responses & storage run 100% locally."
            }
            Surface(
                color = if (uiState.connectionMode == ConnectionMode.ONLINE_READY) {
                    AiraDeepPurple.copy(alpha = 0.16f)
                } else {
                    AiraOfflineAmber.copy(alpha = 0.12f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = bannerText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uiState.connectionMode == ConnectionMode.ONLINE_READY) AiraLavender else AiraOfflineAmber,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Messages List
            if (uiState.messages.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_aira_avatar),
                            contentDescription = "AIRA avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Start a conversation in සිංහල or English",
                            style = MaterialTheme.typography.titleMedium,
                            color = AiraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try \"Remember that I love iced coffee\" or \"සටහනක්: හෙට පොත් ගන්න\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = AiraTextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(uiState.messages, key = { it.id }) { msg ->
                        ChatBubble(
                            message = msg,
                            onSpeak = { onSpeakMessage(msg.content, msg.languageCode) }
                        )
                    }

                    if (uiState.isGeneratingReply) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = AiraCard,
                                border = BorderStroke(1.dp, AiraDeepPurple.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .testTag("chat_loading_indicator")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = AiraSoftPink,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (uiState.connectionMode == ConnectionMode.ONLINE_READY) {
                                            "AIRA is replying via Cloudflare AI..."
                                        } else {
                                            "AIRA is thinking..."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiraLavender
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // AI Backend Error Banner
            AnimatedVisibility(visible = !uiState.aiErrorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AiraErrorRose.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AiraErrorRose.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("chat_error_banner")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "AI request error",
                                tint = AiraErrorRose,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.aiErrorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = AiraTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissAiError,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("chat_dismiss_error_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss error",
                                    tint = AiraTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (!uiState.lastFailedPrompt.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = onRetryLastMessage,
                                    enabled = !uiState.isGeneratingReply,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AiraSoftPink,
                                        contentColor = AiraOnSoftPink
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("chat_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = onUseOfflineFallback,
                                    enabled = !uiState.isGeneratingReply,
                                    border = BorderStroke(1.dp, AiraBorder),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("chat_offline_fallback_button")
                                ) {
                                    Text(
                                        text = "Use Offline Reply",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AiraLavender
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                TextButton(onClick = onDismissAiError) {
                                    Text(
                                        text = "Dismiss",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AiraTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Speech status / Error / Permission feedback
            AnimatedVisibility(
                visible = uiState.speechState !is SpeechInputState.Idle || permissionDeniedNote != null
            ) {
                val (msgText, isErr) = when (val s = uiState.speechState) {
                    is SpeechInputState.Listening -> {
                        val preview = if (s.partialText.isNotBlank()) " \"${s.partialText}\"" else ""
                        "Listening (${uiState.userProfile.preferredLanguage.nativeLabel})...$preview" to false
                    }
                    is SpeechInputState.Error -> s.message to true
                    else -> (permissionDeniedNote ?: "") to true
                }
                if (msgText.isNotBlank()) {
                    Surface(
                        color = if (isErr) AiraErrorRose.copy(alpha = 0.14f) else AiraPinkContainerCompat,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = msgText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isErr) AiraErrorRose else AiraSoftPink,
                                modifier = Modifier.weight(1f)
                            )
                            if (uiState.speechState is SpeechInputState.Listening) {
                                IconButton(
                                    onClick = onStopListening,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = "Stop listening",
                                        tint = AiraSoftPink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Input Bar
            Surface(
                color = AiraCard,
                border = BorderStroke(1.dp, AiraBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    val isListening = uiState.speechState is SpeechInputState.Listening
                    Surface(
                        shape = CircleShape,
                        color = if (isListening) AiraSoftPink else AiraCardHigh,
                        border = BorderStroke(1.dp, if (isListening) AiraSoftPink else AiraBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_mic_button"),
                        onClick = {
                            if (isListening) {
                                onStopListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    permissionDeniedNote = null
                                    onStartListening()
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isListening) "Stop voice input" else "Start voice input",
                                tint = if (isListening) AiraOnSoftPink else AiraSoftPink
                            )
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (uiState.userProfile.preferredLanguage == AppLanguage.SINHALA) {
                                    "සිංහලෙන් හෝ English වලින් අසන්න..."
                                } else {
                                    "Message AIRA in English or සිංහල..."
                                },
                                maxLines = 1
                            )
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AiraSoftPink,
                            unfocusedBorderColor = AiraBorder,
                            focusedContainerColor = AiraVoid,
                            unfocusedContainerColor = AiraVoid,
                            focusedTextColor = AiraTextPrimary,
                            unfocusedTextColor = AiraTextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input")
                    )

                    val canSend = inputText.isNotBlank() && !uiState.isGeneratingReply
                    Surface(
                        shape = CircleShape,
                        color = if (canSend) AiraSoftPink else AiraCardHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button"),
                        onClick = {
                            if (canSend) {
                                val text = inputText
                                inputText = ""
                                onSendMessage(text)
                            }
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (uiState.isGeneratingReply) {
                                CircularProgressIndicator(
                                    color = AiraSoftPink,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send message",
                                    tint = if (canSend) AiraOnSoftPink else AiraTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val AiraPinkContainerCompat = Color(0xFF3A162D)

@Composable
private fun ChatBubble(
    message: ChatMessageEntity,
    onSpeak: () -> Unit
) {
    val timeString = remember(message.timestamp) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp))
    }

    Row(
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!message.isFromUser) {
            Image(
                painter = painterResource(id = R.drawable.img_aira_avatar),
                contentDescription = "AIRA",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .align(Alignment.Bottom)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.isFromUser) 20.dp else 6.dp,
                bottomEnd = if (message.isFromUser) 6.dp else 20.dp
            ),
            color = if (message.isFromUser) AiraPurpleContainer else AiraCard,
            border = BorderStroke(
                width = 1.dp,
                color = if (message.isFromUser) AiraDeepPurple.copy(alpha = 0.65f) else AiraBorder
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AiraTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buildString {
                            append(timeString)
                            if (!message.isFromUser) {
                                append(if (message.isOfflineGenerated) " • Offline" else " • Cloudflare AI")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = AiraTextMuted
                    )
                    if (!message.isFromUser) {
                        IconButton(
                            onClick = onSpeak,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Read reply aloud",
                                tint = AiraSoftPink,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
