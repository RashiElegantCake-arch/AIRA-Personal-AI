package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val isFromUser: Boolean,
    val content: String,
    val languageCode: String = "en",
    val isOfflineGenerated: Boolean = false,
    val statusNote: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
