package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.printHtmlDocument
import com.example.core.shareText
import com.example.core.shareViaWhatsApp
import com.example.data.ALL_CLASS_8_SUBJECTS
import com.example.data.Announcement
import com.example.data.ChapterProgress
import com.example.data.ExamResult
import com.example.data.LeaderboardEntry
import com.example.data.LibraryResource
import com.example.data.PlannerTask
import com.example.data.QuizQuestion
import com.example.data.STUDY_LIBRARY_RESOURCES
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.SubjectAnalytics
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.subjectAccentColor

@Composable
fun ReportsAndRolesScreen(
    profile: UserProfile?,
    analytics: List<SubjectAnalytics>,
    chapterProgress: List<ChapterProgress>,
    examResults: List<ExamResult>,
    tasks: List<PlannerTask>,
    leaderboard: List<LeaderboardEntry>,
    announcements: List<Announcement>,
    isDark: Boolean,
    onUpdateProfile: (String, String, UserRole, String, Boolean, String, Boolean) -> Unit,
    onPublishAnnouncement: (String, String, String) -> Unit,
    onCreateSharedExam: (String, String, String, Int, QuizQuestion) -> Unit,
    onExportBackup: () -> String,
    onImportBackup: (String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteData: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Report Card", "Library", "Leaderboard", "Dashboards", "Profile")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Progress & Hub", style = MaterialTheme.typography.headlineMedium)
            Text("Analytics, Library, Badges, Role Dashboards & Settings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PrimaryScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = activeTab == idx, onClick = { activeTab = idx }, text = { Text(label) })
            }
        }
        when (activeTab) {
            0 -> ReportCardTab(profile, analytics, examResults)
            1 -> StudyLibraryTab()
            2 -> LeaderboardTab(profile, leaderboard)
            3 -> RoleDashboardsTab(analytics, tasks, examResults, announcements, onPublishAnnouncement, onCreateSharedExam)
            4 -> ProfileSettingsTab(profile, isDark, onUpdateProfile, onExportBackup, onImportBackup, onSignOut, onDeleteData)
        }
    }
}

