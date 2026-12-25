package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.printHtmlDocument
import com.example.core.todayIsoDate
import com.example.data.ALL_CLASS_8_SUBJECTS
import com.example.data.NoteType
import com.example.data.Notebook
import com.example.data.PlannerTask
import com.example.data.StudyNote
import com.example.data.StudySession
import com.example.data.TaskPriority
import com.example.data.TaskType
import com.example.ui.FocusTimerState
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.subjectAccentColor

@Composable
fun ToolsHubScreen(
    initialTab: Int,
    tasks: List<PlannerTask>,
    focusTimer: FocusTimerState,
    studySessions: List<StudySession>,
    notes: List<StudyNote>,
    notebooks: List<Notebook>,
    onSaveTask: (String?, String, String, TaskType, String, String, TaskPriority, Boolean) -> Unit,
    onToggleTask: (PlannerTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onConfigureTimer: (String, Int, String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSaveNote: (String?, String, String, String, String, String, NoteType, Boolean) -> Unit,
    onDeleteNote: (String) -> Unit,
    onCreateNotebook: (String, String, String) -> Unit
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Study Tools", style = MaterialTheme.typography.headlineMedium)
            Text("Smart Planner, Focus Pomodoro & Digital Notebook", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Planner") }, modifier = Modifier.testTag("tools_tab_planner"))
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Focus") }, modifier = Modifier.testTag("tools_tab_focus"))
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Notebook") }, modifier = Modifier.testTag("tools_tab_notebook"))
        }
        when (tab) {
            0 -> PlannerTab(tasks, onSaveTask, onToggleTask, onDeleteTask)
            1 -> FocusTimerTab(focusTimer, studySessions, onConfigureTimer, onToggleTimer, onResetTimer)
            2 -> DigitalNotebookTab(notes, notebooks, onSaveNote, onDeleteNote, onCreateNotebook)
        }
    }
}

@Composable
private fun PlannerTab(
    tasks: List<PlannerTask>,
    onSave: (String?, String, String, TaskType, String, String, TaskPriority, Boolean) -> Unit,
    onToggle: (PlannerTask) -> Unit,
    onDelete: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var filterType by remember { mutableStateOf("All") }
    val pending = tasks.count { !it.completed }
    val done = tasks.count { it.completed }
    val visible = if (filterType == "All") tasks else tasks.filter { it.taskType.equals(filterType, ignoreCase = true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("DAILY PROGRESS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("$done completed • $pending pending", style = MaterialTheme.typography.titleMedium)
                    }
                    Button(onClick = { showAdd = true }, modifier = Modifier.testTag("add_task_btn")) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Task")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("All") + TaskType.entries.map { it.name }) { t ->
                    FilterChip(selected = filterType == t, onClick = { filterType = t }, label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) })
                }
            }
        }

        if (visible.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(16.dp)) {
                    Text("No tasks yet. Add homework, revision goals, or timetable slots!", modifier = Modifier.padding(24.dp))
                }
            }
        } else {
            items(visible, key = { it.id }) { task ->
                val accent = subjectAccentColor(task.subject)
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = task.completed, onCheckedChange = { onToggle(task) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.titleSmall,
                                textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text("${task.subject} • ${task.taskType} • ${task.dueDate} ${task.timeSlot}", style = MaterialTheme.typography.bodySmall, color = accent)
                        }
                        IconButton(onClick = { onDelete(task.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete task")
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("Mathematics") }
        var type by remember { mutableStateOf(TaskType.HOMEWORK) }
        var timeSlot by remember { mutableStateOf("17:00") }
        var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Study Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ALL_CLASS_8_SUBJECTS) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TaskType.entries) { tt -> FilterChip(selected = type == tt, onClick = { type = tt }, label = { Text(tt.label) }) }
                    }
                    OutlinedTextField(value = timeSlot, onValueChange = { timeSlot = it }, label = { Text("Time Slot (e.g., 17:00)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TaskPriority.entries.forEach { p -> FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label) }) }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSave(null, title, subject, type, todayIsoDate(), timeSlot, priority, false)
                        showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FocusTimerTab(
    state: FocusTimerState,
    sessions: List<StudySession>,
    onConfigure: (String, Int, String) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    val totalSec = (state.durationMinutes * 60).coerceAtLeast(1)
    val sweep = (state.remainingSeconds.toFloat() / totalSec.toFloat()) * 360f
    val mins = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val ringColor = subjectAccentColor(state.subject)
    val totalFocusMins = sessions.filter { it.mode == "POMODORO" || it.mode == "CUSTOM" }.sumOf { it.durationMinutes }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.mode == "POMODORO", onClick = { onConfigure("POMODORO", 25, state.subject) }, label = { Text("Focus 25m") })
                FilterChip(selected = state.mode == "SHORT_BREAK", onClick = { onConfigure("SHORT_BREAK", 5, state.subject) }, label = { Text("Break 5m") })
                FilterChip(selected = state.mode == "LONG_BREAK", onClick = { onConfigure("LONG_BREAK", 15, state.subject) }, label = { Text("Long 15m") })
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ALL_CLASS_8_SUBJECTS) { s ->
                    FilterChip(selected = state.subject == s, onClick = { onConfigure(state.mode, state.durationMinutes, s) }, label = { Text(s) })
                }
            }
        }

        item {
            Box(modifier = Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    val strokeWidth = 18.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    drawArc(
                        color = ringColor.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.mode.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = ringColor)
                    Text("%02d:%02d".format(mins, secs), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                    Text(state.subject, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedButton(onClick = onReset, modifier = Modifier.height(50.dp)) {
                    Icon(Icons.Filled.Refresh, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Reset")
                }
                Button(onClick = onToggle, modifier = Modifier.height(50.dp).testTag("focus_timer_toggle")) {
                    Icon(if (state.running) Icons.Filled.Pause else Icons.Filled.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.running) "Pause" else "Start Focus")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Total logged focus: $totalFocusMins min (${sessions.size} sessions)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(sessions.take(6), key = { it.id }) { sess ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${sess.subject} • ${sess.mode}", style = MaterialTheme.typography.titleSmall)
                    Text("${sess.durationMinutes} min", style = MaterialTheme.typography.labelLarge, color = StatusSuccess)
                }
            }
        }
    }
}

@Composable
private fun DigitalNotebookTab(
    notes: List<StudyNote>,
    notebooks: List<Notebook>,
    onSaveNote: (String?, String, String, String, String, String, NoteType, Boolean) -> Unit,
    onDeleteNote: (String) -> Unit,
    onCreateNotebook: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var showNoteEditor by remember { mutableStateOf(false) }
    var showNotebookDialog by remember { mutableStateOf(false) }

    val filtered = notes.filter {
        query.isBlank() || it.title.contains(query, true) || it.content.contains(query, true) || it.subject.contains(query, true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search notes...") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { editingNote = null; showNoteEditor = true }, modifier = Modifier.weight(1f).testTag("new_note_btn")) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Page")
                }
                OutlinedButton(onClick = { showNotebookDialog = true }, modifier = Modifier.weight(1f)) {
                    Text("New Notebook")
                }
            }
        }

        if (notebooks.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(notebooks, key = { it.id }) { nb ->
                        val accent = subjectAccentColor(nb.subject)
                        Surface(color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(nb.title, style = MaterialTheme.typography.titleSmall, color = accent)
                                Text(nb.subject, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(16.dp)) {
                    Text("Your Digital Notebook is empty. Create a page or save notes from chapters and AI Studio!", modifier = Modifier.padding(24.dp))
                }
            }
        } else {
            items(filtered, key = { it.id }) { note ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp).fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${note.subject} • ${note.noteType}", style = MaterialTheme.typography.labelSmall, color = subjectAccentColor(note.subject))
                                Text(note.title, style = MaterialTheme.typography.titleSmall)
                            }
                            if (note.bookmarked) Icon(Icons.Filled.Bookmark, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            IconButton(onClick = { printHtmlDocument(context, "Note_${note.id.take(6)}", note.title, note.content) }) {
                                Icon(Icons.Filled.Print, contentDescription = "Print note PDF")
                            }
                            IconButton(onClick = { editingNote = note; showNoteEditor = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit note")
                            }
                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete note")
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(note.content, style = MaterialTheme.typography.bodySmall, maxLines = 4, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showNoteEditor) {
        var title by remember(editingNote) { mutableStateOf(editingNote?.title ?: "") }
        var subject by remember(editingNote) { mutableStateOf(editingNote?.subject ?: "Science") }
        var content by remember(editingNote) { mutableStateOf(editingNote?.content ?: "") }
        var bookmarked by remember(editingNote) { mutableStateOf(editingNote?.bookmarked ?: false) }

        AlertDialog(
            onDismissRequest = { showNoteEditor = false },
            title = { Text(if (editingNote == null) "New Notebook Page" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ALL_CLASS_8_SUBJECTS) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                    }
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Notes") }, minLines = 5, modifier = Modifier.fillMaxWidth())
                    FilterChip(selected = bookmarked, onClick = { bookmarked = !bookmarked }, label = { Text("Bookmark this note") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveNote(
                            editingNote?.id,
                            title,
                            subject,
                            editingNote?.bookId ?: "",
                            editingNote?.chapterTitle ?: "",
                            content,
                            NoteType.safeFrom(editingNote?.noteType ?: "PERSONAL"),
                            bookmarked
                        )
                        showNoteEditor = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNoteEditor = false }) { Text("Cancel") } }
        )
    }

    if (showNotebookDialog) {
        var nbTitle by remember { mutableStateOf("") }
        var nbSubject by remember { mutableStateOf("Mathematics") }
        AlertDialog(
            onDismissRequest = { showNotebookDialog = false },
            title = { Text("Create Subject Notebook") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nbTitle, onValueChange = { nbTitle = it }, label = { Text("Notebook Name") }, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ALL_CLASS_8_SUBJECTS) { s -> FilterChip(selected = nbSubject == s, onClick = { nbSubject = s }, label = { Text(s) }) }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nbTitle.isNotBlank()) {
                        onCreateNotebook(nbTitle, nbSubject, "teal")
                        showNotebookDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNotebookDialog = false }) { Text("Cancel") } }
        )
    }
}
