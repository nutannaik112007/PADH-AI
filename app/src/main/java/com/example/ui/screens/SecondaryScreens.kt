package com.example.ui.screens

import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.provider.CalendarContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyCatalogData
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.UserProfile
import com.example.ui.components.AnimatedGradientProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.loadBitmapFromUri
import com.example.ui.theme.MonoStatStyle
import com.example.ui.theme.PadhEmeraldSuccess
import com.example.ui.theme.PadhGoldXp
import com.example.ui.theme.PadhOrangeAccent
import com.example.ui.theme.PadhPurplePrimary
import com.example.ui.theme.PadhStreakFlame
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun FlashcardsScreen(
    mainViewModel: MainViewModel,
    aiViewModel: AiTutorViewModel,
    profile: UserProfile,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val language = AppLanguage.fromCode(profile.selectedLanguage)
    val flashcards by mainViewModel.flashcards.collectAsStateWithLifecycle()
    val photoCardsState by aiViewModel.photoFlashcardsState.collectAsStateWithLifecycle()

    var selectedDeck by remember { mutableStateOf("All") }
    var cardIndex by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var reviewedToday by remember { mutableIntStateOf(4) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val decks = remember(flashcards) {
        listOf("All") + flashcards.map { it.deckName }.distinct()
    }
    val activeCards = remember(flashcards, selectedDeck) {
        if (selectedDeck == "All") flashcards else flashcards.filter { it.deckName == selectedDeck }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = loadBitmapFromUri(context, uri)
            if (bmp != null) {
                aiViewModel.generateFlashcardsFromPhoto(
                    bmp,
                    if (selectedDeck == "All") "NCERT AI Deck" else selectedDeck,
                    language
                )
            }
        }
    }

    LaunchedEffect(photoCardsState) {
        if (photoCardsState is AsyncUiState.Success) {
            mainViewModel.saveAiGeneratedFlashcards((photoCardsState as AsyncUiState.Success).data)
            aiViewModel.resetPhotoFlashcardsState()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("SM-2 Flashcards (Anki Style)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Daily Goal: $reviewedToday / 20 Cards Reviewed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("add_flashcard_button")) {
                    Icon(Icons.Filled.Add, contentDescription = "Create Flashcard")
                }
            }
            AnimatedGradientProgressBar(progress = (reviewedToday / 20f).coerceIn(0f, 1f), heightDp = 8)
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                decks.forEach { deck ->
                    FilterChip(
                        selected = selectedDeck == deck,
                        onClick = { selectedDeck = deck; cardIndex = 0; flipped = false },
                        label = { Text(deck) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            FilledTonalButton(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth().testTag("ai_cards_from_photo_button")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "NCERT Photo")
                Spacer(Modifier.width(6.dp))
                Text("AI Make Flashcards from NCERT Page Photo")
            }
            if (photoCardsState is AsyncUiState.Loading) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Extracting high-yield Anki cards from image...", style = MaterialTheme.typography.bodySmall)
                }
            } else if (photoCardsState is AsyncUiState.Error) {
                Text((photoCardsState as AsyncUiState.Error).message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        if (activeCards.isNotEmpty()) {
            val card = activeCards[cardIndex % activeCards.size]
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clickable { flipped = !flipped }
                        .testTag("flashcard_flip_surface")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(card.deckName, style = MaterialTheme.typography.labelMedium, color = PadhOrangeAccent)
                            Text("Rep: ${card.repetitions} • Int: ${card.intervalDays}d", style = MaterialTheme.typography.labelSmall)
                        }
                        Text(
                            text = if (flipped) card.back else card.front,
                            style = if (flipped) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
                            fontWeight = if (flipped) FontWeight.Normal else FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (flipped) "Rate recall below (SM-2)" else "Hint: ${card.hint.ifBlank { "Tap card to reveal answer" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple("Again", 0, Color(0xFFEF4444)),
                        Triple("Hard", 3, PadhOrangeAccent),
                        Triple("Good", 4, PadhPurplePrimary),
                        Triple("Easy", 5, PadhEmeraldSuccess)
                    ).forEach { (label, quality, color) ->
                        Button(
                            onClick = {
                                mainViewModel.reviewFlashcardSm2(card, quality)
                                reviewedToday++
                                flipped = false
                                cardIndex = (cardIndex + 1) % activeCards.size
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var deck by remember { mutableStateOf("Polity Articles") }
        var front by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }
        var hint by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Custom Flashcard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = deck, onValueChange = { deck = it }, label = { Text("Deck") })
                    OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Front (Question)") })
                    OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Back (Answer)") })
                    OutlinedTextField(value = hint, onValueChange = { hint = it }, label = { Text("Memory Hint") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    mainViewModel.createFlashcard(deck, front, back, hint)
                    showCreateDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SmartPlannerScreen(
    mainViewModel: MainViewModel,
    profile: UserProfile,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val tasks by mainViewModel.plannerTasks.collectAsStateWithLifecycle()
    val pomoSeconds by mainViewModel.pomodoroSeconds.collectAsStateWithLifecycle()
    val pomoIsBreak by mainViewModel.pomodoroIsBreak.collectAsStateWithLifecycle()
    val pomoRunning by mainViewModel.pomodoroRunning.collectAsStateWithLifecycle()

    var targetYear by remember(profile.targetYear) { mutableIntStateOf(profile.targetYear) }
    var dailyHours by remember(profile.dailyHours) { mutableFloatStateOf(profile.dailyHours.toFloat()) }
    var newTaskTitle by remember { mutableStateOf("") }
    var lofiActive by remember { mutableStateOf(false) }

    // Gentle synthesized ambient Lo-fi focus harmonic pad using AudioTrack
    LaunchedEffect(lofiActive) {
        if (lofiActive) {
            withContext(Dispatchers.Default) {
                val sampleRate = 22050
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(2048)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                try {
                    track.play()
                    val buf = ShortArray(1024)
                    var phase = 0L
                    while (isActive && lofiActive) {
                        for (i in buf.indices) {
                            val t = (phase + i).toDouble() / sampleRate
                            // Soft warm Fmaj7 ambient chord at very gentle volume
                            val wave = (sin(2 * PI * 174.61 * t) + 0.6 * sin(2 * PI * 220.0 * t) + 0.5 * sin(2 * PI * 261.63 * t)) * 0.25
                            buf[i] = (wave * 3200).toInt().toShort()
                        }
                        phase += buf.size
                        track.write(buf, 0, buf.size)
                    }
                } catch (_: Exception) {
                } finally {
                    try {
                        track.stop()
                        track.release()
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { lofiActive = false }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Smart Planner & Pomodoro", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        // Pomodoro 50/10 Focus Mode Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(PadhPurplePrimary.copy(alpha = 0.14f), PadhOrangeAccent.copy(alpha = 0.14f))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (pomoIsBreak) "LO-FI BREAK (10 MIN)" else "DEEP STUDY FOCUS (50 MIN)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (pomoIsBreak) PadhEmeraldSuccess else PadhOrangeAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = formatDurationTimer(pomoSeconds),
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoStatStyle.fontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { mainViewModel.togglePomodoro() }) {
                                Icon(if (pomoRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Toggle Pomodoro")
                                Spacer(Modifier.width(4.dp))
                                Text(if (pomoRunning) "Pause" else "Start 50m")
                            }
                            OutlinedButton(onClick = { mainViewModel.resetPomodoro() }) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Reset")
                            }
                            FilterChip(
                                selected = lofiActive,
                                onClick = { lofiActive = !lofiActive },
                                label = { Text(if (lofiActive) "Lo-fi On" else "Lo-fi") },
                                leadingIcon = { Icon(Icons.Filled.MusicNote, contentDescription = "Lo-fi Focus Tone", modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            }
        }

        // Target Year & Hours Auto-Timetable Generator
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Auto Timetable Generator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2026, 2027).forEach { yr ->
                            FilterChip(selected = targetYear == yr, onClick = { targetYear = yr }, label = { Text("Target $yr") })
                        }
                    }
                    Text("Daily Study Hours: ${dailyHours.toInt()} hrs/day", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = dailyHours,
                        onValueChange = { dailyHours = it },
                        valueRange = 2f..12f,
                        steps = 9
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { mainViewModel.regenerateSmartPlan(targetYear, dailyHours.toInt()) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = "Generate Plan", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Generate Plan")
                        }
                        OutlinedButton(
                            onClick = {
                                val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                    data = CalendarContract.Events.CONTENT_URI
                                    putExtra(CalendarContract.Events.TITLE, "PadhAI UPSC/OPSC Study Block ($targetYear)")
                                    putExtra(CalendarContract.Events.DESCRIPTION, "Prelims + Mains + SM-2 Revision (${dailyHours.toInt()}h plan)")
                                }
                                context.startActivity(calIntent)
                            }
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = "Sync Google Calendar", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Google Cal")
                        }
                    }
                }
            }
        }

        // Add Custom Task + Today's Timetable
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text("Add study block...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    mainViewModel.addCustomPlannerTask(newTaskTitle, "Revision", 45)
                    newTaskTitle = ""
                }) { Text("Add") }
            }
        }

        items(tasks, key = { it.id }) { task ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().clickable { mainViewModel.togglePlannerTask(task) }
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = task.completed, onCheckedChange = { mainViewModel.togglePlannerTask(task) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("${task.category} • ${task.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = PadhOrangeAccent)
                    }
                }
            }
        }
    }
}

@Composable
fun WarRoomLeaderboardScreen(
    mainViewModel: MainViewModel,
    profile: UserProfile,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val liveEntries by mainViewModel.leaderboard.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("War Room Leaderboard", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Weekly Battle • XP • Streaks • Badges", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // User Badges Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Your Earned Badges (${profile.badges.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        profile.badges.forEach { badge ->
                            Surface(shape = CircleShape, color = PadhGoldXp.copy(alpha = 0.2f)) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = badge, tint = PadhGoldXp, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(badge.replace("_", " "), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader("All India Weekly Battle Standings")
        }

        if (liveEntries.isEmpty()) {
            items(StudyCatalogData.seededLeaderboardFallback) { (name, exam, xp) ->
                LeaderboardRowCard(rank = StudyCatalogData.seededLeaderboardFallback.indexOf(Triple(name, exam, xp)) + 1, name = name, exam = exam, xp = xp, streak = 12, isSelf = false)
            }
        } else {
            items(liveEntries.indices.toList(), key = { liveEntries[it].id }) { idx ->
                val e = liveEntries[idx]
                LeaderboardRowCard(
                    rank = idx + 1,
                    name = e.displayName,
                    exam = e.targetExam,
                    xp = e.xp,
                    streak = e.streakDays,
                    isSelf = e.userId == profile.userId
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    rank: Int,
    name: String,
    exam: String,
    xp: Int,
    streak: Int,
    isSelf: Boolean
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelf) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = if (rank <= 3) PadhOrangeAccent else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("#$rank", style = MaterialTheme.typography.labelMedium, color = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(if (isSelf) "$name (You)" else name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(exam.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Streak", tint = PadhStreakFlame, modifier = Modifier.size(16.dp))
                    Text("${streak}d", style = MaterialTheme.typography.labelSmall)
                }
                Text("$xp XP", style = MonoStatStyle.copy(color = MaterialTheme.colorScheme.primary))
            }
        }
    }
}
