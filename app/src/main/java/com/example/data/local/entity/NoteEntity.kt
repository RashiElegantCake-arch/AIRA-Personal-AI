package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val tag: String = "General",
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
