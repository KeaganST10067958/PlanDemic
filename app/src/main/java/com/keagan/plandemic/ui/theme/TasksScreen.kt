package com.keagan.plandemic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.keagan.plandemic.data.PreferencesManager
import com.keagan.plandemic.reminders.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    onBack: () -> Unit,
    prefillDueDate: Long?,
    onConsumedPrefill: () -> Unit
) {
    val context = LocalContext.current
    val vm: TasksViewModel = viewModel(factory = TasksViewModel.factory(context))
    val tasks by vm.tasks.collectAsState()
    val subjectSuggestions by vm.subjects.collectAsState()

    val prefs = remember { PreferencesManager(context) }
    val notificationsEnabled by prefs.notificationsFlow.collectAsState(initial = true)

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (isDark)
        Brush.linearGradient(listOf(Color(0xFF1C1B2E), Color(0xFF0F1C2E)))
    else
        Brush.linearGradient(listOf(Color(0xFFFFD6E7), Color(0xFFD7E8FF)))
    val accent = if (isDark) Color(0xFFFF8EA6) else Color(0xFFFF7A99)

    var newTitle by remember { mutableStateOf("") }
    var newPriority by remember { mutableStateOf(0) }
    var newDueDateMillis by remember { mutableStateOf<Long?>(null) }
    var newSubject by remember { mutableStateOf("") }

    LaunchedEffect(prefillDueDate) {
        if (prefillDueDate != null) {
            newDueDateMillis = prefillDueDate
            onConsumedPrefill()
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = newDueDateMillis)

    // edit dialog state from VM
    val editingId by vm.editingId.collectAsState()
    val editingTitle by vm.editingTitle.collectAsState()
    val editingDue by vm.editingDue.collectAsState()
    val editingPriority by vm.editingPriority.collectAsState()
    val editingSubject by vm.editingSubject.collectAsState()
    var showEditDatePicker by remember { mutableStateOf(false) }
    val editDateState = rememberDatePickerState(initialSelectedDateMillis = editingDue)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart)) { Text("‹ Back") }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                .padding(22.dp)
        ) {
            Text("Your Tasks", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(12.dp))

            // Add row (title + add)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("New task…") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = {
                        val newId = UUID.randomUUID().toString()
                        vm.add(
                            id = newId,
                            title = newTitle,
                            dueDate = newDueDateMillis,
                            priority = newPriority,
                            subject = newSubject
                        )
                        if (notificationsEnabled) {
                            newDueDateMillis?.let { due ->
                                if (newTitle.isNotBlank()) {
                                    ReminderScheduler.scheduleMorningAndEvening(
                                        context, newId, newTitle.trim(), due
                                    )
                                }
                            }
                        }
                        newTitle = ""
                        newPriority = 0
                        newDueDateMillis = null
                        newSubject = ""
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) { Text("Add") }
            }

            Spacer(Modifier.height(10.dp))

            // Subject + date pick
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newSubject,
                    onValueChange = { newSubject = it },
                    label = { Text("Subject (e.g., Math)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.width(12.dp))
                OutlinedButton(onClick = { showDatePicker = true }, shape = RoundedCornerShape(18.dp)) {
                    Text(newDueDateMillis?.let { formatDate(it) } ?: "Pick date")
                }
            }

            // Quick subject suggestions
            if (subjectSuggestions.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                FlowRowWrap {
                    subjectSuggestions.forEach { s ->
                        AssistChip(onClick = { newSubject = s }, label = { Text(s) })
                        Spacer(Modifier.width(6.dp))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PriorityChip("Low", selected = newPriority == 0) { newPriority = 0 }
                Spacer(Modifier.width(6.dp))
                PriorityChip("Medium", selected = newPriority == 1) { newPriority = 1 }
                Spacer(Modifier.width(6.dp))
                PriorityChip("High", selected = newPriority == 2) { newPriority = 2 }
            }

            Spacer(Modifier.height(16.dp))
            Divider()
            Spacer(Modifier.height(8.dp))

            if (tasks.isEmpty()) {
                Text("No tasks yet. Add your first one above.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            } else {
                Column {
                    tasks.forEach { t ->
                        TaskRow(
                            title = t.title,
                            due = t.dueDate,
                            priority = t.priority,
                            subject = t.subject,
                            onEdit = { vm.startEdit(t.id, t.title, t.dueDate, t.priority, t.subject) },
                            onDelete = {
                                ReminderScheduler.cancelAllForTask(context, t.id)
                                vm.delete(t.id)
                            }
                        )
                        Divider(Modifier.padding(vertical = 6.dp))
                    }
                }
            }
        }

        // Add date picker
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        newDueDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
            ) { DatePicker(state = datePickerState) }
        }

        // Edit dialog (title + subject + priority + due date)
        if (editingId != null) {
            AlertDialog(
                onDismissRequest = { vm.cancelEdit() },
                confirmButton = {
                    TextButton(onClick = {
                        val id = editingId!!
                        val title = editingTitle
                        val due = editingDue
                        vm.saveEdit()
                        // reschedule reminders on edit
                        ReminderScheduler.cancelAllForTask(context, id)
                        if (notificationsEnabled && due != null && title.isNotBlank()) {
                            ReminderScheduler.scheduleMorningAndEvening(context, id, title.trim(), due)
                        }
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { vm.cancelEdit() }) { Text("Cancel") } },
                title = { Text("Edit task") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = editingTitle,
                            onValueChange = { vm.editingTitle.value = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            label = { Text("Title") }
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = editingSubject ?: "",
                            onValueChange = { vm.editingSubject.value = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            label = { Text("Subject") }
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Priority:")
                            Spacer(Modifier.width(8.dp))
                            PriorityChip("Low", selected = editingPriority == 0) { vm.editingPriority.value = 0 }
                            Spacer(Modifier.width(6.dp))
                            PriorityChip("Medium", selected = editingPriority == 1) { vm.editingPriority.value = 1 }
                            Spacer(Modifier.width(6.dp))
                            PriorityChip("High", selected = editingPriority == 2) { vm.editingPriority.value = 2 }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = { showEditDatePicker = true }, shape = RoundedCornerShape(16.dp)) {
                            Text(editingDue?.let { formatDate(it) } ?: "Pick due date")
                        }
                    }
                }
            )
        }

        // Edit date picker dialog
        if (showEditDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showEditDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        vm.editingDue.value = editDateState.selectedDateMillis
                        showEditDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { showEditDatePicker = false }) { Text("Cancel") } }
            ) { DatePicker(state = editDateState) }
        }
    }
}

/** Simple wrap row for chips (keeps dependencies minimal) */
@Composable
private fun FlowRowWrap(content: @Composable RowScope.() -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start, content = content)
}

@Composable
private fun PriorityChip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(text) }, shape = RoundedCornerShape(18.dp))
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(millis))
}

@Composable
private fun TaskRow(
    title: String,
    due: Long?,
    priority: Int,
    subject: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("•  $title", style = MaterialTheme.typography.bodyLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                subject?.takeIf { it.isNotBlank() }?.let {
                    AssistChip(onClick = {}, label = { Text(it) })
                    Spacer(Modifier.width(6.dp))
                }
                if (due != null) {
                    AssistChip(onClick = {}, label = { Text(formatDate(due)) })
                    Spacer(Modifier.width(6.dp))
                }
                val pLabel = when (priority) { 2 -> "High"; 1 -> "Medium"; else -> "Low" }
                AssistChip(onClick = {}, label = { Text(pLabel) })
            }
        }
        IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, contentDescription = "Edit") }
        IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, contentDescription = "Delete") }
    }
}
