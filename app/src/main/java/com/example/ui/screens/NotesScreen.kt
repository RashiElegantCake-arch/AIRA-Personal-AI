package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.NoteEntity
import com.example.ui.theme.AiraBorder
import com.example.ui.theme.AiraCard
import com.example.ui.theme.AiraCardHigh
import com.example.ui.theme.AiraDeepPurple
import com.example.ui.theme.AiraErrorRose
import com.example.ui.theme.AiraLavender
import com.example.ui.theme.AiraOnSoftPink
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraTextMuted
import com.example.ui.theme.AiraTextPrimary
import com.example.ui.theme.AiraTextSecondary
import com.example.ui.theme.AiraVoid
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesScreen(
    notes: List<NoteEntity>,
    onSaveNote: (id: Long, title: String, body: String, tag: String, isPinned: Boolean) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    val filtered = remember(notes, search) {
        if (search.isBlank()) notes
        else notes.filter {
            it.title.contains(search, true) ||
                it.body.contains(search, true) ||
                it.tag.contains(search, true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AiraVoid)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Personal Notes",
                style = MaterialTheme.typography.headlineMedium,
                color = AiraTextPrimary
            )
            Text(
                text = "Offline notes synced to your device database",
                style = MaterialTheme.typography.bodySmall,
                color = AiraTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search notes...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search notes",
                        tint = AiraSoftPink
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AiraSoftPink,
                    unfocusedBorderColor = AiraBorder,
                    focusedContainerColor = AiraCard,
                    unfocusedContainerColor = AiraCard,
                    focusedTextColor = AiraTextPrimary,
                    unfocusedTextColor = AiraTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = AiraLavender.copy(alpha = 0.7f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No notes saved yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = AiraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap + to jot down thoughts in Sinhala or English.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AiraTextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            onClick = { editingNote = note },
                            onTogglePin = { onTogglePin(note) },
                            onDelete = { onDeleteNote(note.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreate = true },
            containerColor = AiraSoftPink,
            contentColor = AiraOnSoftPink,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_note_fab")
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add note")
        }
    }

    if (showCreate || editingNote != null) {
        NoteEditorDialog(
            initial = editingNote,
            onDismiss = {
                showCreate = false
                editingNote = null
            },
            onSave = { title, body, tag, pinned ->
                onSaveNote(editingNote?.id ?: 0L, title, body, tag, pinned)
                showCreate = false
                editingNote = null
            }
        )
    }
}

@Composable
private fun NoteCard(
    note: NoteEntity,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val updatedStr = remember(note.updatedAt) {
        SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(Date(note.updatedAt))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AiraCard,
        border = BorderStroke(
            1.dp,
            if (note.isPinned) AiraSoftPink.copy(alpha = 0.6f) else AiraBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AiraDeepPurple.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = note.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = AiraLavender,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onTogglePin, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = if (note.isPinned) "Unpin note" else "Pin note",
                            tint = if (note.isPinned) AiraSoftPink else AiraTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete note",
                            tint = AiraErrorRose,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                color = AiraTextPrimary
            )
            if (note.body.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = note.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AiraTextSecondary,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = updatedStr,
                style = MaterialTheme.typography.labelSmall,
                color = AiraTextMuted
            )
        }
    }
}

@Composable
private fun NoteEditorDialog(
    initial: NoteEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var tag by remember { mutableStateOf(initial?.tag ?: "General") }
    var pinned by remember { mutableStateOf(initial?.isPinned ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AiraCardHigh,
        title = {
            Text(
                text = if (initial == null) "New Note" else "Edit Note",
                color = AiraTextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Note content (English / සිංහල)") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Tag") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = pinned,
                        onCheckedChange = { pinned = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AiraSoftPink,
                            checkmarkColor = AiraOnSoftPink
                        )
                    )
                    Text("Pin note to top", color = AiraTextPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() || body.isNotBlank()) onSave(title, body, tag, pinned) },
                colors = ButtonDefaults.buttonColors(containerColor = AiraSoftPink, contentColor = AiraOnSoftPink)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AiraTextSecondary)
            }
        }
    )
}
