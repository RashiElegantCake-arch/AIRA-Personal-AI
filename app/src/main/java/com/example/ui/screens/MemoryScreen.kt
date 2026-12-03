package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MemoryEntity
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
fun MemoryScreen(
    memories: List<MemoryEntity>,
    onSaveMemory: (id: Long, title: String, content: String, category: String, importance: Int) -> Unit,
    onDeleteMemory: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var editingMemory by remember { mutableStateOf<MemoryEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val categories = remember(memories) {
        (listOf("All", "Personal", "Preferences", "Goals", "සිංහල මතක") + memories.map { it.category })
            .distinct()
    }

    val filtered = remember(memories, searchQuery, selectedCategory) {
        memories.filter { mem ->
            val matchesCat = selectedCategory == "All" || mem.category.equals(selectedCategory, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                mem.title.contains(searchQuery, ignoreCase = true) ||
                mem.content.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesSearch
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
                text = "Memory Vault",
                style = MaterialTheme.typography.headlineMedium,
                color = AiraTextPrimary
            )
            Text(
                text = "Personal facts & preferences saved locally in Room",
                style = MaterialTheme.typography.bodySmall,
                color = AiraTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search memories (සිංහල / EN)...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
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
                    .testTag("memory_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AiraDeepPurple.copy(alpha = 0.35f),
                            selectedLabelColor = AiraSoftPink,
                            containerColor = AiraCard,
                            labelColor = AiraTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = AiraBorder,
                            selectedBorderColor = AiraSoftPink
                        )
                    )
                }
            }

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
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = AiraSoftPink.copy(alpha = 0.7f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No memories stored yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = AiraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap + to add one, or tell AIRA \"Remember ...\" in Chat or Voice Mode.",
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
                    items(filtered, key = { it.id }) { memory ->
                        MemoryCard(
                            memory = memory,
                            onEdit = { editingMemory = memory },
                            onDelete = { onDeleteMemory(memory.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = AiraSoftPink,
            contentColor = AiraOnSoftPink,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_memory_fab")
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add memory")
        }
    }

    if (showCreateDialog || editingMemory != null) {
        MemoryEditorDialog(
            initial = editingMemory,
            onDismiss = {
                showCreateDialog = false
                editingMemory = null
            },
            onSave = { title, content, category, importance ->
                onSaveMemory(editingMemory?.id ?: 0L, title, content, category, importance)
                showCreateDialog = false
                editingMemory = null
            }
        )
    }
}

@Composable
private fun MemoryCard(
    memory: MemoryEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(memory.createdAt) {
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(memory.createdAt))
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AiraCard,
        border = BorderStroke(1.dp, AiraBorder),
        modifier = Modifier.fillMaxWidth()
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
                        text = memory.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = AiraLavender,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit memory",
                            tint = AiraTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete memory",
                            tint = AiraErrorRose,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = memory.title,
                style = MaterialTheme.typography.titleMedium,
                color = AiraSoftPink
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = memory.content,
                style = MaterialTheme.typography.bodyMedium,
                color = AiraTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Priority ${memory.importance}/3 • Saved $dateStr",
                style = MaterialTheme.typography.labelSmall,
                color = AiraTextMuted
            )
        }
    }
}

@Composable
private fun MemoryEditorDialog(
    initial: MemoryEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Personal") }
    var importance by remember { mutableIntStateOf(initial?.importance ?: 2) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AiraCardHigh,
        title = {
            Text(
                text = if (initial == null) "New Personal Memory" else "Edit Memory",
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
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Memory details (English or සිංහල)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Column {
                    Text(
                        text = "Importance: $importance / 3",
                        style = MaterialTheme.typography.labelMedium,
                        color = AiraSoftPink
                    )
                    Slider(
                        value = importance.toFloat(),
                        onValueChange = { importance = it.toInt().coerceIn(1, 3) },
                        valueRange = 1f..3f,
                        steps = 1,
                        colors = SliderDefaults.colors(
                            thumbColor = AiraSoftPink,
                            activeTrackColor = AiraDeepPurple
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && content.isNotBlank()) onSave(title, content, category, importance) },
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
