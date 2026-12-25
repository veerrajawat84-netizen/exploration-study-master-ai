package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.decodeScaledBitmapFromUri
import com.example.core.printHtmlDocument
import com.example.data.ALL_CLASS_8_BOOKS
import com.example.data.ALL_CLASS_8_SUBJECTS
import com.example.data.AnswerCheckResult
import com.example.data.NoteType
import com.example.ui.AiTaskState
import com.example.ui.ChatMessage
import com.example.ui.theme.StatusSuccess

private val AI_STUDY_MODES = listOf(
    "Explain Simply",
    "Step-by-Step Maths",
    "Science Doubt Solver",
    "English Grammar",
    "Hindi Grammar",
    "Sanskrit Grammar",
    "Exam Preparation",
    "Chapter Explanation",
    "Word Meaning + Pronunciation",
    "Generate Practice Qs"
)

private val AI_LANGUAGES = listOf("English", "Hindi", "Hinglish")

@Composable
fun AiStudioScreen(
    initialTab: Int,
    pendingPrompt: String?,
    onConsumePendingPrompt: () -> Unit,
    chatMessages: List<ChatMessage>,
    tutorState: AiTaskState<String>,
    photoSolverState: AiTaskState<String>,
    notesGenState: AiTaskState<String>,
    answerCheckState: AiTaskState<AnswerCheckResult>,
    isSpeaking: Boolean,
    onSendTutor: (String, String, String) -> Unit,
    onClearChat: () -> Unit,
    onSolvePhoto: (Bitmap, String, String, String) -> Unit,
    onGenerateNotes: (String, String, String, String, String, String) -> Unit,
    onCheckAnswer: (String, String, String, Int) -> Unit,
    onSaveNote: (String, String, String, String, String, NoteType) -> Unit,
    onSpeak: (String, String) -> Unit,
    onStopSpeak: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val tabs = listOf("Tutor", "Photo", "Notes", "Checker")

    LaunchedEffect(pendingPrompt) {
        if (!pendingPrompt.isNullOrBlank()) {
            activeTab = 0
            onSendTutor(pendingPrompt, "Chapter Explanation", "English")
            onConsumePendingPrompt()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.secondary)
                Text("AI Study Studio", style = MaterialTheme.typography.headlineMedium)
            }
            Text(
                "Powered by Gemini via Firebase AI Logic • English, Hindi & Hinglish",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = activeTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("ai_tab_${title.lowercase()}")
                )
            }
        }

        when (activeTab) {
            0 -> AiTutorTab(chatMessages, tutorState, isSpeaking, onSendTutor, onClearChat, onSaveNote, onSpeak, onStopSpeak)
            1 -> AiPhotoSolverTab(photoSolverState, isSpeaking, onSolvePhoto, onSaveNote, onSpeak, onStopSpeak)
            2 -> AiNotesGeneratorTab(notesGenState, onGenerateNotes, onSaveNote)
            3 -> AiAnswerCheckerTab(answerCheckState, onCheckAnswer)
        }
    }
}

