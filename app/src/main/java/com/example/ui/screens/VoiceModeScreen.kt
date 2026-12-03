package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.model.AppLanguage
import com.example.ui.AiraMainUiState
import com.example.ui.components.AiraGlowingAvatar
import com.example.ui.components.ConnectionStatusBadge
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.theme.AiraBorder
import com.example.ui.theme.AiraCard
import com.example.ui.theme.AiraDeepPurple
import com.example.ui.theme.AiraErrorRose
import com.example.ui.theme.AiraLavender
import com.example.ui.theme.AiraOfflineAmber
import com.example.ui.theme.AiraOnSoftPink
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraTextPrimary
import com.example.ui.theme.AiraTextSecondary
import com.example.ui.theme.AiraVoid
import com.example.voice.SpeechInputState

@Composable
fun VoiceModeScreen(
    uiState: AiraMainUiState,
    onBack: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onClearSpeechState: () -> Unit,
    onSendVoicePrompt: (String) -> Unit,
    onRetryLastMessage: () -> Unit,
    onUseOfflineFallback: () -> Unit,
    onDismissAiError: () -> Unit,
    onSpeakReply: (String, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var lastTranscript by remember { mutableStateOf("") }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val audioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            onStartListening()
        } else {
            permissionMessage = "Microphone permission is needed for Voice Mode. You can switch back to Chat to type."
        }
    }

    LaunchedEffect(uiState.speechState) {
        when (val s = uiState.speechState) {
            is SpeechInputState.Success -> {
                lastTranscript = s.recognizedText
                onClearSpeechState()
                onSendVoicePrompt(s.recognizedText)
            }
            is SpeechInputState.Listening -> {
                if (s.partialText.isNotBlank()) {
                    lastTranscript = s.partialText
                }
            }
            else -> Unit
        }
    }

    val isListening = uiState.speechState is SpeechInputState.Listening
    val rms = (uiState.speechState as? SpeechInputState.Listening)?.rmsDb ?: 0f
    val latestAiraReply = uiState.messages.lastOrNull { !it.isFromUser }

    val waveTransition = rememberInfiniteTransition(label = "voice_wave")
    val wavePulse by waveTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(AiraVoid, Color(0xFF150B28), AiraVoid)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            // Top bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            onStopListening()
                            onStopSpeaking()
                            onBack()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = AiraTextPrimary
                        )
                    }
                    ConnectionStatusBadge(mode = uiState.connectionMode)
                    Spacer(modifier = Modifier.size(48.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                LanguageSelectorPill(
                    selected = uiState.userProfile.preferredLanguage,
                    onSelect = onSelectLanguage
                )
                if (!uiState.isSinhalaTtsSupported &&
                    uiState.userProfile.preferredLanguage == AppLanguage.SINHALA
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sinhala TTS voice data not installed on device; replies display clearly and fall back to English voice.",
                        style = MaterialTheme.typography.labelSmall,
                        color = AiraOfflineAmber,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Center Visualizer + Avatar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(260.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val activeFactor = when {
                        isListening -> 1f + (rms / 16f)
                        uiState.isTtsSpeaking -> wavePulse
                        else -> 1f
                    }
                    val baseR = size.minDimension * 0.34f
                    drawCircle(
                        color = AiraDeepPurple.copy(alpha = if (isListening) 0.35f else 0.16f),
                        radius = baseR * 1.42f * activeFactor,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = AiraSoftPink.copy(alpha = if (isListening || uiState.isTtsSpeaking) 0.45f else 0.18f),
                        radius = baseR * 1.2f * activeFactor,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                AiraGlowingAvatar(
                    size = 148.dp,
                    isActivePulse = isListening || uiState.isTtsSpeaking || uiState.isGeneratingReply
                )
            }

            // Status + Transcript + Reply Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                val statusLabel = when {
                    isListening -> "Listening in ${uiState.userProfile.preferredLanguage.nativeLabel}..."
                    uiState.isGeneratingReply -> "AIRA is thinking..."
                    uiState.isTtsSpeaking -> "AIRA is speaking..."
                    else -> "Tap the microphone to talk to AIRA"
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = AiraSoftPink,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (lastTranscript.isNotBlank()) {
                    Text(
                        text = "\"$lastTranscript\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AiraLavender,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                val speechError = (uiState.speechState as? SpeechInputState.Error)?.message ?: permissionMessage
                val combinedError = speechError ?: uiState.aiErrorMessage
                if (!combinedError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AiraErrorRose.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, AiraErrorRose.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_error_banner")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = combinedError,
                                style = MaterialTheme.typography.bodySmall,
                                color = AiraErrorRose,
                                textAlign = TextAlign.Center
                            )
                            if (speechError == null && !uiState.lastFailedPrompt.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onRetryLastMessage,
                                        enabled = !uiState.isGeneratingReply,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AiraSoftPink,
                                            contentColor = AiraOnSoftPink
                                        ),
                                        modifier = Modifier.testTag("voice_retry_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry")
                                    }
                                    OutlinedButton(
                                        onClick = onUseOfflineFallback,
                                        enabled = !uiState.isGeneratingReply,
                                        border = BorderStroke(1.dp, AiraBorder),
                                        modifier = Modifier.testTag("voice_offline_fallback_button")
                                    ) {
                                        Text("Offline Reply", color = AiraLavender)
                                    }
                                    TextButton(onClick = onDismissAiError) {
                                        Text("Dismiss", color = AiraTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                if (uiState.isGeneratingReply) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = AiraSoftPink,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Contacting AIRA AI...",
                            style = MaterialTheme.typography.labelMedium,
                            color = AiraLavender
                        )
                    }
                }

                if (latestAiraReply != null) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = AiraCard.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, AiraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "AIRA",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AiraSoftPink
                                )
                                IconButton(
                                    onClick = {
                                        if (uiState.isTtsSpeaking) {
                                            onStopSpeaking()
                                        } else {
                                            onSpeakReply(latestAiraReply.content, latestAiraReply.languageCode)
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isTtsSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (uiState.isTtsSpeaking) "Stop voice" else "Speak reply",
                                        tint = AiraSoftPink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = latestAiraReply.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AiraTextPrimary,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Big Mic Orb
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isListening) AiraErrorRose else AiraSoftPink,
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .size(76.dp)
                            .testTag("voice_mode_mic_button"),
                        onClick = {
                            if (isListening) {
                                onStopListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    permissionMessage = null
                                    onStartListening()
                                } else {
                                    audioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isListening) "Stop listening" else "Speak to AIRA",
                                tint = AiraOnSoftPink,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    if (uiState.isTtsSpeaking) {
                        Spacer(modifier = Modifier.width(18.dp))
                        Surface(
                            shape = CircleShape,
                            color = AiraCard,
                            border = BorderStroke(1.dp, AiraSoftPink),
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("voice_mode_stop_tts_button"),
                            onClick = onStopSpeaking
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "Mute AIRA",
                                    tint = AiraSoftPink
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Offline speech & local Room memory enabled",
                    style = MaterialTheme.typography.labelSmall,
                    color = AiraTextSecondary
                )
            }
        }
    }
}
