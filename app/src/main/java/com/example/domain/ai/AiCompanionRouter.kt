package com.example.domain.ai

import com.example.data.ai.OfflineAiAssistant
import com.example.data.network.ConnectivityObserver
import com.example.data.repository.AiraRepository
import com.example.domain.model.ConnectionMode
import com.example.domain.model.UserProfile

class AiCompanionRouter(
    private val repository: AiraRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val onlineAiService: OnlineAiService,
    private val offlineAiAssistant: OfflineAiAssistant
) {
    fun resolveConnectionMode(profile: UserProfile, isNetworkOnline: Boolean): ConnectionMode {
        return when {
            profile.forceOfflineMode -> ConnectionMode.OFFLINE_MANUAL
            !isNetworkOnline -> ConnectionMode.OFFLINE_NO_NETWORK
            else -> ConnectionMode.ONLINE_READY
        }
    }

    suspend fun askAira(prompt: String, profile: UserProfile): AiResult {
        val isOnline = connectivityObserver.checkCurrentConnectivity()
        val mode = resolveConnectionMode(profile, isOnline)
        val request = buildRequest(prompt, profile)

        return when (mode) {
            ConnectionMode.OFFLINE_MANUAL -> {
                offlineAiAssistant.respond(
                    request = request,
                    reasonNotice = "Offline Mode (Manual) • Saved locally in Room"
                )
            }
            ConnectionMode.OFFLINE_NO_NETWORK -> {
                offlineAiAssistant.respond(
                    request = request,
                    reasonNotice = "No internet • Switched automatically to Offline Mode"
                )
            }
            ConnectionMode.ONLINE_READY -> {
                // Propagate online backend errors clearly so UI can display loading/retry/error states
                onlineAiService.generateReply(request)
            }
        }
    }

    suspend fun askOfflineFallback(prompt: String, profile: UserProfile): AiResult {
        val request = buildRequest(prompt, profile)
        return offlineAiAssistant.respond(
            request = request,
            reasonNotice = "Offline Fallback • Saved locally in Room"
        )
    }

    private suspend fun buildRequest(prompt: String, profile: UserProfile): AiRequest {
        return AiRequest(
            prompt = prompt,
            preferredLanguage = profile.preferredLanguage,
            userName = profile.name,
            memories = repository.getAllMemories(),
            notes = repository.getAllNotes(),
            reminders = repository.getPendingReminders(),
            recentHistory = repository.getRecentMessages(10)
        )
    }
}
