package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ExamCatalogData
import com.example.data.LocalizationHelper
import com.example.model.AppLanguage
import com.example.model.ExamCategory
import com.example.model.SyllabusStatus
import com.example.model.UserProfile
import com.example.ui.components.AnimatedGradientProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.PadhEmeraldSuccess
import com.example.ui.theme.PadhOrangeAccent
import com.example.ui.theme.PadhPurplePrimary
import com.example.viewmodel.MainViewModel

@Composable
fun ExamsHubScreen(
    mainViewModel: MainViewModel,
    profile: UserProfile
) {
    val context = LocalContext.current
    val language = AppLanguage.fromCode(profile.selectedLanguage)
    val strings = LocalizationHelper.get(language)
    val syllabusProgress by mainViewModel.syllabusProgress.collectAsStateWithLifecycle()

    var categoryFilter by remember { mutableStateOf("ALL") }
    var focusedExamId by remember(profile.selectedExams) {
        mutableStateOf(profile.selectedExams.firstOrNull() ?: "UPSC_CSE")
    }
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var noteLangTab by remember { mutableIntStateOf(0) } // 0=EN, 1=HI, 2=OR
    var odishaCatFilter by remember { mutableStateOf("All") }

    val focusedExam = remember(focusedExamId) {
        ExamCatalogData.allExams.firstOrNull { it.id == focusedExamId } ?: ExamCatalogData.allExams.first()
    }
    val hasUpscAndOpsc = profile.selectedExams.contains("UPSC_CSE") && profile.selectedExams.contains("OPSC_OAS")
    val examProgressFraction = remember(focusedExam.id, syllabusProgress) {
        mainViewModel.computeExamProgress(focusedExam.id, syllabusProgress)
    }
    val statusMap = remember(syllabusProgress) { syllabusProgress.associateBy { it.id } }

    val displayedExams = remember(categoryFilter) {
        when (categoryFilter) {
            "NATIONAL" -> ExamCatalogData.allExams.filter { it.category == ExamCategory.NATIONAL }
            "ODISHA" -> ExamCatalogData.allExams.filter { it.category == ExamCategory.ODISHA }
            else -> ExamCatalogData.allExams
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "All Exams Hub (27+ Exams)",
                subtitle = "Select multiple National & Odisha exams • Tap to focus"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All (27)", "NATIONAL" to "National (17)", "ODISHA" to "Odisha State (10)").forEach { (k, label) ->
                    FilterChip(
                        selected = categoryFilter == k,
                        onClick = { categoryFilter = k },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                displayedExams.forEach { exam ->
                    val isSelected = profile.selectedExams.contains(exam.id)
                    val isFocused = focusedExam.id == exam.id
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            focusedExamId = exam.id
                            mainViewModel.toggleExamSelection(exam.id)
                        },
                        label = {
                            Text(
                                text = if (isFocused) "★ ${exam.shortName}" else exam.shortName,
                                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (exam.category == ExamCategory.ODISHA) PadhOrangeAccent else PadhPurplePrimary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        modifier = Modifier.testTag("exam_chip_${exam.id}")
                    )
                }
            }
        }

        // Smart 80% Common Mode Banner
        if (hasUpscAndOpsc) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PadhEmeraldSuccess.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = "Smart Mode Sync", tint = PadhEmeraldSuccess)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.smartOverlapTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = PadhEmeraldSuccess,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Marking a shared GS topic updates both UPSC CSE & OPSC OAS automatically.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Focused Exam Header Card + Share Syllabus
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(focusedExam.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(focusedExam.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = {
                                val text = buildString {
                                    append("${focusedExam.name} Official Syllabus (${(examProgressFraction * 100).toInt()}% Done)\n")
                                    focusedExam.topics.forEach { append("- [${it.stage} | ${it.paper}] ${it.title}\n") }
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${focusedExam.shortName} Syllabus")
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export Syllabus Summary"))
                            },
                            modifier = Modifier.testTag("export_syllabus_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share Syllabus PDF Summary", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    AnimatedGradientProgressBar(progress = examProgressFraction)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${(examProgressFraction * 100).toInt()}% Syllabus Completed • Exam Date: ${focusedExam.examDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 4 Sub-tabs
        item {
            TabRow(selectedTabIndex = selectedSubTab) {
                listOf("Syllabus", "Notes", "Odisha", "Calendar").forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedSubTab == idx,
                        onClick = { selectedSubTab = idx },
                        text = { Text(title, maxLines = 1) }
                    )
                }
            }
        }

        when (selectedSubTab) {
            0 -> {
                items(focusedExam.topics, key = { it.id }) { topic ->
                    val status = SyllabusStatus.fromRaw(statusMap[topic.id]?.status)
                    val badgeColor = when (status) {
                        SyllabusStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurfaceVariant
                        SyllabusStatus.IN_PROGRESS -> PadhOrangeAccent
                        SyllabusStatus.DONE -> MaterialTheme.colorScheme.primary
                        SyllabusStatus.REVISED -> PadhEmeraldSuccess
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                mainViewModel.cycleSyllabusTopic(topic.id, focusedExam.id, topic.title, status)
                            }
                            .testTag("syllabus_topic_${topic.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${topic.stage} • ${topic.paper}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    if (topic.sharedWithUpscOpsc) {
                                        Text("80% Common", style = MaterialTheme.typography.labelSmall, color = PadhEmeraldSuccess, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(topic.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = badgeColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = status.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = badgeColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    val pack = focusedExam.notePack
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("1-Page Short Revision Flowchart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                IconButton(onClick = {
                                    mainViewModel.toggleBookmark(
                                        bookmarkId = "note_${focusedExam.id}",
                                        itemType = "NOTE",
                                        title = "${focusedExam.shortName}: ${pack.title}",
                                        subtitle = "1-Page Short & Multilingual Notes",
                                        noteText = pack.detailedEnglish,
                                        offlineSaved = true
                                    )
                                }) {
                                    Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save Notes Offline")
                                }
                            }
                            Text(pack.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            pack.shortNoteFlowchart.forEachIndexed { idx, step ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(step, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                                }
                                if (idx < pack.shortNoteFlowchart.lastIndex) {
                                    Text("   ↓", style = MaterialTheme.typography.titleMedium, color = PadhOrangeAccent)
                                }
                            }

                            HorizontalDivider(Modifier.padding(vertical = 4.dp))
                            Text("Quick Revision Matrix", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            pack.keyTableRows.forEach { (k, v) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(k, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.4f))
                                    Text(v, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.6f))
                                }
                            }

                            HorizontalDivider(Modifier.padding(vertical = 4.dp))
                            Text("Detailed Notes (English / Hindi / Odia)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("English", "हिन्दी", "ଓଡ଼ିଆ").forEachIndexed { idx, l ->
                                    FilterChip(
                                        selected = noteLangTab == idx,
                                        onClick = { noteLangTab = idx },
                                        label = { Text(l) }
                                    )
                                }
                            }
                            val body = when (noteLangTab) {
                                1 -> pack.detailedHindi
                                2 -> pack.detailedOdia
                                else -> pack.detailedEnglish
                            }
                            Text(body, style = MaterialTheme.typography.bodyLarge)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PadhOrangeAccent.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Topper Handwritten Tip: ${pack.topperTip}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.height(140.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_odisha_heritage),
                                contentDescription = "Odisha Art and Heritage",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC1E1042))))
                                    .padding(14.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Column {
                                    Text("Odisha Special Factory", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text("Kalinga • 30 Districts • Odia Grammar • Sambad/Samaja", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFEDD5))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "History", "Geography", "Polity & Economy", "Art & Culture", "Odia Grammar & Essay", "Sambad & Samaja CA").forEach { cat ->
                            FilterChip(
                                selected = odishaCatFilter == cat,
                                onClick = { odishaCatFilter = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }
                val odList = ExamCatalogData.odishaSpecialTopics.filter { odishaCatFilter == "All" || it.category == odishaCatFilter }
                items(odList, key = { it.id }) { od ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(od.category, style = MaterialTheme.typography.labelMedium, color = PadhOrangeAccent, fontWeight = FontWeight.Bold)
                            Text(od.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(od.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            od.keyFacts.forEach { fact ->
                                Text("• $fact", style = MaterialTheme.typography.bodyMedium)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(od.odiaHighlight, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${focusedExam.shortName} Last 5 Years Cut-Offs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            focusedExam.cutOffHistory.forEach { (yr, score) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(yr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(score, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                item {
                    Text("Unified Exam Calendar (Selected Exams)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                val selectedExamObjects = ExamCatalogData.allExams.filter { profile.selectedExams.contains(it.id) }
                items(selectedExamObjects, key = { "cal_${it.id}" }) { ex ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarToday, contentDescription = ex.shortName, tint = PadhOrangeAccent)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(ex.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Exam: ${ex.examDate}", style = MaterialTheme.typography.bodySmall)
                                Text("Admit Card: ${ex.admitCardDate}  •  Result: ${ex.resultDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
