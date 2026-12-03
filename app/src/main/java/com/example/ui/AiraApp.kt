package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AiraGlowingAvatar
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VoiceModeScreen
import com.example.ui.theme.AiraPinkContainer
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraSurface
import com.example.ui.theme.AiraTextMuted
import com.example.ui.theme.AiraTextPrimary
import com.example.ui.theme.AiraVoid

object AiraRoutes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val MEMORY = "memory"
    const val NOTES = "notes"
    const val REMINDERS = "reminders"
    const val VOICE = "voice"
    const val SETTINGS = "settings"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topNavItems = listOf(
    TopNavItem(AiraRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopNavItem(AiraRoutes.CHAT, "Chat", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
    TopNavItem(AiraRoutes.MEMORY, "Memory", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    TopNavItem(AiraRoutes.NOTES, "Notes", Icons.Filled.EditNote, Icons.Outlined.EditNote),
    TopNavItem(AiraRoutes.REMINDERS, "Reminders", Icons.Filled.NotificationsActive, Icons.Outlined.NotificationsActive)
)

@Composable
fun AiraApp(
    viewModel: AiraViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (!uiState.isPreferencesLoaded) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(AiraVoid)
        ) {
            AiraGlowingAvatar(size = 112.dp, isActivePulse = true)
        }
        return
    }

    if (!uiState.userProfile.onboardingCompleted) {
        OnboardingScreen(
            initialName = uiState.userProfile.name,
            initialLanguage = uiState.userProfile.preferredLanguage,
            onComplete = { name, lang ->
                viewModel.completeOnboarding(name, lang)
            }
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topNavItems.map { it.route }
    var draftChatPrompt by remember { mutableStateOf<String?>(null) }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AiraVoid)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = AiraVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar(
                        containerColor = AiraSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AiraSoftPink,
                                    selectedTextColor = AiraSoftPink,
                                    indicatorColor = AiraPinkContainer,
                                    unselectedIconColor = AiraTextMuted,
                                    unselectedTextColor = AiraTextMuted
                                ),
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(
                        containerColor = AiraSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AiraSoftPink,
                                    selectedTextColor = AiraSoftPink,
                                    indicatorColor = AiraPinkContainer,
                                    unselectedIconColor = AiraTextMuted,
                                    unselectedTextColor = AiraTextMuted
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AiraRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AiraRoutes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onOpenChat = { prompt ->
                                if (!prompt.isNullOrBlank()) {
                                    draftChatPrompt = prompt
                                }
                                navigateToTab(AiraRoutes.CHAT)
                            },
                            onOpenVoiceMode = { navController.navigate(AiraRoutes.VOICE) },
                            onOpenMemories = { navigateToTab(AiraRoutes.MEMORY) },
                            onOpenNotes = { navigateToTab(AiraRoutes.NOTES) },
                            onOpenReminders = { navigateToTab(AiraRoutes.REMINDERS) },
                            onOpenSettings = { navController.navigate(AiraRoutes.SETTINGS) }
                        )
                    }

                    composable(AiraRoutes.CHAT) {
                        ChatScreen(
                            uiState = uiState,
                            initialDraftPrompt = draftChatPrompt,
                            onConsumeDraftPrompt = { draftChatPrompt = null },
                            onSendMessage = { viewModel.sendMessage(it) },
                            onRetryLastMessage = { viewModel.retryLastMessage() },
                            onUseOfflineFallback = { viewModel.useOfflineReplyForLastFailedPrompt() },
                            onDismissAiError = { viewModel.dismissAiError() },
                            onSpeakMessage = { text, lang -> viewModel.speakMessage(text, lang) },
                            onStopSpeaking = { viewModel.stopSpeaking() },
                            onStartListening = { viewModel.startVoiceListening() },
                            onStopListening = { viewModel.stopVoiceListening() },
                            onClearSpeechState = { viewModel.clearSpeechState() },
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onOpenVoiceMode = { navController.navigate(AiraRoutes.VOICE) },
                            onClearHistory = { viewModel.clearChatHistory() }
                        )
                    }

                    composable(AiraRoutes.MEMORY) {
                        MemoryScreen(
                            memories = uiState.memories,
                            onSaveMemory = { id, title, content, category, importance ->
                                viewModel.addOrUpdateMemory(id, title, content, category, importance)
                            },
                            onDeleteMemory = { viewModel.deleteMemory(it) }
                        )
                    }

                    composable(AiraRoutes.NOTES) {
                        NotesScreen(
                            notes = uiState.notes,
                            onSaveNote = { id, title, body, tag, pinned ->
                                viewModel.saveNote(id, title, body, tag, pinned)
                            },
                            onTogglePin = { viewModel.toggleNotePin(it) },
                            onDeleteNote = { viewModel.deleteNote(it) }
                        )
                    }

                    composable(AiraRoutes.REMINDERS) {
                        RemindersScreen(
                            reminders = uiState.reminders,
                            onSaveReminder = { id, title, desc, due ->
                                viewModel.saveReminder(id, title, desc, due)
                            },
                            onToggleCompleted = { viewModel.toggleReminderCompleted(it) },
                            onDeleteReminder = { viewModel.deleteReminder(it) }
                        )
                    }

                    composable(AiraRoutes.VOICE) {
                        VoiceModeScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onStartListening = { viewModel.startVoiceListening() },
                            onStopListening = { viewModel.stopVoiceListening() },
                            onClearSpeechState = { viewModel.clearSpeechState() },
                            onSendVoicePrompt = { viewModel.sendMessage(it, speakReplyOverride = true) },
                            onRetryLastMessage = { viewModel.retryLastMessage(speakReplyOverride = true) },
                            onUseOfflineFallback = {
                                viewModel.useOfflineReplyForLastFailedPrompt(speakReplyOverride = true)
                            },
                            onDismissAiError = { viewModel.dismissAiError() },
                            onSpeakReply = { text, lang -> viewModel.speakMessage(text, lang) },
                            onStopSpeaking = { viewModel.stopSpeaking() },
                            onSelectLanguage = { viewModel.setLanguage(it) }
                        )
                    }

                    composable(AiraRoutes.SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onUpdateProfile = { name, bio -> viewModel.updateProfile(name, bio) },
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onSetAutoSpeak = { viewModel.setAutoSpeak(it) },
                            onSetForceOffline = { viewModel.setForceOfflineMode(it) },
                            onSetSpeechRate = { viewModel.setSpeechRate(it) },
                            onSetReminderNotifications = { viewModel.setReminderNotifications(it) },
                            onSetBackendEndpoint = { viewModel.setBackendEndpoint(it) },
                            onReplayOnboarding = { viewModel.replayOnboarding() }
                        )
                    }
                }
            }
        }
    }
}
