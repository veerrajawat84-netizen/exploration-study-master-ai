package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ALL_CLASS_8_SUBJECTS
import com.example.data.ExamResult
import com.example.data.ExamType
import com.example.data.Flashcard
import com.example.data.QuizQuestion
import com.example.data.SharedExam
import com.example.ui.ActiveExamState
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.subjectAccentColor
import org.json.JSONArray

@Composable
fun PracticeHubScreen(
    activeExam: ActiveExamState?,
    examResults: List<ExamResult>,
    sharedExams: List<SharedExam>,
    flashcards: List<Flashcard>,
    aiQuizLoading: Boolean,
    onStartExam: (String, ExamType, String, List<QuizQuestion>?, Int) -> Unit,
    onStartAiQuiz: (String, String) -> Unit,
    onSelectOption: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onToggleReview: (Int) -> Unit,
    onSubmitExam: () -> Unit,
    onCloseExam: () -> Unit,
    onSaveFlashcard: (String?, String, String, String, String) -> Unit,
    onReviewFlashcard: (Flashcard, Boolean) -> Unit,
    onDeleteFlashcard: (String) -> Unit
) {
    if (activeExam != null) {
        ActiveExamScreen(activeExam, onSelectOption, onNavigateQuestion, onToggleReview, onSubmitExam, onCloseExam)
        return
    }

    var tab by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Practice & Exams", style = MaterialTheme.typography.headlineMedium)
            Text("Tests, Daily Quizzes & Smart Spaced-Repetition Flashcards", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Exams & Quizzes") }, modifier = Modifier.testTag("practice_tab_exams"))
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Flashcards (${flashcards.size})") }, modifier = Modifier.testTag("practice_tab_flashcards"))
        }
        if (tab == 0) {
            ExamsListTab(examResults, sharedExams, aiQuizLoading, onStartExam, onStartAiQuiz)
        } else {
            FlashcardsTab(flashcards, onSaveFlashcard, onReviewFlashcard, onDeleteFlashcard)
        }
    }
}

