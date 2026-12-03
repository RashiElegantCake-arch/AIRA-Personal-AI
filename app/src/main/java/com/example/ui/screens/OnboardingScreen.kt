package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.ui.components.AiraGlowingAvatar
import com.example.ui.theme.AiraBorder
import com.example.ui.theme.AiraCard
import com.example.ui.theme.AiraDeepPurple
import com.example.ui.theme.AiraOnSoftPink
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraTextPrimary
import com.example.ui.theme.AiraTextSecondary
import com.example.ui.theme.AiraVoid

@Composable
fun OnboardingScreen(
    initialName: String,
    initialLanguage: AppLanguage,
    onComplete: (String, AppLanguage) -> Unit
) {
    var name by remember { mutableStateOf(if (initialName == "Friend") "" else initialName) }
    var selectedLanguage by remember { mutableStateOf(initialLanguage) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(AiraVoid, Color(0xFF120B24), AiraVoid)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_hero),
                    contentDescription = "AIRA cosmic soundwave artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, AiraVoid.copy(alpha = 0.85f))
                            )
                        )
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    AiraGlowingAvatar(size = 96.dp, isActivePulse = true)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Meet AIRA",
                style = MaterialTheme.typography.displaySmall,
                color = AiraTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your Personal AI Companion • ආයුබෝවන්",
                style = MaterialTheme.typography.titleMedium,
                color = AiraSoftPink,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Private on-device memories, notes & reminders in Sinhala and English—automatically switching to Offline Mode whenever you disconnect.",
                style = MaterialTheme.typography.bodyMedium,
                color = AiraTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OnboardingFeaturePill(
                    icon = Icons.Rounded.Translate,
                    title = "Sinhala & English Conversations",
                    subtitle = "Speak or type naturally in සිංහල and English"
                )
                OnboardingFeaturePill(
                    icon = Icons.Rounded.Lock,
                    title = "Offline-First Room Vault",
                    subtitle = "Memories, notes, reminders & chats stay on your phone"
                )
                OnboardingFeaturePill(
                    icon = Icons.Rounded.Mic,
                    title = "Hands-Free Voice Mode",
                    subtitle = "On-device SpeechRecognizer & TextToSpeech replies"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("What should AIRA call you?") },
                placeholder = { Text("Enter your name (e.g., Kavindu)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AiraSoftPink,
                    unfocusedBorderColor = AiraBorder,
                    focusedContainerColor = AiraCard,
                    unfocusedContainerColor = AiraCard,
                    focusedLabelColor = AiraSoftPink,
                    unfocusedLabelColor = AiraTextSecondary,
                    focusedTextColor = AiraTextPrimary,
                    unfocusedTextColor = AiraTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Preferred Language",
                style = MaterialTheme.typography.titleSmall,
                color = AiraTextPrimary,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == selectedLanguage
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) AiraDeepPurple.copy(alpha = 0.35f) else AiraCard,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) AiraSoftPink else AiraBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedLanguage = lang }
                            .testTag("onboarding_lang_${lang.code}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                        ) {
                            Text(
                                text = lang.nativeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) AiraSoftPink else AiraTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = lang.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = AiraTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = { onComplete(name.ifBlank { "Friend" }, selectedLanguage) },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AiraSoftPink,
                    contentColor = AiraOnSoftPink
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_continue_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Begin with AIRA",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OnboardingFeaturePill(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AiraCard.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, AiraBorder)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(AiraDeepPurple.copy(alpha = 0.35f), AiraSoftPink.copy(alpha = 0.25f))
                        )
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = AiraSoftPink,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AiraTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AiraTextSecondary
                )
            }
        }
    }
}
