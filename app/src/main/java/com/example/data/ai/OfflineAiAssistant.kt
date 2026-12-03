package com.example.data.ai

import com.example.data.repository.AiraRepository
import com.example.domain.ai.AiRequest
import com.example.domain.ai.AiResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fully on-device offline assistant backed by Room memories, notes, and reminders.
 * Supports both Sinhala (සිංහල) and English conversations without internet access.
 */
class OfflineAiAssistant(private val repository: AiraRepository) {

    suspend fun respond(request: AiRequest, reasonNotice: String): AiResult {
        val raw = request.prompt.trim()
        val lower = raw.lowercase(Locale.ROOT)
        val lang = SinhalaLanguageDetector.resolveReplyLanguage(raw, request.preferredLanguage)
        val isSinhala = lang == "si"

        // 1. Check if user wants to save a memory offline
        val memoryPrefixEn = listOf("remember that ", "remember ", "save memory ", "memorize ")
        val memoryPrefixSi = listOf("මතක තියාගන්න ", "මතකයේ තියාගන්න ", "මතකයට එකතු කරන්න ")

        val extractedMemory = extractAfterPrefix(raw, memoryPrefixEn + memoryPrefixSi)
        if (extractedMemory != null) {
            val title = extractedMemory.take(44)
            repository.addMemory(
                title = title,
                content = extractedMemory,
                category = if (isSinhala) "සිංහල මතක" else "Personal",
                importance = 2
            )
            val text = if (isSinhala) {
                "හරි ${request.userName}, මම මෙය ඔබගේ දුරකථනයේ ආරක්ෂිතව මතක තබා ගත්තා: \"$extractedMemory\"."
            } else {
                "Got it, ${request.userName}. I saved that locally in your memory vault: \"$extractedMemory\"."
            }
            return AiResult(
                replyText = text,
                languageCode = lang,
                isOffline = true,
                noticeBanner = reasonNotice,
                savedMemoryTitle = title
            )
        }

        // 2. Check if user wants to create a note offline
        val notePrefixes = listOf("note:", "save note ", "add note ", "සටහනක්:", "සටහන ")
        val extractedNote = extractAfterPrefix(raw, notePrefixes)
        if (extractedNote != null) {
            val title = extractedNote.take(40)
            repository.saveNote(
                title = title,
                body = extractedNote,
                tag = if (isSinhala) "සිංහල" else "Quick Note"
            )
            val text = if (isSinhala) {
                "සටහන සුරකින ලදී: \"$extractedNote\". ඔබට Notes කොටසින් එය බලන්න පුළුවන්."
            } else {
                "Saved a new offline note: \"$extractedNote\". You can view or pin it in Notes."
            }
            return AiResult(
                replyText = text,
                languageCode = lang,
                isOffline = true,
                noticeBanner = reasonNotice,
                savedNoteTitle = title
            )
        }

        // 3. Check if user wants to add a reminder offline
        val reminderPrefixes = listOf("remind me to ", "remind me ", "reminder:", "මතක් කරන්න ", "මතක් කිරීම:")
        val extractedReminder = extractAfterPrefix(raw, reminderPrefixes)
        if (extractedReminder != null) {
            val dueMillis = System.currentTimeMillis() + 60 * 60 * 1000L // default +1 hour
            repository.saveReminder(
                title = extractedReminder.take(60),
                description = if (isSinhala) "AIRA මගින් එකතු කරන ලදී" else "Added via AIRA Offline Assistant",
                dueAtMillis = dueMillis
            )
            val text = if (isSinhala) {
                "හරි, මම මතක් කිරීමක් එකතු කළා: \"$extractedReminder\" (පැය 1කින්)."
            } else {
                "Reminder added locally for 1 hour from now: \"$extractedReminder\"."
            }
            return AiResult(
                replyText = text,
                languageCode = lang,
                isOffline = true,
                noticeBanner = reasonNotice,
                savedReminderTitle = extractedReminder.take(60)
            )
        }

        // 4. Recall memories
        if (lower.contains("memory") || lower.contains("memories") || lower.contains("remember") ||
            raw.contains("මතක")
        ) {
            val topMemories = request.memories.take(3)
            val text = if (topMemories.isEmpty()) {
                if (isSinhala) {
                    "තවම මතකයන් කිසිවක් සුරැකී නැත. \"මතක තියාගන්න ...\" ලෙස පවසා අලුත් මතකයක් එකතු කරන්න."
                } else {
                    "Your local memory vault is currently empty. Say \"Remember ...\" and I will save it offline for you."
                }
            } else {
                val summary = topMemories.joinToString("\n") { "• ${it.title}: ${it.content}" }
                if (isSinhala) {
                    "මගේ මතකයේ ඇති කරුණු කිහිපයක්:\n$summary"
                } else {
                    "Here is what I remember from your local vault:\n$summary"
                }
            }
            return AiResult(replyText = text, languageCode = lang, isOffline = true, noticeBanner = reasonNotice)
        }

        // 5. Recall reminders
        if (lower.contains("reminder") || lower.contains("schedule") || lower.contains("todo") ||
            raw.contains("මතක්") || raw.contains("වැඩ")
        ) {
            val pending = request.reminders.filter { !it.isCompleted }.take(3)
            val text = if (pending.isEmpty()) {
                if (isSinhala) {
                    "දැනට සම්පූර්ණ කිරීමට මතක් කිරීම් කිසිවක් නැත. \"මතක් කරන්න ...\" යැයි පවසන්න."
                } else {
                    "You have no pending reminders right now. Say \"Remind me to ...\" to create one."
                }
            } else {
                val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                val lines = pending.joinToString("\n") { "• ${it.title} (${fmt.format(Date(it.dueAtMillis))})" }
                if (isSinhala) {
                    "ඔබගේ ඉදිරි මතක් කිරීම්:\n$lines"
                } else {
                    "Your upcoming offline reminders:\n$lines"
                }
            }
            return AiResult(replyText = text, languageCode = lang, isOffline = true, noticeBanner = reasonNotice)
        }

        // 6. Recall notes
        if (lower.contains("note") || raw.contains("සටහන") || raw.contains("සටහන්")) {
            val topNotes = request.notes.take(3)
            val text = if (topNotes.isEmpty()) {
                if (isSinhala) {
                    "තවම සටහන් කිසිවක් නැත. \"සටහන: ...\" ලෙස ටයිප් කර සටහනක් එක් කරන්න."
                } else {
                    "No notes saved yet. Try \"Note: ...\" or open the Notes tab to write one."
                }
            } else {
                val lines = topNotes.joinToString("\n") { "• ${it.title}" }
                if (isSinhala) {
                    "ඔබගේ මෑත සටහන්:\n$lines"
                } else {
                    "Your recent local notes:\n$lines"
                }
            }
            return AiResult(replyText = text, languageCode = lang, isOffline = true, noticeBanner = reasonNotice)
        }

        // 7. Time & Date
        if (lower.contains("time") || lower.contains("date") || lower.contains("today") ||
            raw.contains("වේලාව") || raw.contains("දිනය")
        ) {
            val now = SimpleDateFormat("EEEE, MMM d • h:mm a", Locale.getDefault()).format(Date())
            val text = if (isSinhala) {
                "දැන් වේලාව සහ දිනය: $now"
            } else {
                "Right now it is $now."
            }
            return AiResult(replyText = text, languageCode = lang, isOffline = true, noticeBanner = reasonNotice)
        }

        // 8. Greetings & conversational Sinhala / English
        if (lower.startsWith("hi") || lower.startsWith("hello") || lower.startsWith("hey") ||
            lower.contains("how are you") || raw.contains("ආයුබෝවන්") || raw.contains("කොහොමද") ||
            raw.contains("හලෝ")
        ) {
            val text = if (isSinhala) {
                "ආයුබෝවන් ${request.userName}! මම AIRA. මම දැන් Offline Mode එකෙන් ඔබගේ දුරකථනයේම වැඩ කරනවා. මතකයන්, සටහන් හෝ මතක් කිරීම් එකතු කිරීමට මට කියන්න."
            } else {
                "Hello ${request.userName}! I am AIRA, running in Offline Mode right on your phone. I can still save memories, write notes, manage reminders, and chat in Sinhala or English."
            }
            return AiResult(replyText = text, languageCode = lang, isOffline = true, noticeBanner = reasonNotice)
        }

        if (lower.contains("thank") || raw.contains("ස්තුති")) {
            val text = if (isSinhala) {
                "සාදරයෙන් පිළිගන්නවා ${request.userName}! මට උදව් කළ හැකි තවත් දෙයක් තිබේද?"
            } else {
                "You're very welcome, ${request.userName}. Let me know anytime you want to save a memory, note, or reminder."
            }
            return AiResult(replyText = text, languageCode = lang, isOffline = true, noticeBanner = reasonNotice)
        }

        // 9. Smart contextual fallback using stored memories
        val matchedMemory = request.memories.firstOrNull { mem ->
            raw.split(" ").any { word ->
                word.length > 3 && (mem.title.contains(word, true) || mem.content.contains(word, true))
            }
        }
        val text = if (matchedMemory != null) {
            if (isSinhala) {
                "Offline Mode: මේ සම්බන්ධයෙන් ඔබගේ මතකයේ මෙය සුරැකී ඇත — \"${matchedMemory.title}: ${matchedMemory.content}\"."
            } else {
                "From your offline memory vault, I found: \"${matchedMemory.title} — ${matchedMemory.content}\"."
            }
        } else {
            if (isSinhala) {
                "මම දැනට Offline Mode හි සිටිමි. මට ඔබේ මතකයන් (${request.memories.size}), සටහන් (${request.notes.size}), සහ මතක් කිරීම් (${request.reminders.count { !it.isCompleted }}) කළමනාකරණය කළ හැක. \"මතක තියාගන්න ...\" හෝ \"සටහන: ...\" භාවිතා කරන්න."
            } else {
                "I'm currently in Offline Mode. I have ${request.memories.size} memories, ${request.notes.size} notes, and ${request.reminders.count { !it.isCompleted }} active reminders ready locally. Try \"Remember ...\", \"Note: ...\", or \"Remind me to ...\"."
            }
        }
        return AiResult(replyText = text, languageCode = lang, isOffline = true, noticeBanner = reasonNotice)
    }

    private fun extractAfterPrefix(raw: String, prefixes: List<String>): String? {
        val lower = raw.lowercase(Locale.ROOT)
        for (prefix in prefixes) {
            if (lower.startsWith(prefix.lowercase(Locale.ROOT))) {
                val remainder = raw.substring(prefix.length).trim()
                if (remainder.isNotEmpty()) return remainder
            }
        }
        return null
    }
}
