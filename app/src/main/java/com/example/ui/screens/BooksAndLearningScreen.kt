package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyCatalogData
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.NcertChapter
import com.example.model.UserProfile
import com.example.model.VideoLesson
import com.example.ui.components.SectionHeader
import com.example.ui.theme.PadhEmeraldSuccess
import com.example.ui.theme.PadhOrangeAccent
import com.example.ui.theme.PadhPurplePrimary
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun BooksAndLearningScreen(
    mainViewModel: MainViewModel,
    aiViewModel: AiTutorViewModel,
    profile: UserProfile,
    initialSubTab: Int = 0
) {
    val language = AppLanguage.fromCode(profile.selectedLanguage)
    val bookmarks by mainViewModel.bookmarks.collectAsStateWithLifecycle()
    val ncertAiState by aiViewModel.ncertAiState.collectAsStateWithLifecycle()
    val essayEvalState by aiViewModel.essayEvalState.collectAsStateWithLifecycle()

    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }

    // NCERT state
    var classFilter by remember { mutableIntStateOf(0) } // 0=All, else 6..12
    var subjectFilter by remember { mutableStateOf("All") }
    var activeChapter by remember { mutableStateOf<NcertChapter?>(null) }
    var highlightEnabled by remember { mutableStateOf(false) }
    var readerNote by remember { mutableStateOf("") }
    val chapterQuizAnswers = remember { mutableStateMapOf<Int, Int>() }

    // Video state
    var playlistFilter by remember { mutableStateOf("All") }
    var activeVideo by remember { mutableStateOf<VideoLesson?>(null) }
    var isVideoPlaying by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var videoProgress by remember { mutableFloatStateOf(0f) }

    // English & Essay state
    val grammarAnswers = remember { mutableStateMapOf<Int, Int>() }
    var selectedEssayTopic by remember { mutableStateOf(StudyCatalogData.weeklyEssayTopics.first()) }
    var essayInput by remember { mutableStateOf("") }

    LaunchedEffect(activeVideo, isVideoPlaying, playbackSpeed) {
        while (activeVideo != null && isVideoPlaying && videoProgress < 1f) {
            delay((1000f / playbackSpeed).toLong().coerceAtLeast(250L))
            videoProgress = (videoProgress + 0.02f).coerceAtMost(1f)
            if (videoProgress >= 1f) {
                isVideoPlaying = false
                mainViewModel.addStudyMinutesAndXp(activeVideo?.durationMinutes ?: 5, 25)
            }
        }
    }

    val bookmarkMap = remember(bookmarks) { bookmarks.associateBy { it.id } }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            listOf("NCERT (6-12)", "Video Lessons", "English & Essay").forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (activeChapter == null) {
                        item {
                            SectionHeader(
                                title = "NCERT Books Library (Class 6–12)",
                                subtitle = "In-app reader, highlighter, offline save & AI 5-MCQ quiz"
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0, 6, 7, 8, 9, 10, 11, 12).forEach { cls ->
                                    FilterChip(
                                        selected = classFilter == cls,
                                        onClick = { classFilter = cls },
                                        label = { Text(if (cls == 0) "All Classes" else "Class $cls") }
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("All", "Polity", "History", "Geography", "Economy").forEach { subj ->
                                    FilterChip(
                                        selected = subjectFilter == subj,
                                        onClick = { subjectFilter = subj },
                                        label = { Text(subj) }
                                    )
                                }
                            }
                        }

                        val filtered = StudyCatalogData.ncertChapters.filter {
                            (classFilter == 0 || it.classLevel == classFilter) &&
                                (subjectFilter == "All" || it.subject == subjectFilter)
                        }
                        items(filtered, key = { it.id }) { ch ->
                            val bm = bookmarkMap[ch.id]
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        activeChapter = ch
                                        readerNote = bm?.noteText ?: ""
                                        chapterQuizAnswers.clear()
                                        mainViewModel.setLastResumeLabel(ch.chapterTitle)
                                    }
                                    .testTag("ncert_chapter_${ch.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.MenuBook, contentDescription = ch.subject, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Class ${ch.classLevel} • ${ch.subject} • ${ch.readMinutes} min",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PadhOrangeAccent
                                        )
                                        Text(ch.chapterTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (bm?.offlineSaved == true) {
                                            Text("Saved Offline", style = MaterialTheme.typography.labelSmall, color = PadhEmeraldSuccess)
                                        }
                                    }
                                    IconButton(onClick = {
                                        mainViewModel.toggleBookmark(
                                            bookmarkId = ch.id,
                                            itemType = "NCERT",
                                            title = ch.chapterTitle,
                                            subtitle = "Class ${ch.classLevel} • ${ch.subject}",
                                            noteText = ch.keyHighlights.joinToString("\n"),
                                            offlineSaved = !(bm?.offlineSaved ?: false)
                                        )
                                    }) {
                                        Icon(
                                            imageVector = if (bm != null) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = "Bookmark NCERT",
                                            tint = if (bm != null) PadhOrangeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val ch = activeChapter!!
                        val bm = bookmarkMap[ch.id]
                        item {
                            OutlinedButton(onClick = { activeChapter = null }) {
                                Text("← Back to NCERT Library")
                            }
                            Spacer(Modifier.height(8.dp))
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Class ${ch.classLevel} • ${ch.subject}", style = MaterialTheme.typography.labelMedium, color = PadhOrangeAccent)
                                    Text(ch.chapterTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = highlightEnabled,
                                            onClick = { highlightEnabled = !highlightEnabled },
                                            label = { Text(if (highlightEnabled) "Highlighted" else "Highlight Mode") },
                                            leadingIcon = { Icon(Icons.Filled.FormatColorFill, contentDescription = "Highlight", modifier = Modifier.size(16.dp)) }
                                        )
                                        FilterChip(
                                            selected = bm?.offlineSaved == true,
                                            onClick = {
                                                mainViewModel.toggleBookmark(
                                                    ch.id, "NCERT", ch.chapterTitle, "Class ${ch.classLevel} • ${ch.subject}", readerNote, !(bm?.offlineSaved ?: false)
                                                )
                                            },
                                            label = { Text(if (bm?.offlineSaved == true) "Offline Saved" else "Save Offline") },
                                            leadingIcon = { Icon(Icons.Filled.DownloadDone, contentDescription = "Offline Save", modifier = Modifier.size(16.dp)) }
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (highlightEnabled) Color(0xFFFEF08A).copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = ch.content,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }

                                    Text("Key NCERT Exam Takeaways:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    ch.keyHighlights.forEach { hl ->
                                        Text("• $hl", style = MaterialTheme.typography.bodyMedium)
                                    }

                                    OutlinedTextField(
                                        value = readerNote,
                                        onValueChange = { readerNote = it },
                                        label = { Text("My Chapter Notes & Margins") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 2
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilledTonalButton(onClick = {
                                            mainViewModel.toggleBookmark(
                                                ch.id, "NCERT", ch.chapterTitle, "Class ${ch.classLevel} • ${ch.subject}", readerNote, true
                                            )
                                        }) {
                                            Text("Save Note & Bookmark")
                                        }
                                        Button(
                                            onClick = { aiViewModel.generateNcertSummaryAndQuiz(ch.chapterTitle, ch.content, language) },
                                            colors = ButtonDefaults.buttonColors(containerColor = PadhPurplePrimary),
                                            modifier = Modifier.testTag("ncert_ai_summary_button")
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Summary", modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("AI 1-Page + 5 MCQs")
                                        }
                                    }
                                }
                            }
                        }

                        // AI 1-Page Chapter Summary + 5 MCQs
                        item {
                            when (val state = ncertAiState) {
                                is AsyncUiState.Loading -> {
                                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                            Spacer(Modifier.width(10.dp))
                                            Text("Generating 1-Page NCERT Summary & 5 Prelims MCQs...")
                                        }
                                    }
                                }
                                is AsyncUiState.Success -> {
                                    val aiRes = state.data
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("AI 1-Page Revision Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(aiRes.onePageSummary, style = MaterialTheme.typography.bodyMedium)
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                aiRes.keyTerms.forEach { term ->
                                                    Surface(shape = CircleShape, color = PadhOrangeAccent.copy(alpha = 0.14f)) {
                                                        Text(term, style = MaterialTheme.typography.labelSmall, color = PadhOrangeAccent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                                    }
                                                }
                                            }
                                            HorizontalDivider()
                                            Text("Chapter Check: 5 AI Prelims MCQs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            aiRes.mcqs.forEachIndexed { qIdx, q ->
                                                val chosen = chapterQuizAnswers[qIdx]
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text("Q${qIdx + 1}. ${q.question}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                    q.options.forEachIndexed { optIdx, opt ->
                                                        val bg = when {
                                                            chosen == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                            optIdx == q.correctIndex -> PadhEmeraldSuccess.copy(alpha = 0.2f)
                                                            chosen == optIdx -> MaterialTheme.colorScheme.errorContainer
                                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                                        }
                                                        Surface(
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = bg,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable {
                                                                    chapterQuizAnswers[qIdx] = optIdx
                                                                    if (optIdx == q.correctIndex) mainViewModel.addStudyMinutesAndXp(2, 10)
                                                                }
                                                        ) {
                                                            Text("${('A' + optIdx)}. $opt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                                                        }
                                                    }
                                                    if (chosen != null) {
                                                        Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                is AsyncUiState.Error -> {
                                    Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                }
                                else -> {}
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        SectionHeader(
                            title = "Video Learning (Khan Academy Style)",
                            subtitle = "5–10 min topic micro-lessons with 1x/1.5x/2x & Offline"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "GS-1", "GS-2", "GS-3", "GS-4", "Optional", "OPSC", "SSC").forEach { pl ->
                                FilterChip(
                                    selected = playlistFilter == pl,
                                    onClick = { playlistFilter = pl },
                                    label = { Text(pl) }
                                )
                            }
                        }
                    }

                    if (activeVideo != null) {
                        val v = activeVideo!!
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1436)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("${v.playlist} • ${v.durationMinutes} min", style = MaterialTheme.typography.labelMedium, color = PadhOrangeAccent)
                                    Text(v.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Mentor: ${v.instructor}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD4D4D8))
                                    LinearProgressIndicator(
                                        progress = { videoProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(99.dp)),
                                        color = PadhOrangeAccent,
                                        trackColor = Color.White.copy(alpha = 0.2f)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = { isVideoPlaying = !isVideoPlaying },
                                            colors = ButtonDefaults.buttonColors(containerColor = PadhOrangeAccent)
                                        ) {
                                            Icon(if (isVideoPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Play Pause Video")
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isVideoPlaying) "Pause" else "Play Lesson")
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf(1f, 1.5f, 2f).forEach { spd ->
                                                FilterChip(
                                                    selected = playbackSpeed == spd,
                                                    onClick = { playbackSpeed = spd },
                                                    label = { Text("${spd}x") }
                                                )
                                            }
                                        }
                                    }
                                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.08f)) {
                                        Text(v.scriptPreview, style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.padding(10.dp))
                                    }
                                    v.keyTakeaways.forEach { tk ->
                                        Text("✓ $tk", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA7F3D0))
                                    }
                                }
                            }
                        }
                    }

                    val vids = StudyCatalogData.videoLessons.filter { playlistFilter == "All" || it.playlist == playlistFilter }
                    items(vids, key = { it.id }) { v ->
                        val isSaved = bookmarkMap[v.id]?.offlineSaved == true
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeVideo = v
                                    videoProgress = 0.1f
                                    isVideoPlaying = true
                                    mainViewModel.setLastResumeLabel("Video: ${v.title}")
                                }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.PlayCircle, contentDescription = v.title, tint = PadhOrangeAccent, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${v.playlist} • ${v.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(v.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(v.instructor, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    mainViewModel.toggleBookmark(
                                        v.id, "VIDEO", v.title, "${v.playlist} • ${v.durationMinutes}m", v.keyTakeaways.joinToString("\n"), !isSaved
                                    )
                                }) {
                                    Icon(
                                        Icons.Filled.DownloadDone,
                                        contentDescription = "Save Video Offline",
                                        tint = if (isSaved) PadhEmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    // English Grammar + Daily 5 Vocab + Weekly Essay AI Evaluation
                    item {
                        val rule = StudyCatalogData.dailyGrammarRule
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Daily Grammar Rule", style = MaterialTheme.typography.labelLarge, color = PadhOrangeAccent)
                                Text(rule.ruleTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(rule.explanation, style = MaterialTheme.typography.bodyMedium)
                                rule.examples.forEach { ex ->
                                    Text("• $ex", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                                Text("10 Practice Questions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                rule.practiceQuestions.forEachIndexed { idx, q ->
                                    val chosen = grammarAnswers[idx]
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("${idx + 1}. ${q.question}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            q.options.forEachIndexed { optIdx, opt ->
                                                FilterChip(
                                                    selected = chosen == optIdx,
                                                    onClick = {
                                                        grammarAnswers[idx] = optIdx
                                                        if (optIdx == q.correctIndex) mainViewModel.addStudyMinutesAndXp(1, 5)
                                                    },
                                                    label = { Text(opt) }
                                                )
                                            }
                                        }
                                        if (chosen != null) {
                                            Text(
                                                text = if (chosen == q.correctIndex) "✓ Correct! ${q.explanation}" else "✗ ${q.explanation}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (chosen == q.correctIndex) PadhEmeraldSuccess else MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader("Daily 5 Vocab (Hindi + Odia + UPSC Usage)")
                    }
                    items(StudyCatalogData.dailyVocabList, key = { it.word }) { v ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(v.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(v.partOfSpeech, style = MaterialTheme.typography.labelSmall, color = PadhOrangeAccent)
                                }
                                Text("EN: ${v.meaningEn}", style = MaterialTheme.typography.bodySmall)
                                Text("HI: ${v.meaningHi}  •  OR: ${v.meaningOr}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                Text("UPSC Usage: \"${v.upscUsage}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Weekly Essay Topic + AI Evaluation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StudyCatalogData.weeklyEssayTopics.forEachIndexed { idx, topic ->
                                        FilterChip(
                                            selected = selectedEssayTopic == topic,
                                            onClick = { selectedEssayTopic = topic },
                                            label = { Text("Topic ${idx + 1}") }
                                        )
                                    }
                                }
                                Text(selectedEssayTopic, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                OutlinedTextField(
                                    value = essayInput,
                                    onValueChange = { essayInput = it },
                                    label = { Text("Write your essay outline or full essay...") },
                                    minLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { aiViewModel.evaluateEssay(selectedEssayTopic, essayInput, language) },
                                    modifier = Modifier.fillMaxWidth().testTag("evaluate_essay_button")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Evaluate Essay")
                                    Spacer(Modifier.width(6.dp))
                                    Text("Evaluate Essay with PadhAI")
                                }
                                when (val st = essayEvalState) {
                                    is AsyncUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp))
                                    is AsyncUiState.Success -> {
                                        val res = st.data
                                        Text("Score: ${res.scoreOutOf100}/100", style = MaterialTheme.typography.titleMedium, color = PadhEmeraldSuccess, fontWeight = FontWeight.Bold)
                                        Text("Thesis & Flow: ${res.thesisAndFlow}", style = MaterialTheme.typography.bodySmall)
                                        Text("Depth: ${res.philosophicalDepth}", style = MaterialTheme.typography.bodySmall)
                                        res.actionableFixes.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                    }
                                    is AsyncUiState.Error -> Text(st.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
