package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.ConnectionMode
import com.example.ui.AiraMainUiState
import com.example.ui.components.AiraGlowingAvatar
import com.example.ui.components.ConnectionStatusBadge
import com.example.ui.theme.AiraBorder
import com.example.ui.theme.AiraCard
import com.example.ui.theme.AiraCardHigh
import com.example.ui.theme.AiraDeepPurple
import com.example.ui.theme.AiraLavender
import com.example.ui.theme.AiraOnSoftPink
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraTextPrimary
import com.example.ui.theme.AiraTextSecondary
import com.example.ui.theme.AiraVoid

@Composable
fun HomeScreen(
    uiState: AiraMainUiState,
    onOpenChat: (String?) -> Unit,
    onOpenVoiceMode: () -> Unit,
    onOpenMemories: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val greeting = when (uiState.userProfile.preferredLanguage) {
        AppLanguage.SINHALA -> "ආයුබෝවන්, ${uiState.userProfile.name}"
        else -> "Hello, ${uiState.userProfile.name}"
    }
    val subGreeting = when (uiState.connectionMode) {
        ConnectionMode.ONLINE_READY -> "Online AI Placeholder ready • Local vault active"
        ConnectionMode.OFFLINE_NO_NETWORK -> "No internet • AIRA is running in Offline Mode"
        ConnectionMode.OFFLINE_MANUAL -> "Offline Mode enabled • Everything stays local"
    }

    val starterPrompts = listOf(
        "ආයුබෝවන් AIRA, කොහොමද?",
        "Remember my favorite color is deep purple",
        "මතක තියාගන්න හෙට උදේ 8ට රැස්වීමක්",
        "Remind me to drink water",
        "Note: Weekend study checklist"
    )

    val pendingReminders = uiState.reminders.count { !it.isCompleted }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AiraVoid)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AiraDeepPurple.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.2f),
                        radius = size.width * 0.85f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AiraSoftPink.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.8f, size.height * 0.35f),
                        radius = size.width * 0.55f
                    )
                )
            }
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ConnectionStatusBadge(
                        mode = uiState.connectionMode,
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_connection_badge")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = AiraCard,
                            border = BorderStroke(1.dp, AiraBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenSettings)
                                .testTag("home_profile_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "User profile and settings",
                                    tint = AiraSoftPink,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = AiraTextSecondary
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = AiraCard.copy(alpha = 0.82f),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            colors = listOf(AiraSoftPink.copy(alpha = 0.5f), AiraDeepPurple.copy(alpha = 0.5f))
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        AiraGlowingAvatar(
                            size = 128.dp,
                            isActivePulse = uiState.isTtsSpeaking || uiState.isGeneratingReply
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineMedium,
                            color = AiraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subGreeting,
                            style = MaterialTheme.typography.bodySmall,
                            color = AiraTextSecondary
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onOpenVoiceMode,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AiraSoftPink,
                                    contentColor = AiraOnSoftPink
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("home_voice_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Voice Mode",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenChat(null) },
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, AiraDeepPurple),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = AiraCardHigh,
                                    contentColor = AiraTextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("home_open_chat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    tint = AiraLavender,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ask AIRA",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.connectionMode == ConnectionMode.ONLINE_READY) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AiraDeepPurple.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AiraDeepPurple.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AiraSoftPink,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Online AI uses a placeholder interface. Live Gemini cloud responses require Firebase AI Logic.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AiraLavender
                            )
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Try asking AIRA (සිංහල / English)",
                        style = MaterialTheme.typography.titleSmall,
                        color = AiraTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(starterPrompts) { prompt ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = AiraCard,
                                border = BorderStroke(1.dp, AiraBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenChat(prompt) }
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiraSoftPink,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Personal Offline Vault",
                        style = MaterialTheme.typography.titleSmall,
                        color = AiraTextPrimary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HomeVaultCard(
                            icon = Icons.Rounded.Psychology,
                            title = "Memories",
                            count = "${uiState.memories.size}",
                            accent = AiraSoftPink,
                            onClick = onOpenMemories,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_memories_card")
                        )
                        HomeVaultCard(
                            icon = Icons.Rounded.EditNote,
                            title = "Notes",
                            count = "${uiState.notes.size}",
                            accent = AiraLavender,
                            onClick = onOpenNotes,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_notes_card")
                        )
                        HomeVaultCard(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Reminders",
                            count = "$pendingReminders",
                            accent = AiraDeepPurple,
                            onClick = onOpenReminders,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_reminders_card")
                        )
                    }
                }
            }

            if (uiState.messages.isNotEmpty()) {
                val lastMessage = uiState.messages.last()
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AiraCard,
                        border = BorderStroke(1.dp, AiraBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenChat(null) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Last Conversation",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AiraSoftPink
                                )
                                Text(
                                    text = "Continue →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AiraLavender
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lastMessage.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AiraTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeVaultCard(
    icon: ImageVector,
    title: String,
    count: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AiraCard,
        border = BorderStroke(1.dp, AiraBorder),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = count,
                style = MaterialTheme.typography.headlineSmall,
                color = AiraTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = AiraTextSecondary
            )
        }
    }
}
