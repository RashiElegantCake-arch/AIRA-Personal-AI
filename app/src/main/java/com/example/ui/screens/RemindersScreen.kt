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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ReminderEntity
import com.example.ui.theme.AiraBorder
import com.example.ui.theme.AiraCard
import com.example.ui.theme.AiraCardHigh
import com.example.ui.theme.AiraDeepPurple
import com.example.ui.theme.AiraErrorRose
import com.example.ui.theme.AiraLavender
import com.example.ui.theme.AiraOfflineAmber
import com.example.ui.theme.AiraOnSoftPink
import com.example.ui.theme.AiraSoftPink
import com.example.ui.theme.AiraTextMuted
import com.example.ui.theme.AiraTextPrimary
import com.example.ui.theme.AiraTextSecondary
import com.example.ui.theme.AiraVoid
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun RemindersScreen(
    reminders: List<ReminderEntity>,
    onSaveReminder: (id: Long, title: String, description: String, dueAtMillis: Long) -> Unit,
    onToggleCompleted: (ReminderEntity) -> Unit,
    onDeleteReminder: (Long) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }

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
                text = "Reminders",
                style = MaterialTheme.typography.headlineMedium,
                color = AiraTextPrimary
            )
            Text(
                text = "Local tasks & schedules saved offline on your phone",
                style = MaterialTheme.typography.bodySmall,
                color = AiraTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (reminders.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = AiraDeepPurple.copy(alpha = 0.8f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No reminders yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = AiraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap + or ask AIRA \"Remind me to...\" in Chat or Voice Mode.",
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
                    items(reminders, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            onToggle = { onToggleCompleted(reminder) },
                            onDelete = { onDeleteReminder(reminder.id) }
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
                .testTag("add_reminder_fab")
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add reminder")
        }
    }

    if (showCreate) {
        ReminderEditorDialog(
            onDismiss = { showCreate = false },
            onSave = { title, desc, dueMillis ->
                onSaveReminder(0L, title, desc, dueMillis)
                showCreate = false
            }
        )
    }
}

@Composable
private fun ReminderCard(
    reminder: ReminderEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val dueText = remember(reminder.dueAtMillis) {
        SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()).format(Date(reminder.dueAtMillis))
    }
    val isOverdue = !reminder.isCompleted && reminder.dueAtMillis < System.currentTimeMillis()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AiraCard,
        border = BorderStroke(
            1.dp,
            when {
                reminder.isCompleted -> AiraBorder.copy(alpha = 0.5f)
                isOverdue -> AiraOfflineAmber.copy(alpha = 0.6f)
                else -> AiraBorder
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Checkbox(
                checked = reminder.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = AiraSoftPink,
                    uncheckedColor = AiraLavender,
                    checkmarkColor = AiraOnSoftPink
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (reminder.isCompleted) AiraTextMuted else AiraTextPrimary,
                    textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else null
                )
                if (reminder.description.isNotBlank()) {
                    Text(
                        text = reminder.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = AiraTextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (isOverdue) AiraOfflineAmber else AiraSoftPink,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isOverdue) "Overdue • $dueText" else dueText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverdue) AiraOfflineAmber else AiraLavender
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete reminder",
                    tint = AiraErrorRose
                )
            }
        }
    }
}

@Composable
private fun ReminderEditorDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPresetIndex by remember { mutableStateOf(1) }

    val presets = remember {
        val now = System.currentTimeMillis()
        val tonight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        val tomorrowMorning = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
        }.timeInMillis

        listOf(
            "In 15m" to (now + 15 * 60_000L),
            "In 1h" to (now + 60 * 60_000L),
            "8 PM" to tonight,
            "Tomorrow 9 AM" to tomorrowMorning
        )
    }
    var selectedDue by remember { mutableLongStateOf(presets[1].second) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AiraCardHigh,
        title = { Text("New Reminder", color = AiraTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Remind me to...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Details (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Schedule",
                    style = MaterialTheme.typography.labelMedium,
                    color = AiraSoftPink
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    presets.forEachIndexed { idx, (label, millis) ->
                        FilterChip(
                            selected = selectedPresetIndex == idx,
                            onClick = {
                                selectedPresetIndex = idx
                                selectedDue = millis
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AiraDeepPurple.copy(alpha = 0.4f),
                                selectedLabelColor = AiraSoftPink
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, description, selectedDue) },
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
