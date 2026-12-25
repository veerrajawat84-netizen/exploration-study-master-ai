package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.printHtmlDocument
import com.example.data.ALL_CLASS_8_BOOKS
import com.example.data.ChapterProgress
import com.example.data.ChapterStatus
import com.example.data.NoteType
import com.example.data.StudyQA
import com.example.data.TextbookBook
import com.example.data.TextbookChapter
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.subjectAccentColor

@Composable
fun BooksListScreen(
    chapterProgress: List<ChapterProgress>,
    onOpenBook: (TextbookBook) -> Unit,
    onOpenChapter: (TextbookBook, TextbookChapter) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredChapters = remember(query) {
        if (query.isBlank()) emptyList()
        else ALL_CLASS_8_BOOKS.flatMap { b ->
            b.chapters.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.subject.contains(query, ignoreCase = true) ||
                    it.keyTopics.any { t -> t.contains(query, ignoreCase = true) }
            }.map { b to it }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Class 8 NCERT Library", style = MaterialTheme.typography.headlineLarge)
            Text(
                "All 6 official NCF-SE 2023 textbooks with chapter-wise notes & tests",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search any chapter or topic...") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("books_search_input")
            )
        }

        if (query.isNotBlank()) {
            item {
                Text("${filteredChapters.size} matching chapters", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
            }
            items(filteredChapters, key = { "${it.first.id}_${it.second.number}" }) { (book, chapter) ->
                val accent = subjectAccentColor(book.subject)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenChapter(book, chapter) }
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${chapter.number}", style = MaterialTheme.typography.titleSmall, color = accent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${book.subject} • ${book.title}", style = MaterialTheme.typography.labelSmall, color = accent)
                            Text(chapter.title, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        } else {
            items(ALL_CLASS_8_BOOKS, key = { it.id }) { book ->
                val accent = subjectAccentColor(book.subject)
                val progs = chapterProgress.filter { it.bookId == book.id }
                val mastered = progs.count { it.status == ChapterStatus.MASTERED.name }
                val avgPct = if (book.chapters.isNotEmpty()) progs.sumOf { it.completionPercent } / book.chapters.size else 0
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBook(book) }
                        .testTag("book_card_${book.id}")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    book.subject.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.subject.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
                                Text(book.title, style = MaterialTheme.typography.titleLarge)
                                Text(book.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(50.dp)) {
                                Text("$avgPct%", style = MaterialTheme.typography.labelLarge, color = accent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(book.intro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { avgPct / 100f },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            color = accent,
                            trackColor = accent.copy(alpha = 0.15f),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("$mastered of ${book.chapters.size} chapters mastered", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun BookDetailScreen(
    book: TextbookBook,
    chapterProgress: List<ChapterProgress>,
    onBack: () -> Unit,
    onOpenChapter: (TextbookChapter) -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = subjectAccentColor(book.subject)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("book_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to books")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(book.subject.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
                    Text(book.title, style = MaterialTheme.typography.headlineMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Book Overview", style = MaterialTheme.typography.titleSmall, color = accent)
                    Spacer(Modifier.height(4.dp))
                    Text(book.intro, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Chapters (${book.chapters.size})", style = MaterialTheme.typography.titleLarge)
        }

        items(book.chapters, key = { it.number }) { ch ->
            val prog = chapterProgress.firstOrNull { it.bookId == book.id && it.chapterNumber == ch.number }
            val status = ChapterStatus.safeFrom(prog?.status)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChapter(ch) }
                    .testTag("chapter_item_${ch.number}")
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (status == ChapterStatus.MASTERED) StatusSuccess.copy(alpha = 0.18f) else accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (status == ChapterStatus.MASTERED) {
                            Icon(Icons.Filled.CheckCircle, null, tint = StatusSuccess)
                        } else {
                            Text("${ch.number}", style = MaterialTheme.typography.titleMedium, color = accent)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ch.unitLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(ch.title, style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(status.label, style = MaterialTheme.typography.labelSmall, color = if (status == ChapterStatus.MASTERED) StatusSuccess else accent)
                            if (prog != null && prog.bestScore > 0) {
                                Text("• Best: ${prog.bestScore}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (prog?.bookmarked == true) {
                        Icon(Icons.Filled.Bookmark, contentDescription = "Bookmarked", tint = accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun ChapterStudyScreen(
    book: TextbookBook,
    chapter: TextbookChapter,
    progress: ChapterProgress?,
    isSpeaking: Boolean,
    ttsLanguage: String,
    onBack: () -> Unit,
    onUpdateStatus: (ChapterStatus, Boolean) -> Unit,
    onSavePersonalNote: (String, String, String, String, String, NoteType) -> Unit,
    onBookmarkQuestion: (StudyQA) -> Unit,
    onAskAi: (String) -> Unit,
    onStartChapterTest: () -> Unit,
    onSpeak: (String, String) -> Unit,
    onStopSpeak: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val accent = subjectAccentColor(book.subject)
    var selectedSection by remember { mutableIntStateOf(0) }
    var personalNote by remember { mutableStateOf("") }
    var revealAnswers by remember { mutableStateOf(false) }

    val sections = listOf(
        "Intro & Guide",
        "Definitions",
        "Short Notes",
        "Q&A (1-5M)",
        "MCQs",
        "Blanks / T-F / Match",
        "Revision",
        "My Notes"
    )
    val currentStatus = ChapterStatus.safeFrom(progress?.status)
    val isBookmarked = progress?.bookmarked == true

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chapter_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to chapters")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("${book.subject} • Ch ${chapter.number}", style = MaterialTheme.typography.labelSmall, color = accent)
                    Text(chapter.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onUpdateStatus(currentStatus, !isBookmarked) }) {
                    Icon(if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, contentDescription = "Bookmark chapter", tint = accent)
                }
                IconButton(onClick = {
                    val exportBody = buildString {
                        appendLine("Introduction: ${chapter.introduction}")
                        appendLine("\nExplanation:\n${chapter.explanation}")
                        appendLine("\nDefinitions:")
                        chapter.definitions.forEach { (t, d) -> appendLine("• $t: $d") }
                        appendLine("\nShort Notes:")
                        chapter.shortNotes.forEach { appendLine("• $it") }
                        appendLine("\nImportant Questions & Answers:")
                        chapter.importantQuestions.forEach { appendLine("Q (${it.marks}M): ${it.question}\nA: ${it.answer}\n") }
                        appendLine("\nRevision Checklist:")
                        chapter.revisionNotes.forEach { appendLine("• $it") }
                    }
                    printHtmlDocument(context, "Chapter_${chapter.number}_Notes", "${book.title} — ${chapter.title}", exportBody)
                }) {
                    Icon(Icons.Filled.Print, contentDescription = "Print or export PDF notes")
                }
            }

            // Mastery Progress Chips
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ChapterStatus.entries) { st ->
                    FilterChip(
                        selected = currentStatus == st,
                        onClick = { onUpdateStatus(st, isBookmarked) },
                        label = { Text(st.label) }
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (progress?.completionPercent ?: currentStatus.defaultPercent) / 100f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = accent,
                trackColor = accent.copy(alpha = 0.16f)
            )
            Spacer(Modifier.height(10.dp))

            // Voice + AI + Test Action Bar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (isSpeaking) onStopSpeak()
                        else onSpeak("${chapter.title}. ${chapter.introduction}. ${chapter.explanation}", ttsLanguage)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isSpeaking) "Stop" else "Listen", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onAskAi("Explain Class 8 ${book.subject} (${book.title}) chapter '${chapter.title}' in simple steps with examples.") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("AI Help", maxLines = 1)
                }
                Button(
                    onClick = onStartChapterTest,
                    modifier = Modifier.weight(1f).testTag("start_chapter_test_btn")
                ) {
                    Icon(Icons.Filled.Quiz, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test", maxLines = 1)
                }
            }

            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections.indices.toList()) { idx ->
                    FilterChip(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        label = { Text(sections[idx]) }
                    )
                }
            }
        }

        when (selectedSection) {
            0 -> item {
                StudySectionCard("1. Chapter Introduction", chapter.introduction, accent)
                Spacer(Modifier.height(10.dp))
                StudySectionCard("2. Complete Explanation", chapter.explanation, accent)
                Spacer(Modifier.height(10.dp))
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Important Topics", style = MaterialTheme.typography.titleMedium, color = accent)
                        Spacer(Modifier.height(8.dp))
                        chapter.keyTopics.forEach { t ->
                            Text("• $t", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }
            1 -> items(chapter.definitions) { (term, def) ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text(term, style = MaterialTheme.typography.titleMedium, color = accent)
                        Spacer(Modifier.height(4.dp))
                        Text(def, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            2 -> item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("4. Short Notes", style = MaterialTheme.typography.titleMedium, color = accent)
                        Spacer(Modifier.height(8.dp))
                        chapter.shortNotes.forEach { n ->
                            Text("▸ $n", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }
            3 -> items(chapter.importantQuestions) { qa ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(50.dp)) {
                                Text("${qa.marks} Mark • ${qa.category}", style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            IconButton(onClick = { onBookmarkQuestion(qa) }) {
                                Icon(Icons.Filled.BookmarkBorder, contentDescription = "Bookmark this question")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Q: ${qa.question}", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text("Ans: ${qa.answer}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            4 -> items(chapter.mcqs) { q ->
                var chosen by remember { mutableIntStateOf(-1) }
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text(q.question, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        q.options.forEachIndexed { idx, opt ->
                            val bg = when {
                                chosen == -1 -> MaterialTheme.colorScheme.surfaceVariant
                                idx == q.correctIndex -> StatusSuccess.copy(alpha = 0.2f)
                                idx == chosen -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { chosen = idx }
                            ) {
                                Text("${('A' + idx)}. $opt", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                            }
                        }
                        AnimatedVisibility(visible = chosen != -1) {
                            Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
            5 -> item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Practice Exercises", style = MaterialTheme.typography.titleMedium)
                    TextButtonOrChip(if (revealAnswers) "Hide Answers" else "Show Answers") { revealAnswers = !revealAnswers }
                }
                Spacer(Modifier.height(8.dp))
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Fill in the Blanks", style = MaterialTheme.typography.titleSmall, color = accent)
                        chapter.fillInBlanks.forEach { (q, a) ->
                            Text("• $q", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                            if (revealAnswers) Text("  Answer: $a", style = MaterialTheme.typography.bodySmall, color = StatusSuccess)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("True or False", style = MaterialTheme.typography.titleSmall, color = accent)
                        chapter.trueFalse.forEach { (stmt, ans) ->
                            Text("• $stmt", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                            if (revealAnswers) Text("  Answer: ${if (ans) "True" else "False"}", style = MaterialTheme.typography.bodySmall, color = StatusSuccess)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Match the Following", style = MaterialTheme.typography.titleSmall, color = accent)
                        chapter.matchPairs.forEach { (left, right) ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(left, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Text("→  $right", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.2f))
                            }
                        }
                    }
                }
            }
            6 -> item {
                StudySectionCard(
                    title = "13. Quick Revision Checklist",
                    body = chapter.revisionNotes.joinToString("\n\n") { "✓  $it" },
                    accent = accent
                )
            }
            7 -> item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Save Personal Chapter Notes", style = MaterialTheme.typography.titleMedium, color = accent)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = personalNote,
                            onValueChange = { personalNote = it },
                            placeholder = { Text("Write formulas, key points, or doubts for ${chapter.title}...") },
                            minLines = 5,
                            modifier = Modifier.fillMaxWidth().testTag("chapter_personal_note_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (personalNote.isNotBlank()) {
                                    onSavePersonalNote(
                                        "${chapter.title} — My Notes",
                                        book.subject,
                                        book.id,
                                        chapter.title,
                                        personalNote,
                                        NoteType.CHAPTER
                                    )
                                    personalNote = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("save_chapter_note_btn")
                        ) {
                            Text("Save to Digital Notebook")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun StudySectionCard(title: String, body: String, accent: Color) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun TextButtonOrChip(label: String, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(50.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