@Composable
private fun ExamsListTab(
    history: List<ExamResult>,
    sharedExams: List<SharedExam>,
    aiQuizLoading: Boolean,
    onStartExam: (String, ExamType, String, List<QuizQuestion>?, Int) -> Unit,
    onStartAiQuiz: (String, String) -> Unit
) {
    var selectedSubject by remember { mutableStateOf("All Subjects") }
    var aiTopic by remember { mutableStateOf("") }
    val subjects = listOf("All Subjects") + ALL_CLASS_8_SUBJECTS

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Filter Subject", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(subjects) { s -> FilterChip(selected = selectedSubject == s, onClick = { selectedSubject = s }, label = { Text(s) }) }
            }
        }

        // AI Instant Quiz Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Text("AI Custom Quiz Generator", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = aiTopic,
                        onValueChange = { aiTopic = it },
                        placeholder = { Text("Enter any chapter/topic (e.g., Exploring Forces)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val sub = if (selectedSubject == "All Subjects") "Science" else selectedSubject
                            onStartAiQuiz(sub, aiTopic.ifBlank { "Core Class 8 Concepts" })
                        },
                        enabled = !aiQuizLoading,
                        modifier = Modifier.fillMaxWidth().testTag("start_ai_quiz_btn")
                    ) {
                        if (aiQuizLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Generating 5 MCQs...")
                        } else {
                            Text("Generate & Start AI Quiz")
                        }
                    }
                }
            }
        }

        // All 8 Exam Modes
        item { Text("Examination Modes", style = MaterialTheme.typography.titleLarge) }
        items(ExamType.entries) { type ->
            val accent = if (selectedSubject == "All Subjects") MaterialTheme.colorScheme.primary else subjectAccentColor(selectedSubject)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartExam("${type.label} • $selectedSubject", type, selectedSubject, null, type.defaultMinutes) }
                    .testTag("exam_mode_${type.name.lowercase()}")
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Quiz, null, tint = accent)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(type.label, style = MaterialTheme.typography.titleSmall)
                        Text("${type.defaultMinutes} min timer • Auto-submit • Review flags", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Start", style = MaterialTheme.typography.labelLarge, color = accent)
                }
            }
        }

        if (sharedExams.isNotEmpty()) {
            item { Text("Teacher & Class Exams", style = MaterialTheme.typography.titleLarge) }
            items(sharedExams, key = { it.id }) { se ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable {
                        val parsed = parseSharedQuestions(se.questionsJson)
                        if (parsed.isNotEmpty()) {
                            onStartExam(se.title, ExamType.safeFrom(se.examType), se.subject, parsed, se.durationMinutes)
                        }
                    }
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(se.title, style = MaterialTheme.typography.titleSmall)
                            Text("${se.subject} • By ${se.creatorName} • ${se.durationMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Open", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            item { Text("Recent Exam History", style = MaterialTheme.typography.titleLarge) }
            items(history.take(8), key = { it.id }) { res ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.examTitle, style = MaterialTheme.typography.titleSmall)
                            Text("${res.subject} • ${res.score}/${res.totalQuestions} correct • Grade ${res.grade}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = if (res.percentage >= 70) StatusSuccess.copy(alpha = 0.16f) else StatusWarning.copy(alpha = 0.18f), shape = RoundedCornerShape(50.dp)) {
                            Text("${res.percentage}%", style = MaterialTheme.typography.labelLarge, color = if (res.percentage >= 70) StatusSuccess else StatusWarning, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private fun parseSharedQuestions(json: String): List<QuizQuestion> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map { i ->
        val obj = arr.getJSONObject(i)
        val opts = obj.getJSONArray("options")
        QuizQuestion(
            id = obj.optString("id", "sh_$i"),
            subject = obj.optString("subject", "General"),
            chapterTitle = obj.optString("chapterTitle", "Mixed"),
            question = obj.getString("question"),
            options = (0 until opts.length()).map { opts.getString(it) },
            correctIndex = obj.optInt("correctIndex", 0),
            explanation = obj.optString("explanation", "")
        )
    }
} catch (_: Exception) {
    emptyList()
}

@Composable
private fun ActiveExamScreen(
    state: ActiveExamState,
    onSelect: (Int, Int) -> Unit,
    onNavigate: (Int) -> Unit,
    onToggleReview: (Int) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit
) {
    val mins = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val timeText = "%02d:%02d".format(mins, secs)

    if (state.submitted) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("EXAM COMPLETE", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFCD34D))
                        Spacer(Modifier.height(8.dp))
                        Text("${state.percentage}%", style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Text("${state.score} / ${state.questions.size} Correct • Grade ${state.grade}", style = MaterialTheme.typography.titleMedium, color = Color(0xFFCCFBF1))
                        if (state.weakTopics.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text("Revise next: ${state.weakTopics.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFDE68A), textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                            Text("Done & Back to Practice")
                        }
                    }
                }
            }
            items(state.questions.indices.toList()) { idx ->
                val q = state.questions[idx]
                val chosen = state.selectedAnswers[idx] ?: -1
                val correct = chosen == q.correctIndex
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Q${idx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (correct) "✓ Correct: ${q.options.getOrNull(q.correctIndex)}" else "✗ Your answer: ${q.options.getOrNull(chosen) ?: "Skipped"} | Correct: ${q.options.getOrNull(q.correctIndex)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (correct) StatusSuccess else MaterialTheme.colorScheme.error
                        )
                        if (q.explanation.isNotBlank()) {
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
        return
    }

    val q = state.questions[state.currentIndex]
    val selectedOpt = state.selectedAnswers[state.currentIndex] ?: -1
    val flagged = state.currentIndex in state.reviewFlags

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(state.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text("Question ${state.currentIndex + 1} of ${state.questions.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(color = if (state.remainingSeconds < 60) MaterialTheme.colorScheme.error.copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50.dp)) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Timer, null, modifier = Modifier.size(16.dp))
                    Text(timeText, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.questions.indices.toList()) { idx ->
                val ans = idx in state.selectedAnswers
                val fl = idx in state.reviewFlags
                val bg = when {
                    idx == state.currentIndex -> MaterialTheme.colorScheme.primary
                    fl -> StatusWarning
                    ans -> StatusSuccess
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val fg = if (idx == state.currentIndex || fl || ans) Color.White else MaterialTheme.colorScheme.onSurface
                Surface(
                    color = bg,
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp).clickable { onNavigate(idx) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${idx + 1}", style = MaterialTheme.typography.labelMedium, color = fg)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(q.chapterTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    IconButton(onClick = { onToggleReview(state.currentIndex) }) {
                        Icon(Icons.Filled.Flag, contentDescription = "Mark for review", tint = if (flagged) StatusWarning else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(q.question, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                q.options.forEachIndexed { idx, opt ->
                    val chosen = idx == selectedOpt
                    Surface(
                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onSelect(state.currentIndex, idx) }
                    ) {
                        Text(
                            "${('A' + idx)}.  $opt",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onNavigate(state.currentIndex - 1) }, enabled = state.currentIndex > 0, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.NavigateBefore, null)
                Text("Prev")
            }
            if (state.currentIndex < state.questions.lastIndex) {
                Button(onClick = { onNavigate(state.currentIndex + 1) }, modifier = Modifier.weight(1f)) {
                    Text("Next")
                    Icon(Icons.Filled.NavigateNext, null)
                }
            } else {
                Button(onClick = onSubmit, modifier = Modifier.weight(1f).testTag("submit_exam_btn")) {
                    Text("Submit Exam")
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = onSubmit, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Finish & Submit Now")
        }
    }
}

@Composable
private fun FlashcardsTab(
    cards: List<Flashcard>,
    onSave: (String?, String, String, String, String) -> Unit,
    onReview: (Flashcard, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var filterSubject by remember { mutableStateOf("All") }
    var currentIdx by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(cards, filterSubject) {
        if (filterSubject == "All") cards else cards.filter { it.subject.equals(filterSubject, ignoreCase = true) }
    }
    val safeIdx = if (filtered.isEmpty()) 0 else currentIdx.coerceIn(0, filtered.lastIndex)
    val activeCard = filtered.getOrNull(safeIdx)
    val rotation by animateFloatAsState(if (flipped) 180f else 0f, label = "card_flip")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("All") + ALL_CLASS_8_SUBJECTS) { s ->
                    FilterChip(selected = filterSubject == s, onClick = { filterSubject = s; currentIdx = 0; flipped = false }, label = { Text(s) })
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${filtered.size} cards • ${filtered.count { it.mastered }} mastered", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row {
                    IconButton(onClick = {
                        if (filtered.size > 1) {
                            currentIdx = (0..filtered.lastIndex).random()
                            flipped = false
                        }
                    }) { Icon(Icons.Filled.Shuffle, contentDescription = "Random flashcard") }
                    Button(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_flashcard_btn")) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Card")
                    }
                }
            }
        }

        if (activeCard != null) {
            item {
                val accent = subjectAccentColor(activeCard.subject)
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = if (flipped) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                        .clickable { flipped = !flipped }
                        .testTag("flashcard_flip_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .graphicsLayer { if (flipped) rotationY = 180f },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(
                                "${activeCard.subject.uppercase()} • ${if (flipped) "ANSWER" else "QUESTION"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (flipped) activeCard.back else activeCard.front,
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center
                            )
                            if (!flipped && activeCard.hint.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text("Hint: ${activeCard.hint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Tap card to flip (${safeIdx + 1}/${filtered.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { onReview(activeCard, false); flipped = false; currentIdx = (safeIdx + 1) % filtered.size }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Close, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Revise Again")
                    }
                    Button(onClick = { onReview(activeCard, true); flipped = false; currentIdx = (safeIdx + 1) % filtered.size }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Mastered")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { currentIdx = if (safeIdx > 0) safeIdx - 1 else filtered.lastIndex; flipped = false }) { Text("← Previous") }
                    IconButton(onClick = { onDelete(activeCard.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete flashcard") }
                    TextButton(onClick = { currentIdx = (safeIdx + 1) % filtered.size; flipped = false }) { Text("Next →") }
                }
            }
        } else {
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Text("No flashcards yet in this subject. Tap 'New Card' to create one!", modifier = Modifier.padding(24.dp), textAlign = TextAlign.Center)
                }
            }
        }
    }

    if (showAddDialog) {
        var subject by remember { mutableStateOf("Science") }
        var front by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }
        var hint by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Create Smart Flashcard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ALL_CLASS_8_SUBJECTS) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                    }
                    OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Front (Term / Formula)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Back (Definition / Answer)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = hint, onValueChange = { hint = it }, label = { Text("Hint (Optional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (front.isNotBlank() && back.isNotBlank()) {
                        onSave(null, subject, front, back, hint)
                        showAddDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