@Composable
private fun AiTutorTab(
    messages: List<ChatMessage>,
    tutorState: AiTaskState<String>,
    isSpeaking: Boolean,
    onSend: (String, String, String) -> Unit,
    onClear: () -> Unit,
    onSaveNote: (String, String, String, String, String, NoteType) -> Unit,
    onSpeak: (String, String) -> Unit,
    onStopSpeak: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(AI_STUDY_MODES.first()) }
    var selectedLang by remember { mutableStateOf("English") }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                input = if (input.isBlank()) spoken else "$input $spoken"
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(AI_LANGUAGES) { lang ->
                FilterChip(selected = selectedLang == lang, onClick = { selectedLang = lang }, label = { Text(lang) })
            }
            items(AI_STUDY_MODES) { mode ->
                FilterChip(selected = selectedMode == mode, onClick = { selectedMode = mode }, label = { Text(mode) })
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.fromUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.fromUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.fromUser) 4.dp else 18.dp
                        ),
                        tonalElevation = if (msg.fromUser) 0.dp else 2.dp,
                        modifier = Modifier.fillMaxWidth(if (msg.fromUser) 0.85f else 0.94f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (msg.mode.isNotBlank() && !msg.fromUser) {
                                Text(msg.mode.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.fromUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            if (!msg.fromUser && msg.id != "welcome") {
                                Spacer(Modifier.height(4.dp))
                                Row {
                                    IconButton(onClick = {
                                        if (isSpeaking) onStopSpeak()
                                        else onSpeak(msg.text, if (selectedLang == "Hindi") "hi-IN" else "en-IN")
                                    }) {
                                        Icon(if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp, contentDescription = "Read answer aloud", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = {
                                        onSaveNote("AI Tutor: ${msg.mode}", "General", "", "", msg.text, NoteType.AI_GENERATED)
                                    }) {
                                        Icon(Icons.Filled.NoteAdd, contentDescription = "Save reply to notes", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (tutorState is AiTaskState.Loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Thinking like a Class 8 tutor...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else if (tutorState is AiTaskState.Streaming) {
                item {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(16.dp)) {
                        Text(tutorState.partial, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }
                }
            } else if (tutorState is AiTaskState.Error) {
                item {
                    Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                        Text(tutorState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        // Composer
        Surface(tonalElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat")
                }
                IconButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (selectedLang == "Hindi") "hi-IN" else "en-IN")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your Class 8 doubt")
                    }
                    try {
                        voiceLauncher.launch(intent)
                    } catch (_: Exception) {
                    }
                }) {
                    Icon(Icons.Filled.Mic, contentDescription = "Speak question")
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask in $selectedLang...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).testTag("ai_tutor_input")
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSend(input, selectedMode, selectedLang)
                            input = ""
                        }
                    },
                    enabled = tutorState !is AiTaskState.Loading && tutorState !is AiTaskState.Streaming,
                    modifier = Modifier.testTag("ai_tutor_send")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to AI Tutor", tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun AiPhotoSolverTab(
    state: AiTaskState<String>,
    isSpeaking: Boolean,
    onSolve: (Bitmap, String, String, String) -> Unit,
    onSaveNote: (String, String, String, String, String, NoteType) -> Unit,
    onSpeak: (String, String) -> Unit,
    onStopSpeak: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var subject by remember { mutableStateOf("Mathematics") }
    var language by remember { mutableStateOf("English") }
    var followUp by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            bitmap = decodeScaledBitmapFromUri(context, uri)
        }
    }
    // System camera preview intent (no CAMERA permission needed when not declared in manifest)
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) bitmap = bmp
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Upload or snap a clear photo of any Class 8 question. AI extracts the text and solves it step by step.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ALL_CLASS_8_SUBJECTS) { s ->
                    FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(AI_LANGUAGES) { l ->
                    FilterChip(selected = language == l, onClick = { language = l }, label = { Text(l) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f).testTag("photo_picker_btn")
                ) {
                    Icon(Icons.Filled.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }
                OutlinedButton(
                    onClick = {
                        try {
                            cameraLauncher.launch(null)
                        } catch (_: Exception) {
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("photo_camera_btn")
                ) {
                    Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Camera")
                }
            }
        }

        bitmap?.let { bmp ->
            item {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Selected question photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = followUp,
                    onValueChange = { followUp = it },
                    label = { Text("Optional follow-up or hint") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onSolve(bmp, subject, language, followUp) },
                    enabled = state !is AiTaskState.Loading && state !is AiTaskState.Streaming,
                    modifier = Modifier.fillMaxWidth().testTag("solve_photo_btn")
                ) {
                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Solve Step-by-Step")
                }
            }
        }

        item {
            when (state) {
                is AiTaskState.Idle -> {
                    if (bitmap == null) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Choose a question photo to begin", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                is AiTaskState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp))
                    Text("Reading question from image...")
                }
                is AiTaskState.Streaming -> Card(shape = RoundedCornerShape(16.dp)) {
                    Text(state.partial, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                }
                is AiTaskState.Success -> Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Step-by-Step Solution", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(8.dp))
                        Text(state.data, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Row {
                            IconButton(onClick = {
                                if (isSpeaking) onStopSpeak() else onSpeak(state.data, if (language == "Hindi") "hi-IN" else "en-IN")
                            }) { Icon(if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp, contentDescription = "Read aloud") }
                            IconButton(onClick = {
                                onSaveNote("Photo Solver: $subject", subject, "", "", state.data, NoteType.AI_GENERATED)
                            }) { Icon(Icons.Filled.NoteAdd, contentDescription = "Save solution to notes") }
                        }
                    }
                }
                is AiTaskState.Error -> Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                    Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                }
            }
        }
    }
}

@Composable
private fun AiNotesGeneratorTab(
    state: AiTaskState<String>,
    onGenerate: (String, String, String, String, String, String) -> Unit,
    onSaveNote: (String, String, String, String, String, NoteType) -> Unit
) {
    val context = LocalContext.current
    var selectedBookIdx by remember { mutableIntStateOf(1) } // Science default
    val book = ALL_CLASS_8_BOOKS[selectedBookIdx]
    var chapterIdx by remember { mutableIntStateOf(0) }
    val chapter = book.chapters.getOrElse(chapterIdx) { book.chapters.first() }
    var language by remember { mutableStateOf("English") }
    var length by remember { mutableStateOf("Concise") }
    var focus by remember { mutableStateOf("Complete Chapter Notes") }
    var editableNotes by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is AiTaskState.Success) {
            editableNotes = state.data
        }
    }

    val focusTypes = listOf("Complete Chapter Notes", "Short Notes", "Definitions", "Important Questions", "Formula Sheet", "Exam Revision", "Vocabulary List")
    val lengths = listOf("Short", "Concise", "Detailed")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Select Book", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ALL_CLASS_8_BOOKS.indices.toList()) { idx ->
                    FilterChip(
                        selected = selectedBookIdx == idx,
                        onClick = { selectedBookIdx = idx; chapterIdx = 0 },
                        label = { Text(ALL_CLASS_8_BOOKS[idx].subject) }
                    )
                }
            }
            Text("Select Chapter", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(book.chapters.indices.toList()) { idx ->
                    FilterChip(
                        selected = chapterIdx == idx,
                        onClick = { chapterIdx = idx },
                        label = { Text("Ch ${book.chapters[idx].number}: ${book.chapters[idx].title.take(18)}") }
                    )
                }
            }
            Text("Note Type", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(focusTypes) { f -> FilterChip(selected = focus == f, onClick = { focus = f }, label = { Text(f) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AI_LANGUAGES.forEach { l -> FilterChip(selected = language == l, onClick = { language = l }, label = { Text(l) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                lengths.forEach { len -> FilterChip(selected = length == len, onClick = { length = len }, label = { Text(len) }) }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onGenerate(book.subject, book.title, chapter.title, language, length, focus) },
                enabled = state !is AiTaskState.Loading && state !is AiTaskState.Streaming,
                modifier = Modifier.fillMaxWidth().testTag("generate_ai_notes_btn")
            ) {
                Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate AI Notes")
            }
        }

        item {
            when (state) {
                is AiTaskState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Text("Generating structured notes...")
                }
                is AiTaskState.Streaming -> Card(shape = RoundedCornerShape(16.dp)) {
                    Text(state.partial, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                }
                is AiTaskState.Error -> Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                    Text(state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(14.dp))
                }
                else -> {}
            }
            if (editableNotes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editableNotes,
                    onValueChange = { editableNotes = it },
                    label = { Text("Edit Generated Notes") },
                    minLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onSaveNote("${chapter.title} ($focus)", book.subject, book.id, chapter.title, editableNotes, NoteType.AI_GENERATED) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.NoteAdd, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Notes")
                    }
                    OutlinedButton(
                        onClick = { printHtmlDocument(context, "AI_Notes_${chapter.number}", "${book.title} — ${chapter.title}", editableNotes) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Print, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Print / PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun AiAnswerCheckerTab(
    state: AiTaskState<AnswerCheckResult>,
    onCheck: (String, String, String, Int) -> Unit
) {
    var subject by remember { mutableStateOf("Science") }
    var marks by remember { mutableIntStateOf(3) }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp)) {
                Text(
                    "Note: AI scores are indicative practice feedback based on a rubric — not official school marks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ALL_CLASS_8_SUBJECTS) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 5).forEach { m ->
                    FilterChip(selected = marks == m, onClick = { marks = m }, label = { Text("$m Mark${if (m > 1) "s" else ""}") })
                }
            }
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                label = { Text("Exam Question") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("checker_question_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it },
                label = { Text("Your Written Answer") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("checker_answer_input")
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onCheck(subject, question, answer, marks) },
                enabled = state !is AiTaskState.Loading,
                modifier = Modifier.fillMaxWidth().testTag("check_answer_btn")
            ) {
                Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Check My Answer")
            }
        }

        item {
            when (state) {
                is AiTaskState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Text("Evaluating with marking rubric...")
                }
                is AiTaskState.Error -> Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                    Text(state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(14.dp))
                }
                is AiTaskState.Success -> {
                    val res = state.data
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(color = StatusSuccess.copy(alpha = 0.18f), shape = RoundedCornerShape(12.dp)) {
                                    Text("${res.indicativeScore} / ${res.maxMarks}", style = MaterialTheme.typography.headlineSmall, color = StatusSuccess, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                }
                                Column {
                                    Text("Indicative Rubric Score", style = MaterialTheme.typography.titleSmall)
                                    Text(res.rubricSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (res.correctPoints.isNotEmpty()) {
                                Text("Strong Points", style = MaterialTheme.typography.titleSmall, color = StatusSuccess)
                                res.correctPoints.forEach { Text("✓ $it", style = MaterialTheme.typography.bodySmall) }
                            }
                            if (res.missingPoints.isNotEmpty()) {
                                Text("Missing Points", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                res.missingPoints.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                            }
                            Text("Grammar & Clarity", style = MaterialTheme.typography.titleSmall)
                            Text(res.grammarFeedback, style = MaterialTheme.typography.bodySmall)
                            if (res.improvedAnswer.isNotBlank()) {
                                Text("Model Exam Answer", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f), shape = RoundedCornerShape(12.dp)) {
                                    Text(res.improvedAnswer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}
