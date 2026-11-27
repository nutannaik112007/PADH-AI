package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyCatalogData
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.OdishaDistrictItem
import com.example.model.QuizQuestion
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatDurationTimer
import com.example.ui.theme.MonoStatStyle
import com.example.ui.theme.PadhEmeraldSuccess
import com.example.ui.theme.PadhOrangeAccent
import com.example.ui.theme.PadhPurplePrimary
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun TestsAndPracticeScreen(
    mainViewModel: MainViewModel,
    aiViewModel: AiTutorViewModel,
    profile: UserProfile,
    initialSubTab: Int = 0
) {
    val language = AppLanguage.fromCode(profile.selectedLanguage)
    val attempts by mainViewModel.testAttempts.collectAsStateWithLifecycle()
    val wrongMcqState by aiViewModel.wrongMcqState.collectAsStateWithLifecycle()
    val pyqPredState by aiViewModel.pyqPredictionState.collectAsStateWithLifecycle()

    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }

    // Active Mock Test Engine state
    var activeTestTitle by remember { mutableStateOf<String?>(null) }
    var activeTestId by remember { mutableStateOf("daily_10") }
    var activeQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentQIndex by remember { mutableIntStateOf(0) }
    var negativeMark by remember { mutableStateOf(0.66) }
    var timerRemainingSec by remember { mutableIntStateOf(0) }
    var totalElapsedSec by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var lastResultAttempt by remember { mutableStateOf<TestAttempt?>(null) }
    var reviewingSolutions by remember { mutableStateOf(false) }

    // PYQ Vault state
    var pyqExamFilter by remember { mutableStateOf("All") }
    var pyqYearFilter by remember { mutableIntStateOf(0) }
    var pyqTopicQuery by remember { mutableStateOf("Federalism & Governor Powers") }
    val pyqAnswers = remember { mutableStateMapOf<String, Int>() }

    // Odisha Map Quiz state
    var selectedDistrict by remember { mutableStateOf(StudyCatalogData.odishaDistrictsQuiz.first()) }
    var mapQuizIndex by remember { mutableIntStateOf(0) }
    var mapQuizFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeTestTitle) {
        if (activeTestTitle != null && !reviewingSolutions) {
            while (activeTestTitle != null && timerRemainingSec > 0) {
                delay(1000L)
                timerRemainingSec -= 1
                totalElapsedSec += 1
            }
        }
    }

    fun launchTest(id: String, title: String, questions: List<QuizQuestion>, durationSec: Int, neg: Double) {
        activeTestId = id
        activeTestTitle = title
        activeQuestions = questions
        currentQIndex = 0
        timerRemainingSec = durationSec
        totalElapsedSec = 0
        negativeMark = neg
        selectedAnswers.clear()
        lastResultAttempt = null
        reviewingSolutions = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            listOf("Test Series", "PYQ & Predictor", "Odisha Map Quiz").forEachIndexed { idx, title ->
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
                    if (activeTestTitle == null) {
                        item {
                            SectionHeader(
                                title = "Testbook-Style Test Series",
                                subtitle = "Real -0.66 Prelims negative marking, AIR estimate & AI solutions"
                            )
                        }
                        item {
                            TestLaunchCard(
                                title = "Daily Current Affairs & GS Quiz",
                                meta = "10 Questions • 12 Mins • -0.66 Negative",
                                badge = "DAILY",
                                tint = PadhOrangeAccent,
                                testTag = "start_daily_quiz_button"
                            ) {
                                launchTest("daily_10", "Daily Quiz (10 Qs)", StudyCatalogData.coreQuestions.take(10), 12 * 60, 0.66)
                            }
                        }
                        item {
                            TestLaunchCard(
                                title = "Weekly Combined UPSC + OPSC Mock",
                                meta = "20 Questions • 24 Mins • -0.66 Negative",
                                badge = "WEEKLY",
                                tint = PadhPurplePrimary,
                                testTag = "start_weekly_mock_button"
                            ) {
                                launchTest("weekly_20", "Weekly Mock (20 Qs)", StudyCatalogData.coreQuestions, 24 * 60, 0.66)
                            }
                        }
                        item {
                            TestLaunchCard(
                                title = "Full UPSC/OPSC Prelims GS-I Mock",
                                meta = "100 Questions • 2 Hours Timer • -0.66 Negative",
                                badge = "FULL MOCK",
                                tint = PadhEmeraldSuccess,
                                testTag = "start_full_mock_button"
                            ) {
                                launchTest("full_100", "Full Prelims Mock (100 Qs)", StudyCatalogData.buildFullPrelimsMock100(), 120 * 60, 0.66)
                            }
                        }

                        // Result Card after submission
                        if (lastResultAttempt != null) {
                            val res = lastResultAttempt!!
                            item {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Test Completed: ${res.testTitle}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        val estAir = (8000 - (res.score * 60).toInt()).coerceIn(18, 9500)
                                        Text(
                                            text = "Score: ${res.score} / ${res.maxScore}  •  Est. AIR #$estAir",
                                            style = MonoStatStyle.copy(color = MaterialTheme.colorScheme.primary)
                                        )
                                        Text(
                                            "Correct: ${res.correctCount}  •  Wrong: ${res.wrongCount} (-${"%.2f".format(res.wrongCount * negativeMark)})  •  Skipped: ${res.skippedCount}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "Avg Time/Question: ${(res.timeTakenSeconds.toFloat() / (res.correctCount + res.wrongCount).coerceAtLeast(1)).toInt()}s",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        if (res.weakTopics.isNotEmpty()) {
                                            Text("Weak Topics: ${res.weakTopics.joinToString(", ")}", style = MaterialTheme.typography.labelMedium, color = PadhOrangeAccent)
                                        }
                                        FilledTonalButton(onClick = {
                                            activeTestTitle = res.testTitle
                                            reviewingSolutions = true
                                        }) {
                                            Text("View Detailed Solutions & AI Explanations")
                                        }
                                    }
                                }
                            }
                        }

                        // Analytics: Strong/Weak Topics Graph + Recent Attempts
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Performance Analytics (Strong vs Weak Topics)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    val bars = listOf(
                                        "Polity" to 0.84f,
                                        "Odisha GK" to 0.78f,
                                        "History" to 0.65f,
                                        "Economy" to 0.48f,
                                        "Env/Sci" to 0.56f
                                    )
                                    bars.forEach { (topic, pct) ->
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Text(topic, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(72.dp))
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(14.dp)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(99.dp))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(pct)
                                                        .height(14.dp)
                                                        .background(
                                                            if (pct >= 0.7f) PadhEmeraldSuccess else if (pct >= 0.55f) PadhPurplePrimary else PadhOrangeAccent,
                                                            RoundedCornerShape(99.dp)
                                                        )
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    if (attempts.isNotEmpty()) {
                                        HorizontalDivider()
                                        Text("Recent Attempts (${attempts.size})", style = MaterialTheme.typography.labelLarge)
                                        attempts.take(3).forEach { att ->
                                            Text("• ${att.testTitle}: ${att.score}/${att.maxScore} (${att.correctCount}✓ ${att.wrongCount}✗)", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    } else if (!reviewingSolutions && activeQuestions.isNotEmpty()) {
                        // Active Mock Test UI
                        val q = activeQuestions[currentQIndex]
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(onClick = { activeTestTitle = null }) { Text("Exit") }
                                Surface(shape = CircleShape, color = PadhOrangeAccent.copy(alpha = 0.16f)) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Timer, contentDescription = "Timer", tint = PadhOrangeAccent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(formatDurationTimer(timerRemainingSec), style = MonoStatStyle.copy(color = PadhOrangeAccent))
                                    }
                                }
                                Button(
                                    onClick = {
                                        val res = mainViewModel.submitQuizAttempt(
                                            activeTestId, activeTestTitle!!, profile.targetExam,
                                            activeQuestions, selectedAnswers.toMap(), totalElapsedSec, negativeMark
                                        )
                                        lastResultAttempt = res
                                        reviewingSolutions = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PadhEmeraldSuccess),
                                    modifier = Modifier.testTag("submit_test_button")
                                ) {
                                    Text("Submit")
                                }
                            }
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Question ${currentQIndex + 1} of ${activeQuestions.size}  •  ${q.topic}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    q.options.forEachIndexed { idx, opt ->
                                        val isPicked = selectedAnswers[currentQIndex] == idx
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isPicked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedAnswers[currentQIndex] = idx }
                                        ) {
                                            Text(
                                                text = "${('A' + idx)}. $opt",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        OutlinedButton(
                                            onClick = { if (currentQIndex > 0) currentQIndex-- },
                                            enabled = currentQIndex > 0
                                        ) { Text("Previous") }
                                        OutlinedButton(
                                            onClick = { selectedAnswers.remove(currentQIndex) }
                                        ) { Text("Clear") }
                                        Button(
                                            onClick = { if (currentQIndex < activeQuestions.lastIndex) currentQIndex++ },
                                            enabled = currentQIndex < activeQuestions.lastIndex
                                        ) { Text("Next") }
                                    }
                                }
                            }
                        }
                    } else {
                        // Solution & AI Wrong-Answer Explanation Review
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Detailed Solutions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Button(onClick = { activeTestTitle = null; reviewingSolutions = false }) { Text("Done") }
                            }
                            if (wrongMcqState !is AsyncUiState.Idle) {
                                Spacer(Modifier.height(8.dp))
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("PadhAI Mentor Explanation", style = MaterialTheme.typography.labelLarge, color = PadhOrangeAccent)
                                        when (val st = wrongMcqState) {
                                            is AsyncUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(18.dp))
                                            is AsyncUiState.Success -> Text(st.data, style = MaterialTheme.typography.bodySmall)
                                            is AsyncUiState.Error -> Text(st.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                            else -> {}
                                        }
                                    }
                                }
                            }
                        }
                        items(activeQuestions.take(20).indices.toList()) { idx ->
                            val q = activeQuestions[idx]
                            val picked = selectedAnswers[idx]
                            val isWrong = picked != null && picked != q.correctIndex
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Q${idx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Correct: ${q.options[q.correctIndex]}", style = MaterialTheme.typography.bodySmall, color = PadhEmeraldSuccess, fontWeight = FontWeight.Bold)
                                    if (isWrong) {
                                        Text("Your Choice: ${q.options[picked!!]}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                    }
                                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (isWrong) {
                                        FilledTonalButton(
                                            onClick = {
                                                aiViewModel.explainWrongMcq(
                                                    q.question,
                                                    q.options[picked!!],
                                                    q.options[q.correctIndex],
                                                    language
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = "Explain Why Wrong", modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("AI Explain Why Wrong")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // PYQ 2013-2025 + AI PYQ Predictor
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.TrendingUp, contentDescription = "PYQ Predictor", tint = PadhOrangeAccent)
                                    Spacer(Modifier.width(6.dp))
                                    Text("AI PYQ Predictor (2026/2027)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                OutlinedTextField(
                                    value = pyqTopicQuery,
                                    onValueChange = { pyqTopicQuery = it },
                                    label = { Text("Enter Topic (e.g. Uniform Civil Code, Chilika Ramsar)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { aiViewModel.predictPyq(pyqTopicQuery, profile.targetExam) },
                                    modifier = Modifier.fillMaxWidth().testTag("predict_pyq_button")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Predict")
                                    Spacer(Modifier.width(6.dp))
                                    Text("Predict Prelims Probability")
                                }
                                when (val st = pyqPredState) {
                                    is AsyncUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                    is AsyncUiState.Success -> {
                                        val p = st.data
                                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("${p.topic}: ${p.probabilityPercent}% Chance in Next Prelims", style = MaterialTheme.typography.titleSmall, color = PadhOrangeAccent, fontWeight = FontWeight.Bold)
                                                Text(p.reasoning, style = MaterialTheme.typography.bodySmall)
                                                p.focusSubtopics.forEach { Text("• Focus: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                                            }
                                        }
                                    }
                                    is AsyncUiState.Error -> Text(st.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                    else -> {}
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader("PYQ Vault (2013–2025)", "Filter by Exam & Year")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("All", "UPSC_CSE", "OPSC_OAS", "SSC_CGL").forEach { ex ->
                                FilterChip(selected = pyqExamFilter == ex, onClick = { pyqExamFilter = ex }, label = { Text(ex.replace("_", " ")) })
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0, 2025, 2024, 2023, 2022, 2021, 2019, 2017, 2013).forEach { yr ->
                                FilterChip(
                                    selected = pyqYearFilter == yr,
                                    onClick = { pyqYearFilter = yr },
                                    label = { Text(if (yr == 0) "All Years" else "$yr") }
                                )
                            }
                        }
                    }

                    val pyqs = StudyCatalogData.coreQuestions.filter {
                        (pyqExamFilter == "All" || it.examTag == pyqExamFilter) &&
                            (pyqYearFilter == 0 || it.year == pyqYearFilter)
                    }
                    items(pyqs, key = { "pyq_${it.id}" }) { q ->
                        val picked = pyqAnswers[q.id]
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${q.examTag.replace("_", " ")} • ${q.year} • ${q.topic}", style = MaterialTheme.typography.labelSmall, color = PadhOrangeAccent)
                                Text(q.question, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                q.options.forEachIndexed { idx, opt ->
                                    val bg = when {
                                        picked == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        idx == q.correctIndex -> PadhEmeraldSuccess.copy(alpha = 0.2f)
                                        picked == idx -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = bg,
                                        modifier = Modifier.fillMaxWidth().clickable { pyqAnswers[q.id] = idx }
                                    ) {
                                        Text("${('A' + idx)}. $opt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                                    }
                                }
                                if (picked != null) {
                                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Interactive Odisha 30-District Map Quiz
                    val districts = StudyCatalogData.odishaDistrictsQuiz
                    val targetDistrict = districts[mapQuizIndex % districts.size]
                    item {
                        SectionHeader(
                            title = "Interactive Odisha Map Quiz",
                            subtitle = "Tap districts on the map to explore heritage, rivers & answer quiz"
                        )
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PadhOrangeAccent.copy(alpha = 0.14f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("MAP QUIZ CHALLENGE", style = MaterialTheme.typography.labelSmall, color = PadhOrangeAccent, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Tap the district famous for: ${targetDistrict.famousFor}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (mapQuizFeedback != null) {
                                            Text(mapQuizFeedback!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }

                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(270.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                ) {
                                    val w = maxWidth
                                    val h = maxHeight
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val outline = Path().apply {
                                            moveTo(size.width * 0.22f, size.height * 0.12f)
                                            lineTo(size.width * 0.78f, size.height * 0.14f)
                                            lineTo(size.width * 0.90f, size.height * 0.28f)
                                            lineTo(size.width * 0.88f, size.height * 0.52f)
                                            lineTo(size.width * 0.68f, size.height * 0.74f)
                                            lineTo(size.width * 0.45f, size.height * 0.84f)
                                            lineTo(size.width * 0.20f, size.height * 0.92f)
                                            lineTo(size.width * 0.12f, size.height * 0.65f)
                                            lineTo(size.width * 0.18f, size.height * 0.34f)
                                            close()
                                        }
                                        drawPath(outline, color = PadhPurplePrimary.copy(alpha = 0.12f))
                                        drawPath(outline, color = PadhPurplePrimary, style = Stroke(width = 5f))
                                        // Stylized Mahanadi line
                                        drawLine(
                                            color = Color(0xFF0284C7),
                                            start = Offset(size.width * 0.16f, size.height * 0.34f),
                                            end = Offset(size.width * 0.85f, size.height * 0.49f),
                                            strokeWidth = 6f
                                        )
                                    }

                                    districts.forEach { d ->
                                        val isSel = d.name == selectedDistrict.name
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .offset(x = w * d.normX - 24.dp, y = h * d.normY - 18.dp)
                                                .clickable {
                                                    selectedDistrict = d
                                                    if (d.name == targetDistrict.name) {
                                                        mapQuizFeedback = "✓ Correct! ${d.name} (${d.riverOrFeature}). +10 XP!"
                                                        mainViewModel.addStudyMinutesAndXp(2, 10)
                                                        mapQuizIndex = (mapQuizIndex + 1) % districts.size
                                                    } else {
                                                        mapQuizFeedback = "You tapped ${d.name}. Try finding ${targetDistrict.zone} Odisha!"
                                                    }
                                                }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocationOn,
                                                contentDescription = d.name,
                                                tint = if (isSel) PadhOrangeAccent else PadhPurplePrimary,
                                                modifier = Modifier.size(if (isSel) 26.dp else 20.dp)
                                            )
                                            Text(
                                                text = d.name.take(7),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }

                                // Selected district fact box
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("${selectedDistrict.name} (${selectedDistrict.zone} Zone)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("Famous: ${selectedDistrict.famousFor}", style = MaterialTheme.typography.bodySmall)
                                        Text("River/Geography: ${selectedDistrict.riverOrFeature}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TestLaunchCard(
    title: String,
    meta: String,
    badge: String,
    tint: Color,
    testTag: String,
    onStart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(shape = CircleShape, color = tint.copy(alpha = 0.14f)) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = tint),
                modifier = Modifier.testTag(testTag)
            ) {
                Text("Start")
            }
        }
    }
}
