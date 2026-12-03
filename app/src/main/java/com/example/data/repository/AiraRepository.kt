package com.example.data.repository

import com.example.data.local.AiraDatabase
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.MemoryEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

class AiraRepository(private val database: AiraDatabase) {
    private val chatDao = database.chatDao()
    private val memoryDao = database.memoryDao()
    private val noteDao = database.noteDao()
    private val reminderDao = database.reminderDao()

    val messages: Flow<List<ChatMessageEntity>> = chatDao.observeMessages()
    val memories: Flow<List<MemoryEntity>> = memoryDao.observeMemories()
    val notes: Flow<List<NoteEntity>> = noteDao.observeNotes()
    val reminders: Flow<List<ReminderEntity>> = reminderDao.observeReminders()

    suspend fun addMessage(message: ChatMessageEntity): Long = chatDao.insertMessage(message)

    suspend fun getRecentMessages(limit: Int = 12): List<ChatMessageEntity> =
        chatDao.getRecentMessages(limit)

    suspend fun clearChatHistory() = chatDao.clearHistory()

    suspend fun getAllMemories(): List<MemoryEntity> = memoryDao.getAllMemories()

    suspend fun addMemory(title: String, content: String, category: String, importance: Int = 2): Long =
        memoryDao.insertMemory(
            MemoryEntity(
                title = title.trim(),
                content = content.trim(),
                category = category.trim(),
                importance = importance.coerceIn(1, 3)
            )
        )

    suspend fun updateMemory(memory: MemoryEntity) = memoryDao.updateMemory(memory)

    suspend fun deleteMemory(id: Long) = memoryDao.deleteMemoryById(id)

    suspend fun getAllNotes(): List<NoteEntity> = noteDao.getAllNotes()

    suspend fun saveNote(id: Long = 0L, title: String, body: String, tag: String, isPinned: Boolean = false): Long =
        noteDao.insertNote(
            NoteEntity(
                id = id,
                title = title.trim(),
                body = body.trim(),
                tag = tag.trim().ifEmpty { "General" },
                isPinned = isPinned,
                updatedAt = System.currentTimeMillis()
            )
        )

    suspend fun toggleNotePin(note: NoteEntity) =
        noteDao.updateNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))

    suspend fun deleteNote(id: Long) = noteDao.deleteNoteById(id)

    suspend fun getPendingReminders(): List<ReminderEntity> = reminderDao.getPendingReminders()

    suspend fun saveReminder(
        id: Long = 0L,
        title: String,
        description: String,
        dueAtMillis: Long
    ): Long = reminderDao.insertReminder(
        ReminderEntity(
            id = id,
            title = title.trim(),
            description = description.trim(),
            dueAtMillis = dueAtMillis
        )
    )

    suspend fun setReminderCompleted(id: Long, completed: Boolean) =
        reminderDao.setReminderCompleted(id, completed)

    suspend fun deleteReminder(id: Long) = reminderDao.deleteReminderById(id)
}
