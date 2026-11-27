package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.LocalizationHelper
import com.example.data.StudyCatalogData
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.UserProfile
import com.example.ui.components.AnimatedGradientProgressBar
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.PadhAiStatPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.rememberTtsSpeaker
import com.example.ui.theme.MonoStatStyle
import com.example.ui.theme.PadhEmeraldSuccess
import com.example.ui.theme.PadhGoldXp
import com.example.ui.theme.PadhOrangeAccent
import com.example.ui.theme.PadhPurplePrimary
import com.example.ui.theme.PadhStreakFlame
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    mainViewModel: MainViewModel,
    aiViewModel: AiTutorViewModel,
    profile: UserProfile,
    onNavigateToBooks: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToPlanner: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToOdishaMap: () -> Unit,
    onNavigateToEnglish: () -> Unit,
    onNavigateToDoubts: () -> Unit,
    onSignOut: () -> Unit
) {
    val language = AppLanguage.fromCode(profile.selectedLanguage)
    val strings = LocalizationHelper.get(language)
    val offlineMode by mainViewModel.offlineMode.collectAsStateWithLifecycle()
    val timerSec by mainViewModel.studyTimerSeconds.collectAsStateWithLifecycle()
    val timerRunning by mainViewModel.studyTimerRunning.collectAsStateWithLifecycle()
    val plannerTasks by mainViewModel.plannerTasks.collectAsStateWithLifecycle()
    val lastResumeLabel by mainViewModel.lastResumeLabel.collectAsStateWithLifecycle()
    val caDigestState by aiViewModel.caDigestState.collectAsStateWithLifecycle()
    val speaker = rememberTtsSpeaker()

    var caScopeFilter by remember { mutableStateOf("All") }
    var isAudioPlaying by remember { mutableStateOf(false) }

    val airRank = (10_000 - (profile.xp * 2)).coerceIn(12, 9850)
    val dailyProgress = (profile.dailyStudyMinutes.toFloat() / profile.dailyTargetMinutes.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val filteredCa = remember(caScopeFilter) {
        when (caScopeFilter) {
            "National" -> StudyCatalogData.todaysCurrentAffairs.filter { it.scope == "National" }
            "Odisha" -> StudyCatalogData.todaysCurrentAffairs.filter { it.scope == "Odisha" }
            else -> StudyCatalogData.todaysCurrentAffairs
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header + Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.greetingMorning}, ${profile.displayName.substringBefore(" ")}!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Target: ${profile.selectedExams.joinToString(" • ").take(42)} (${profile.targetYear})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { mainViewModel.toggleOfflineMode() },
                        modifier = Modifier.testTag("offline_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (offlineMode) Icons.Filled.CloudOff else Icons.Filled.CloudQueue,
                            contentDescription = "Toggle Offline Mode",
                            tint = if (offlineMode) PadhOrangeAccent else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { mainViewModel.toggleDarkMode(profile.darkMode) },
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (profile.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle Light or Dark Theme",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Streak Fire, XP, All India Rank Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PadhAiStatPill(
                    icon = Icons.Filled.LocalFireDepartment,
                    value = "${profile.streakDays}d",
                    label = "Streak",
                    tint = PadhStreakFlame,
                    modifier = Modifier.weight(1f)
                )
                PadhAiStatPill(
                    icon = Icons.Filled.Bolt,
                    value = "${profile.xp}",
                    label = "XP",
                    tint = PadhGoldXp,
                    modifier = Modifier.weight(1f)
                )
                PadhAiStatPill(
                    icon = Icons.Filled.MilitaryTech,
                    value = "#$airRank",
                    label = "AIR Rank",
                    tint = PadhPurplePrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Language Selector (English / Hindi / Odia / Hinglish)
        item {
            LanguageSelectorRow(
                selected = language,
                onSelect = { mainViewModel.setLanguage(it) }
            )
        }

        // Hero Card: Daily Target Progress + Live Study Timer
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_padhai_hero_banner),
                            contentDescription = "Study Focus Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xD93B1E8A), Color(0x881E1B4B))
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.dailyTarget,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${profile.dailyStudyMinutes} / ${profile.dailyTargetMinutes} min",
                                        style = MonoStatStyle.copy(color = Color(0xFFFFEDD5))
                                    )
                                    Text(
                                        text = "Session: ${formatDurationTimer(timerSec)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                Button(
                                    onClick = { mainViewModel.toggleStudyTimer() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PadhOrangeAccent,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("study_timer_button")
                                ) {
                                    Icon(
                                        imageVector = if (timerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = strings.startTimer
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (timerRunning) strings.pauseTimer else strings.startTimer)
                                }
                            }
                        }
                    }
                    Column(modifier = Modifier.padding(14.dp)) {
                        AnimatedGradientProgressBar(progress = dailyProgress, heightDp = 10)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${(dailyProgress * 100).toInt()}% of daily ${profile.dailyHours}h goal complete",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Continue Learning Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToBooks() }
                    .testTag("continue_learning_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.continueLearning,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lastResumeLabel,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(onClick = onNavigateToBooks) {
                        Text("Resume")
                    }
                }
            }
        }

        // Today's Smart Plan + Habit Checkboxes
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = strings.todaysSmartPlan,
                        subtitle = "Tap checkboxes to earn +15 XP & build your streak",
                        actionLabel = "Full Planner",
                        onActionClick = onNavigateToPlanner
                    )
                    Spacer(Modifier.height(6.dp))
                    HabitCheckRow("Daily Revision (SM-2)", profile.habitRevision) {
                        mainViewModel.toggleHabit("habitRevision", it)
                    }
                    HabitCheckRow("Newspaper (Hindu + Sambad)", profile.habitNewspaper) {
                        mainViewModel.toggleHabit("habitNewspaper", it)
                    }
                    HabitCheckRow("Daily Quiz / Mock Test", profile.habitMock) {
                        mainViewModel.toggleHabit("habitMock", it)
                    }
                    HabitCheckRow("Mains Answer Writing", profile.habitAnswerWriting) {
                        mainViewModel.toggleHabit("habitAnswerWriting", it)
                    }
                    plannerTasks.take(2).forEach { task ->
                        HabitCheckRow("${task.title} (${task.durationMinutes}m)", task.completed) {
                            mainViewModel.togglePlannerTask(task)
                        }
                    }
                }
            }
        }

        // Quick Factory Navigation Grid
        item {
            SectionHeader(
                title = "Exam Prep Factory",
                subtitle = "Flashcards, Pomodoro Planner, War Room & Odisha Map"
            )
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FactoryTile("Flashcards\n(SM-2)", Icons.Filled.Psychology, PadhPurplePrimary, Modifier.weight(1f), onNavigateToFlashcards)
                    FactoryTile("Smart Planner\n& Pomodoro", Icons.Filled.CalendarMonth, PadhOrangeAccent, Modifier.weight(1f), onNavigateToPlanner)
                    FactoryTile("War Room\nLeaderboard", Icons.Filled.EmojiEvents, PadhGoldXp, Modifier.weight(1f), onNavigateToLeaderboard)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FactoryTile("Odisha 30-Dist\nMap Quiz", Icons.Filled.Map, PadhEmeraldSuccess, Modifier.weight(1f), onNavigateToOdishaMap)
                    FactoryTile("English\n& Essay", Icons.Filled.Spellcheck, PadhPurplePrimary, Modifier.weight(1f), onNavigateToEnglish)
                    FactoryTile("Doubt\nCommunity", Icons.Filled.Forum, PadhOrangeAccent, Modifier.weight(1f), onNavigateToDoubts)
                }
            }
        }

        // AI 6 AM Current Affairs Audio + Text Digest
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Current Affairs Digest (6 AM Brief)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "5-min Audio + Text from PIB, The Hindu & Sambad",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { aiViewModel.generateCaDigest(language) },
                            modifier = Modifier.testTag("generate_ca_digest_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = "Generate Digest", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Brief Me")
                        }
                    }

                    AnimatedVisibility(visible = caDigestState !is AsyncUiState.Idle) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            when (val state = caDigestState) {
                                is AsyncUiState.Loading -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Compiling PIB, The Hindu & Sambad 6 AM digest...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                is AsyncUiState.Success -> {
                                    Text(state.data, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AssistChip(
                                            onClick = {
                                                if (isAudioPlaying) {
                                                    speaker.stop()
                                                    isAudioPlaying = false
                                                } else {
                                                    speaker.speak(state.data, language)
                                                    isAudioPlaying = true
                                                }
                                            },
                                            label = { Text(if (isAudioPlaying) "Stop Audio" else "Listen 5-Min Audio") },
                                            leadingIcon = {
                                                Icon(
                                                    if (isAudioPlaying) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                                    contentDescription = "Audio Digest"
                                                )
                                            }
                                        )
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
            }
        }

        // Today's Current Affairs (5 National + 5 Odisha)
        item {
            SectionHeader(
                title = strings.currentAffairsTitle,
                subtitle = "PIB • The Hindu • Indian Express • Sambad • Samaja"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All" to "All (10)", "National" to "${strings.nationalLabel} (5)", "Odisha" to "${strings.odishaLabel} (5)").forEach { (key, label) ->
                    FilterChip(
                        selected = caScopeFilter == key,
                        onClick = { caScopeFilter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        items(filteredCa, key = { it.id }) { item ->
            val summary = when (language) {
                AppLanguage.HI -> item.summaryHi
                AppLanguage.OR -> item.summaryOr
                else -> item.summaryEn
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (item.scope == "Odisha") PadhOrangeAccent.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${item.scope} • ${item.source}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (item.scope == "Odisha") PadhOrangeAccent else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                mainViewModel.toggleBookmark(
                                    bookmarkId = item.id,
                                    itemType = "CA",
                                    title = item.title,
                                    subtitle = "${item.scope} • ${item.source}",
                                    noteText = summary,
                                    offlineSaved = true
                                )
                            }
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save Current Affairs")
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.examTags.joinToString("  •  "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitCheckRow(title: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onToggle(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onToggle)
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FactoryTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .height(92.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                lineHeight = MaterialTheme.typography.labelMedium.lineHeight
            )
        }
    }
}
