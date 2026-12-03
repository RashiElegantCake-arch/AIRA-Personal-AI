package com.example.domain.ai

import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.MemoryEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ReminderEntity
import com.example.domain.model.AppLanguage

data class AiRequest(
    val prompt: String,
    val preferredLanguage: AppLanguage,
    val userName: String,
    val memories: List<MemoryEntity>,
    val notes: List<NoteEntity>,
    val reminders: List<ReminderEntity>,
    val recentHistory: List<ChatMessageEntity>
)

data class AiResult(
    val replyText: String,
    val languageCode: String,
    val isOffline: Boolean,
    val noticeBanner: String? = null,
    val savedMemoryTitle: String? = null,
    val savedNoteTitle: String? = null,
    val savedReminderTitle: String? = null
)

/**
 * Contract for AIRA's Online AI integration.
 * Backed by a placeholder implementation until connected to a secure Gemini backend
 * (such as Firebase AI Logic or an authenticated cloud proxy without client-side secrets).
 */
interface OnlineAiService {
    val providerLabel: String
    val isLiveBackendConnected: Boolean
    suspend fun generateReply(request: AiRequest): AiResult
}