@Composable
private fun ReportCardTab(
    profile: UserProfile?,
    analytics: List<SubjectAnalytics>,
    results: List<ExamResult>
) {
    val context = LocalContext.current
    val bestScore = results.maxOfOrNull { it.percentage } ?: 0
    val avgScore = if (results.isNotEmpty()) results.map { it.percentage }.average().toInt() else 0
    val weakTopics = results.flatMap { it.weakTopics }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)
    val strongSubs = analytics.filter { it.readinessPercent >= 50 }.sortedByDescending { it.readinessPercent }
    val weakSubs = analytics.filter { it.readinessPercent < 50 }.sortedBy { it.readinessPercent }

    val reportSummary = buildString {
        appendLine("EXPLORATION — STUDY MASTER AI ULTIMATE 4.0")
        appendLine("Student: ${profile?.displayName ?: "Class 8 Explorer"} (${profile?.studentClass ?: "Class 8"})")
        appendLine("Streak: ${profile?.streakDays ?: 1} days | XP: ${profile?.totalPoints ?: 0}")
        appendLine("Best Score: $bestScore% | Average Score: $avgScore%")
        appendLine("\nSubject Readiness:")
        analytics.forEach { appendLine("• ${it.subject}: ${it.readinessPercent}% (${it.masteredCount}/${it.totalChapters} mastered)") }
        if (weakTopics.isNotEmpty()) {
            appendLine("\nRevision Priority Topics: ${weakTopics.joinToString(", ") { it.key }}")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("PERFORMANCE REPORT CARD", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFCD34D))
                    Text(profile?.displayName ?: "Class 8 Explorer", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text("${profile?.studentClass ?: "Class 8"} • Streak ${profile?.streakDays ?: 1}d • ${profile?.totalPoints ?: 0} XP", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCCFBF1))
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$bestScore%", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text("Best Score", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$avgScore%", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text("Avg Score", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${results.size}", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text("Tests Done", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { printHtmlDocument(context, "Report_Card", "Performance Report Card", reportSummary) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Print, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Print / PDF")
                }
                Button(
                    onClick = { shareViaWhatsApp(context, reportSummary) },
                    modifier = Modifier.weight(1f).testTag("share_whatsapp_report_btn")
                ) {
                    Icon(Icons.Filled.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp")
                }
            }
        }

        item { Text("Subject-Wise Readiness", style = MaterialTheme.typography.titleLarge) }
        items(analytics, key = { it.subject }) { item ->
            val accent = subjectAccentColor(item.subject)
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.subject, style = MaterialTheme.typography.titleSmall)
                        Text("${item.readinessPercent}%", style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { item.readinessPercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = accent,
                        trackColor = accent.copy(alpha = 0.14f),
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${item.masteredCount}/${item.totalChapters} chapters mastered • Avg quiz: ${item.avgQuizScore}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.TrendingUp, null, tint = MaterialTheme.colorScheme.tertiary)
                        Text("Weak Area Detection & Revision Plan", style = MaterialTheme.typography.titleSmall)
                    }
                    if (weakTopics.isNotEmpty()) {
                        Text("Frequently missed: ${weakTopics.joinToString(", ") { "${it.key} (${it.value}x)" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Priority subjects: ${weakSubs.take(2).joinToString(", ") { it.subject }.ifBlank { "All subjects progressing well!" }}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (strongSubs.isNotEmpty()) {
                        Text("Strongest: ${strongSubs.first().subject} (${strongSubs.first().readinessPercent}%)", style = MaterialTheme.typography.bodySmall, color = StatusSuccess)
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyLibraryTab() {
    val context = LocalContext.current
    var expandedId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Formula Sheets, Grammar Guides & Worksheets", style = MaterialTheme.typography.titleMedium)
            Text("Openly prepared revision resources for Class 8 learners.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(STUDY_LIBRARY_RESOURCES, key = { it.id }) { res: LibraryResource ->
            val accent = subjectAccentColor(res.subject)
            val expanded = expandedId == res.id
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().clickable { expandedId = if (expanded) null else res.id }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.MenuBook, null, tint = accent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${res.subject} • ${res.category}", style = MaterialTheme.typography.labelSmall, color = accent)
                            Text(res.title, style = MaterialTheme.typography.titleSmall)
                        }
                        IconButton(onClick = { printHtmlDocument(context, res.id, res.title, res.content) }) {
                            Icon(Icons.Filled.Print, contentDescription = "Print resource PDF")
                        }
                    }
                    if (expanded) {
                        Spacer(Modifier.height(10.dp))
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                            Text(res.content, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardTab(profile: UserProfile?, entries: List<LeaderboardEntry>) {
    val badges = listOf(
        Triple("Explorer", (profile?.totalPoints ?: 0) >= 50, "Joined Study Master"),
        Triple("Rising Star", (profile?.totalPoints ?: 0) >= 250, "Earn 250 XP"),
        Triple("Streak Master", (profile?.streakDays ?: 0) >= 7, "7-day study streak"),
        Triple("Quiz Champion", (profile?.totalPoints ?: 0) >= 1500, "Reach 1,500 XP")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Your Milestone Badges", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(badges) { (name, earned, desc) ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (earned) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.width(136.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = if (earned) Color(0xFFD97706) else Color.Gray)
                            Spacer(Modifier.height(4.dp))
                            Text(name, style = MaterialTheme.typography.titleSmall)
                            Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Weekly Learning Leaderboard (Opt-In)", style = MaterialTheme.typography.titleLarge)
            Text("Only display name & XP appear publicly — no emails or private data.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (entries.isEmpty()) {
            item { Text("No entries yet. Earn XP to lead the board!", modifier = Modifier.padding(16.dp)) }
        } else {
            items(entries.indices.toList()) { idx ->
                val e = entries[idx]
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(if (idx == 0) Color(0xFFF59E0B) else MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Text("#${idx + 1}", style = MaterialTheme.typography.labelLarge, color = if (idx == 0) Color.White else MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(e.displayName, style = MaterialTheme.typography.titleSmall)
                            Text("${e.badge} • ${e.streakDays}d streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${e.points} XP", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleDashboardsTab(
    analytics: List<SubjectAnalytics>,
    tasks: List<PlannerTask>,
    results: List<ExamResult>,
    announcements: List<Announcement>,
    onPublishAnnouncement: (String, String, String) -> Unit,
    onCreateSharedExam: (String, String, String, Int, QuizQuestion) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0=Parent, 1=Teacher, 2=Admin
    var annTitle by remember { mutableStateOf("") }
    var annBody by remember { mutableStateOf("") }
    var examTitle by remember { mutableStateOf("") }
    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Science") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("Parent View") })
                FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Teacher Tools") })
                FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("Admin Panel") })
            }
        }
        when (mode) {
            0 -> item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Parent Progress Overview", style = MaterialTheme.typography.titleMedium)
                        Text("Pending homework & tasks: ${tasks.count { !it.completed }}")
                        Text("Exams completed: ${results.size}")
                        Text("Average exam score: ${if (results.isEmpty()) "—" else "${results.map { it.percentage }.average().toInt()}%"}")
                        Text("Overall readiness: ${if (analytics.isEmpty()) 0 else analytics.map { it.readinessPercent }.average().toInt()}%")
                    }
                }
            }
            1 -> item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Create & Share Class Exam Question", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ALL_CLASS_8_SUBJECTS) { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) }) }
                        }
                        OutlinedTextField(value = examTitle, onValueChange = { examTitle = it }, label = { Text("Exam Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question Text") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A (Correct)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            if (examTitle.isNotBlank() && qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                                onCreateSharedExam(
                                    examTitle, subject, "CHAPTER_TEST", 10,
                                    QuizQuestion("t_${System.currentTimeMillis()}", subject, examTitle, qText, listOf(optA, optB, optC.ifBlank { "None" }, optD.ifBlank { "All" }), 0, "Teacher-created question")
                                )
                                examTitle = ""; qText = ""; optA = ""; optB = ""; optC = ""; optD = ""
                            }
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text("Publish Exam to Class")
                        }
                    }
                }
            }
            2 -> item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.AdminPanelSettings, null, tint = MaterialTheme.colorScheme.primary)
                            Text("Admin Announcements", style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Protected by Firestore rules: only verified administrators can publish global announcements.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Announcement Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            if (annTitle.isNotBlank() && annBody.isNotBlank()) {
                                onPublishAnnouncement(annTitle, annBody, "NOTICE")
                                annTitle = ""; annBody = ""
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Publish Announcement") }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Active Announcements: ${announcements.size}", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun ProfileSettingsTab(
    profile: UserProfile?,
    isDark: Boolean,
    onUpdateProfile: (String, String, UserRole, String, Boolean, String, Boolean) -> Unit,
    onExportBackup: () -> String,
    onImportBackup: (String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteData: () -> Unit
) {
    val context = LocalContext.current
    var name by remember(profile) { mutableStateOf(profile?.displayName ?: "Class 8 Explorer") }
    var studentClass by remember(profile) { mutableStateOf(profile?.studentClass ?: "Class 8") }
    var school by remember(profile) { mutableStateOf(profile?.schoolName ?: "") }
    var role by remember(profile) { mutableStateOf(UserRole.safeFrom(profile?.role)) }
    var darkMode by remember(isDark) { mutableStateOf(isDark) }
    var ttsLang by remember(profile) { mutableStateOf(profile?.ttsLanguage ?: "en-IN") }
    var lbVisible by remember(profile) { mutableStateOf(profile?.leaderboardVisible ?: true) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Account Profile", style = MaterialTheme.typography.titleMedium)
                            Text(profile?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = studentClass, onValueChange = { studentClass = it }, label = { Text("Class") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = school, onValueChange = { school = it }, label = { Text("School Name (Optional)") }, modifier = Modifier.fillMaxWidth())
                    Text("Workspace View Role", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(UserRole.STUDENT, UserRole.TEACHER, UserRole.PARENT).forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.label) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Dark Theme")
                        Switch(checked = darkMode, onCheckedChange = { darkMode = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show on Leaderboard (Name Only)")
                        Switch(checked = lbVisible, onCheckedChange = { lbVisible = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = ttsLang == "en-IN", onClick = { ttsLang = "en-IN" }, label = { Text("Voice: English") })
                        FilterChip(selected = ttsLang == "hi-IN", onClick = { ttsLang = "hi-IN" }, label = { Text("Voice: Hindi") })
                    }
                    Button(
                        onClick = { onUpdateProfile(name, studentClass, role, school, darkMode, ttsLang, lbVisible) },
                        modifier = Modifier.fillMaxWidth().testTag("save_profile_btn")
                    ) { Text("Save Profile & Preferences") }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backup & Restore", style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { shareText(context, "StudyMaster_Backup.json", onExportBackup()) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Backup, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export")
                        }
                        OutlinedButton(onClick = { showImportDialog = true }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Restore, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.weight(1f).testTag("sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out")
                }
                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) { Text("Delete Data") }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Restore Backup JSON") },
            text = {
                OutlinedTextField(value = importText, onValueChange = { importText = it }, label = { Text("Paste exported backup JSON") }, minLines = 5, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = {
                    if (importText.isNotBlank()) {
                        onImportBackup(importText)
                        showImportDialog = false
                        importText = ""
                    }
                }) { Text("Restore") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Study Profile?") },
            text = { Text("This deletes your cloud profile and leaderboard entry. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { showDeleteConfirm = false; onDeleteData() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}
