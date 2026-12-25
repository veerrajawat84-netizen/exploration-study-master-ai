package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ALL_CLASS_8_BOOKS
import com.example.data.Announcement
import com.example.data.ChapterProgress
import com.example.data.ChapterStatus
import com.example.data.ExamResult
import com.example.data.ExamType
import com.example.data.PlannerTask
import com.example.data.TextbookBook
import com.example.data.UserProfile
import com.example.data.dailyQuestionOfTheDay
import com.example.ui.theme.subjectAccentColor
import java.util.Calendar

@Composable
fun DashboardScreen(
    profile: UserProfile?,
    chapterProgress: List<ChapterProgress>,
    examResults: List<ExamResult>,
    tasks: List<PlannerTask>,
    announcements: List<Announcement>,
    isDark: Boolean,
    isOnline: Boolean,
    onToggleTheme: () -> Unit,
    onOpenBook: (TextbookBook) -> Unit,
    onNavigateTab: (String) -> Unit,
    onOpenAiSubTab: (Int) -> Unit,
    onStartDailyQuiz: () -> Unit,
    onOpenTools: (Int) -> Unit
) {
    val firstName = profile?.displayName?.split(" ")?.firstOrNull().orEmpty().ifBlank { "Explorer" }
    val masteredTotal = chapterProgress.count { it.status == ChapterStatus.MASTERED.name }
    val totalChapters = ALL_CLASS_8_BOOKS.sumOf { it.chapters.size }
    val pendingTasks = tasks.count { !it.completed }
    val avgScore = if (examResults.isNotEmpty()) examResults.map { it.percentage }.average().toInt() else 0
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val qotd = remember(dayOfYear) { dailyQuestionOfTheDay(dayOfYear) }
    val weakTopic = remember(examResults) {
        examResults.flatMap { it.weakTopics }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!isOnline) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.WifiOff, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                        Text(
                            "Offline Mode — textbooks & cached notes work. AI Tutor & sync resume online.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // Top Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "STUDY MASTER AI 4.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Welcome back, $firstName!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Toggle light or dark mode",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Hero Banner with Generated Editorial Art
        item {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_banner_1798202434457) else null
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAiSubTab(0) }
                    .testTag("dashboard_hero_banner")
            ) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.5f)) {
                    AsyncImage(
                        model = R.drawable.img_hero_banner_1798202434457,
                        contentDescription = "Exploration Study Master banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xE60F172A),
                                        Color(0x9914213D),
                                        Color(0x220D9488)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = Color(0xFFF59E0B).copy(alpha = 0.25f),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = "CLASS 8 • ALL 6 NCERT BOOKS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Learn Smart.\nPractice Daily.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = Color(0xFF5EEAD4), modifier = Modifier.size(16.dp))
                                Text(
                                    "Ask AI Tutor in Hindi, English or Hinglish →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFCCFBF1)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Key Stats Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.LocalFireDepartment,
                    tint = Color(0xFFEA580C),
                    value = "${profile?.streakDays ?: 1}d",
                    label = "Streak"
                )
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.EmojiEvents,
                    tint = Color(0xFFD97706),
                    value = "${profile?.totalPoints ?: 50}",
                    label = "XP Points"
                )
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.MenuBook,
                    tint = Color(0xFF0D9488),
                    value = "$masteredTotal/$totalChapters",
                    label = "Mastered"
                )
                StatChipCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.TrendingUp,
                    tint = Color(0xFF4F46E5),
                    value = if (examResults.isEmpty()) "—" else "$avgScore%",
                    label = "Avg Quiz"
                )
            }
        }

        // Quick Actions Grid
        item {
            Text("Quick Launch", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.CameraAlt,
                    label = "Photo Solver",
                    accent = Color(0xFF0D9488),
                    tag = "quick_photo_solver",
                    onClick = { onOpenAiSubTab(1) }
                )
                QuickActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Quiz,
                    label = "Daily Quiz",
                    accent = Color(0xFF4F46E5),
                    tag = "quick_daily_quiz",
                    onClick = onStartDailyQuiz
                )
                QuickActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Timer,
                    label = "Focus Timer",
                    accent = Color(0xFFE11D48),
                    tag = "quick_focus_timer",
                    onClick = { onOpenTools(1) }
                )
                QuickActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Style,
                    label = "Flashcards",
                    accent = Color(0xFFD97706),
                    tag = "quick_flashcards",
                    onClick = { onNavigateTab("practice") }
                )
            }
        }

        // 6 Textbooks Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your 6 Class 8 Books", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { onNavigateTab("books") }) {
                    Text("View All")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(ALL_CLASS_8_BOOKS, key = { it.id }) { book ->
                    val accent = subjectAccentColor(book.subject)
                    val chProg = chapterProgress.filter { it.bookId == book.id }
                    val pct = if (book.chapters.isNotEmpty()) chProg.sumOf { it.completionPercent } / book.chapters.size else 0
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .width(172.dp)
                            .clickable { onOpenBook(book) }
                            .testTag("dash_book_${book.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = book.subject.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = book.subject,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${book.chapters.size} chapters",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { pct / 100f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                color = accent,
                                trackColor = accent.copy(alpha = 0.16f),
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("$pct% complete", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Question of the Day Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("QUESTION OF THE DAY • ${qotd.subject.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(qotd.question, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Chapter: ${qotd.chapterTitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        TextButton(onClick = onStartDailyQuiz) {
                            Text("Practice Now")
                        }
                    }
                }
            }
        }

        // Smart Weak Area & Planner Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f).clickable { onNavigateTab("more") }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.TrendingUp, null, tint = Color(0xFFE11D48), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Focus Topic", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = weakTopic ?: "Take a quiz!",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f).clickable { onOpenTools(0) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.Schedule, null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Planner Tasks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "$pendingTasks pending",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }

        // Announcements (if any)
        if (announcements.isNotEmpty()) {
            item {
                Text("Announcements", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                announcements.take(2).forEach { ann ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Filled.Campaign, null, tint = MaterialTheme.colorScheme.secondary)
                            Column {
                                Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                Text(ann.body, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatChipCard(
    modifier: Modifier,
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun QuickActionTile(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
