package com.example.data.ai

import com.example.domain.ai.AiRequest
import com.example.domain.ai.AiResult
import com.example.domain.ai.OnlineAiService
import kotlinx.coroutines.delay

/**
 * Placeholder implementation of OnlineAiService for future Gemini API / Firebase AI Logic integration.
 * Contains zero API keys or secrets and clearly informs the user that live Gemini responses
 * require connecting Firebase AI Logic or a backend proxy.
 */
class PlaceholderOnlineAiService(
    private val configProvider: () -> PlaceholderGeminiBackendConfig,
    private val offlineAssistant: OfflineAiAssistant
) : OnlineAiService {

    override val providerLabel: String = "Gemini Backend Placeholder"
    override val isLiveBackendConnected: Boolean = false

    override suspend fun generateReply(request: AiRequest): AiResult {
        delay(350L)
        val config = configProvider()
        val lang = SinhalaLanguageDetector.resolveReplyLanguage(
            request.prompt,
            request.preferredLanguage
        )
        val isSinhala = lang == "si"

        // First let OfflineAiAssistant handle local memory/note/reminder CRUD intents so user actions work seamlessly
        val localAttempt = offlineAssistant.respond(
            request = request,
            reasonNotice = ""
        )
        if (localAttempt.savedMemoryTitle != null ||
            localAttempt.savedNoteTitle != null ||
            localAttempt.savedReminderTitle != null
        ) {
            return localAttempt.copy(
                isOffline = false,
                noticeBanner = if (isSinhala) {
                    "ආදර්ශ Online ප්‍රතිචාරය • සජීවී Gemini සේවාව සඳහා Firebase AI Logic සම්බන්ධ කරන්න."
                } else {
                    "Sample Online AI mode • Connect Firebase AI Logic or your backend (${config.targetModelId}) for live Gemini replies."
                }
            )
        }

        val memoryHint = request.memories.firstOrNull()?.let {
            if (isSinhala) " (මතකය: ${it.title})" else " (Context memory: ${it.title})"
        }.orEmpty()

        val sampleReply = if (isSinhala) {
            "[Online Placeholder • ${config.targetModelId}] ආයුබෝවන් ${request.userName}! ඔබ ඇසූ \"${request.prompt.take(60)}\" සඳහා මෙය ආදර්ශ පිළිතුරකි.$memoryHint\n\nසජීවී Gemini AI සංවාද සඳහා Firebase AI Logic සක්‍රීය කරන්න හෝ ඔබගේ ආරක්ෂිත Backend Proxy URL (${config.endpointUrl}) සම්බන්ධ කරන්න."
        } else {
            "[Online Placeholder • ${config.targetModelId}] Hi ${request.userName}! This is a sample placeholder response for \"${request.prompt.take(60)}\".$memoryHint\n\nLive Gemini cloud responses require enabling Firebase AI Logic in AI Studio or connecting your secure backend proxy (${config.endpointUrl})."
        }

        return AiResult(
            replyText = sampleReply,
            languageCode = lang,
            isOffline = false,
            noticeBanner = if (isSinhala) {
                "Online Placeholder: සජීවී Gemini පිළිතුරු සඳහා Firebase AI Logic අවශ්‍ය වේ."
            } else {
                "Online Placeholder: Live Gemini AI features require Firebase AI Logic."
            }
        )
    }
}
