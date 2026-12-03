package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.UserProfile
import com.example.ui.AiraMainUiState
import com.example.ui.components.ConnectionStatusBadge
import com.example.ui.components.LanguageSelectorPill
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
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiState: AiraMainUiState,
    onBack: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSetAutoSpeak: (Boolean) -> Unit,
    onSetForceOffline: (Boolean) -> Unit,
    onSetSpeechRate: (Float) -> Unit,
    onSetReminderNotifications: (Boolean) -> Unit,
    onSetBackendEndpoint: (String) -> Unit,
    onReplayOnboarding: () -> Unit
) {
    BackHandler { onBack() }

    var showProfileDialog by remember { mutableStateOf(false) }
    var endpointDraft by remember(uiState.userProfile.backendEndpoint) {
        mutableStateOf(uiState.userProfile.backendEndpoint)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetReminderNotifications(granted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AiraVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = AiraTextPrimary
                        )
                    }
                    Text(
                        text = "Profile & Settings",
                        style = MaterialTheme.typography.titleLarge,
                        color = AiraTextPrimary
                    )
                }
                ConnectionStatusBadge(mode = uiState.connectionMode)
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // User Profile Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = AiraCard,
                        border = BorderStroke(1.dp, AiraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(AiraDeepPurple, AiraSoftPink))
                                    )
                            ) {
                                Text(
                                    text = uiState.userProfile.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AiraOnSoftPink,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.userProfile.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AiraTextPrimary
                                )
                                Text(
                                    text = uiState.userProfile.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiraTextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${uiState.memories.size} memories • ${uiState.notes.size} notes • ${uiState.reminders.size} reminders",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AiraSoftPink
                                )
                            }
                            IconButton(
                                onClick = { showProfileDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("edit_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit profile",
                                    tint = AiraSoftPink
                                )
                            }
                        }
                    }
                }

                // Language & Connection
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = AiraCard,
                        border = BorderStroke(1.dp, AiraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Text(
                                text = "Conversation & Connectivity",
                                style = MaterialTheme.typography.titleMedium,
                                color = AiraSoftPink
                            )
                            Column {
                                Text(
                                    text = "Conversation Language",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AiraTextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LanguageSelectorPill(
                                    selected = uiState.userProfile.preferredLanguage,
                                    onSelect = onSelectLanguage
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = AiraLavender,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Force Offline Mode",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AiraTextPrimary
                                        )
                                        Text(
                                            text = "Run locally using Room even when internet is available",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiraTextSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = uiState.userProfile.forceOfflineMode,
                                    onCheckedChange = onSetForceOffline,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = AiraOnSoftPink,
                                        checkedTrackColor = AiraSoftPink
                                    ),
                                    modifier = Modifier.testTag("settings_offline_switch")
                                )
                            }
                        }
                    }
                }

                // Voice & TTS Settings
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = AiraCard,
                        border = BorderStroke(1.dp, AiraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Text(
                                text = "Voice & Speech",
                                style = MaterialTheme.typography.titleMedium,
                                color = AiraSoftPink
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = AiraLavender,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Auto-Speak AI Replies",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AiraTextPrimary
                                        )
                                        Text(
                                            text = if (uiState.isSinhalaTtsSupported) {
                                                "English & Sinhala TTS voices detected"
                                            } else {
                                                "English TTS ready (Sinhala falls back to EN voice)"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiraTextSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = uiState.userProfile.autoSpeakReplies,
                                    onCheckedChange = onSetAutoSpeak,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = AiraOnSoftPink,
                                        checkedTrackColor = AiraSoftPink
                                    )
                                )
                            }

                            Column {
                                val pct = (uiState.userProfile.speechRate * 100).roundToInt()
                                Text(
                                    text = "Voice Speed: $pct%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AiraTextPrimary
                                )
                                Slider(
                                    value = uiState.userProfile.speechRate,
                                    onValueChange = onSetSpeechRate,
                                    valueRange = 0.7f..1.4f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = AiraSoftPink,
                                        activeTrackColor = AiraDeepPurple
                                    )
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = null,
                                        tint = AiraLavender,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Reminder Alerts Permission",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AiraTextPrimary
                                        )
                                        Text(
                                            text = "Allow notification permission for scheduled reminders",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiraTextSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = uiState.userProfile.reminderNotificationsEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onSetReminderNotifications(wantEnable)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = AiraOnSoftPink,
                                        checkedTrackColor = AiraSoftPink
                                    )
                                )
                            }
                        }
                    }
                }

                // Cloudflare AI Backend Configuration
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = AiraCard,
                        border = BorderStroke(1.dp, AiraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AiraSoftPink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cloudflare AI Backend",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AiraSoftPink
                                )
                            }
                            Text(
                                text = "Connected via HTTP POST ({\"message\" -> \"reply\"}) with Sinhala & English UTF-8 support. No API keys are stored inside the APK.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AiraTextSecondary
                            )
                            OutlinedTextField(
                                value = endpointDraft,
                                onValueChange = { endpointDraft = it },
                                label = { Text("Cloudflare Worker URL") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_backend_url_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onSetBackendEndpoint(endpointDraft) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AiraDeepPurple,
                                        contentColor = AiraTextPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("settings_save_backend_button")
                                ) {
                                    Text("Save URL")
                                }
                                OutlinedButton(
                                    onClick = {
                                        endpointDraft = UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL
                                        onSetBackendEndpoint(UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL)
                                    },
                                    border = BorderStroke(1.dp, AiraBorder),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("settings_reset_backend_button")
                                ) {
                                    Text("Reset Default", color = AiraTextSecondary)
                                }
                            }
                        }
                    }
                }

                // Privacy & Onboarding
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = AiraCard,
                        border = BorderStroke(1.dp, AiraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = AiraLavender,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Privacy & App",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AiraTextPrimary
                                )
                            }
                            Text(
                                text = "Free & private companion. All memories, notes, reminders, and chat history stay on-device in Room.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AiraTextSecondary
                            )
                            OutlinedButton(
                                onClick = onReplayOnboarding,
                                border = BorderStroke(1.dp, AiraBorder),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = AiraSoftPink,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Replay Onboarding", color = AiraTextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        var nameDraft by remember { mutableStateOf(uiState.userProfile.name) }
        var bioDraft by remember { mutableStateOf(uiState.userProfile.bio) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = AiraCardHigh,
            title = { Text("Edit User Profile", color = AiraTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bioDraft,
                        onValueChange = { bioDraft = it },
                        label = { Text("Bio / About You") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameDraft, bioDraft)
                        showProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AiraSoftPink, contentColor = AiraOnSoftPink)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Cancel", color = AiraTextSecondary)
                }
            }
        )
    }
}
