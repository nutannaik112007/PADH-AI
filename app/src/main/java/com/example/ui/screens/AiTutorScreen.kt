package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.TutorMode
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.UserProfile
import com.example.ui.components.SectionHeader
import com.example.ui.components.loadBitmapFromUri
import com.example.ui.components.rememberTtsSpeaker
import com.example.ui.theme.PadhEmeraldSuccess
import com.example.ui.theme.PadhOrangeAccent
import com.example.ui.theme.PadhPurplePrimary
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.MainViewModel

@Composable
fun AiTutorScreen(
    mainViewModel: MainViewModel,
    aiViewModel: AiTutorViewModel,
    profile: UserProfile,
    initialSubTab: Int = 0
) {
    val context = LocalContext.current
    val language = AppLanguage.fromCode(profile.selectedLanguage)
    val speaker = rememberTtsSpeaker()

    val chatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val chatStreamState by aiViewModel.chatStreamState.collectAsStateWithLifecycle()
    val answerEvalState by aiViewModel.answerEvalState.collectAsStateWithLifecycle()
    val interviewHistory by aiViewModel.interviewHistory.collectAsStateWithLifecycle()
    val interviewQNum by aiViewModel.interviewQuestionNum.collectAsStateWithLifecycle()
    val interviewState by aiViewModel.interviewState.collectAsStateWithLifecycle()
    val doubts by mainViewModel.doubts.collectAsStateWithLifecycle()
    val communityPostState by aiViewModel.communityPostState.collectAsStateWithLifecycle()

    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }

    // Tutor Chat State
    var chatInput by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(TutorMode.STANDARD) }
    var chatAttachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Answer Checker State
    var mainsQuestion by remember { mutableStateOf("Discuss the significance of the 1817 Paika Rebellion in India's anti-colonial resistance. (15 Marks)") }
    var mainsAnswerText by remember { mutableStateOf("") }
    var answerAttachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Interview Simulator State
    var interviewExam by remember { mutableStateOf("UPSC CSE") }
    var interviewAnswerInput by remember { mutableStateOf("") }

    // Doubt Community State
    var doubtInput by remember { mutableStateOf("") }
    var doubtExamTag by remember { mutableStateOf("UPSC_CSE") }

    val chatPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            chatAttachedBitmap = loadBitmapFromUri(context, uri)
        }
    }

    val answerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            answerAttachedBitmap = loadBitmapFromUri(context, uri)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            listOf("PadhAI Chat", "Answer Check", "Interview", "Doubts").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1) }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header & Mode Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_tutor_avatar),
                            contentDescription = "PadhAI Tutor Avatar",
                            modifier = Modifier.size(38.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PadhAI Tutor (${language.nativeLabel})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Ask in Hindi, Odia, English or Hinglish • Upload Photo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TutorMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { selectedMode = mode },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(chatMessages, key = { it.id }) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (msg.isUser) PadhPurplePrimary else MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth(0.88f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        if (msg.modeLabel.isNotBlank() && !msg.isUser) {
                                            Text(msg.modeLabel, style = MaterialTheme.typography.labelSmall, color = PadhOrangeAccent, fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        when (val st = chatStreamState) {
                            is AsyncUiState.Loading -> {
                                item {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("PadhAI is thinking...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            is AsyncUiState.Streaming -> {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth(0.9f)
                                    ) {
                                        Text(st.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            }
                            is AsyncUiState.Error -> {
                                item {
                                    Text(st.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            else -> {}
                        }
                    }

                    // Attached Image Preview + Input Bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 84.dp)
                    ) {
                        if (chatAttachedBitmap != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
                                Image(
                                    bitmap = chatAttachedBitmap!!.asImageBitmap(),
                                    contentDescription = "Attached Study Photo",
                                    modifier = Modifier.size(54.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Image attached", style = MaterialTheme.typography.labelMedium)
                                IconButton(onClick = { chatAttachedBitmap = null }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove Image")
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    chatPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.testTag("chat_upload_photo_button")
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Upload Photo", tint = MaterialTheme.colorScheme.primary)
                            }
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                placeholder = { Text("Ask UPSC/Odisha doubt...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("tutor_chat_input")
                            )
                            Spacer(Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    val q = chatInput
                                    val img = chatAttachedBitmap
                                    chatInput = ""
                                    chatAttachedBitmap = null
                                    aiViewModel.askTutor(q, language, selectedMode, img)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(PadhOrangeAccent, CircleShape)
                                    .testTag("tutor_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Question", tint = Color.White)
                            }
                        }
                    }
                }
            }

            1 -> {
                // Mains Answer Writing Checker (Photo or Text -> Marks out of 15 + Structure + Grammar)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader("Mains Answer Writing Checker", "AI grades Marks / 15 + Structure + Grammar")
                        OutlinedTextField(
                            value = mainsQuestion,
                            onValueChange = { mainsQuestion = it },
                            label = { Text("Mains Question (15 Marks)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = mainsAnswerText,
                            onValueChange = { mainsAnswerText = it },
                            label = { Text("Type your answer (or upload photo below)") },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    answerPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.testTag("upload_answer_photo_button")
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Upload Answer Photo")
                                Spacer(Modifier.width(6.dp))
                                Text(if (answerAttachedBitmap != null) "Photo Ready ✓" else "Upload Answer Photo")
                            }
                            Button(
                                onClick = {
                                    aiViewModel.evaluateMainsAnswer(mainsQuestion, mainsAnswerText, answerAttachedBitmap, language)
                                },
                                modifier = Modifier.weight(1f).testTag("check_answer_button")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = "Check Answer")
                                Spacer(Modifier.width(4.dp))
                                Text("Grade /15")
                            }
                        }
                    }
                    if (answerAttachedBitmap != null) {
                        item {
                            Image(
                                bitmap = answerAttachedBitmap!!.asImageBitmap(),
                                contentDescription = "Uploaded Answer Sheet",
                                modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    item {
                        when (val st = answerEvalState) {
                            is AsyncUiState.Loading -> CircularProgressIndicator()
                            is AsyncUiState.Success -> {
                                val res = st.data
                                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Score: ${res.marksOutOf15} / 15", style = MaterialTheme.typography.headlineSmall, color = PadhEmeraldSuccess, fontWeight = FontWeight.Bold)
                                        Text("Structure: ${res.structureFeedback}", style = MaterialTheme.typography.bodyMedium)
                                        Text("Grammar & Clarity: ${res.grammarFeedback}", style = MaterialTheme.typography.bodyMedium)
                                        Text("Strengths:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        res.contentStrengths.forEach { Text("✓ $it", style = MaterialTheme.typography.bodySmall) }
                                        Text("Topper Improvements:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PadhOrangeAccent)
                                        res.improvements.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                    }
                                }
                            }
                            is AsyncUiState.Error -> Text(st.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            else -> {}
                        }
                    }
                }
            }

            2 -> {
                // Interview Simulator (UPSC / OPSC Board Member • 10 Questions + Voice TTS)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader("UPSC / OPSC Interview Simulator", "10-Question Personality Test with AI Board & Voice Readout")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("UPSC CSE", "OPSC OAS").forEach { ex ->
                                FilterChip(selected = interviewExam == ex, onClick = { interviewExam = ex }, label = { Text(ex) })
                            }
                            Spacer(Modifier.weight(1f))
                            Button(
                                onClick = { aiViewModel.startInterview(interviewExam, language) },
                                colors = ButtonDefaults.buttonColors(containerColor = PadhOrangeAccent),
                                modifier = Modifier.testTag("start_interview_button")
                            ) {
                                Icon(Icons.Filled.RecordVoiceOver, contentDescription = "Start Interview")
                                Spacer(Modifier.width(4.dp))
                                Text(if (interviewQNum == 0) "Start Board" else "Restart")
                            }
                        }
                        if (interviewQNum > 0) {
                            Text("Board Progress: Question ${interviewQNum.coerceAtMost(10)} / 10", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    items(interviewHistory) { (role, text) ->
                        val isBoard = role == "Board"
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isBoard) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isBoard) "Board Chairperson" else "Candidate (You)", style = MaterialTheme.typography.labelMedium, color = if (isBoard) PadhOrangeAccent else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    if (isBoard) {
                                        IconButton(onClick = { speaker.speak(text, language) }) {
                                            Icon(Icons.Filled.VolumeUp, contentDescription = "Speak Board Question")
                                        }
                                    }
                                }
                                Text(text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (interviewState is AsyncUiState.Loading) {
                        item { CircularProgressIndicator() }
                    } else if (interviewState is AsyncUiState.Error) {
                        item { Text((interviewState as AsyncUiState.Error).message, color = MaterialTheme.colorScheme.error) }
                    }

                    if (interviewQNum in 1..10) {
                        item {
                            OutlinedTextField(
                                value = interviewAnswerInput,
                                onValueChange = { interviewAnswerInput = it },
                                label = { Text("Your spoken/written response to the Board") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    val ans = interviewAnswerInput
                                    interviewAnswerInput = ""
                                    aiViewModel.submitInterviewAnswer(interviewExam, ans, language)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Mic, contentDescription = "Submit Answer")
                                Spacer(Modifier.width(6.dp))
                                Text("Submit Response to Board")
                            }
                        }
                    }
                }
            }

            else -> {
                // Doubt Community (Ask Doubt -> AI Instant Answer + Peer Upvotes)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader("Doubt Community", "Ask a doubt • PadhAI answers instantly & peers upvote")
                        OutlinedTextField(
                            value = doubtInput,
                            onValueChange = { doubtInput = it },
                            label = { Text("Post a UPSC / OPSC / SSC doubt...") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("UPSC_CSE", "OPSC_OAS", "SSC_CGL").forEach { tag ->
                                FilterChip(selected = doubtExamTag == tag, onClick = { doubtExamTag = tag }, label = { Text(tag.replace("_", " ")) })
                            }
                        }
                        Button(
                            onClick = {
                                val q = doubtInput
                                doubtInput = ""
                                aiViewModel.askCommunityDoubtWithAi(profile.displayName, doubtExamTag, q, language)
                            },
                            modifier = Modifier.fillMaxWidth().testTag("post_community_doubt_button")
                        ) {
                            Text("Post Doubt & Get AI Answer")
                        }
                        if (communityPostState is AsyncUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else if (communityPostState is AsyncUiState.Error) {
                            Text((communityPostState as AsyncUiState.Error).message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (doubts.isEmpty()) {
                        item {
                            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Text(
                                    "No community doubts yet — post the first question above and PadhAI will generate a topper-grade answer!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(doubts, key = { it.id }) { doubt ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("${doubt.authorName} • ${doubt.examTag.replace("_", " ")}", style = MaterialTheme.typography.labelSmall, color = PadhOrangeAccent)
                                        AssistChip(
                                            onClick = { mainViewModel.upvoteDoubt(doubt) },
                                            label = { Text("${doubt.upvotes}") },
                                            leadingIcon = { Icon(Icons.Filled.ThumbUp, contentDescription = "Upvote", modifier = Modifier.size(14.dp)) }
                                        )
                                    }
                                    Text(doubt.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (doubt.aiAnswer.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                                            Text("PadhAI Verified: ${doubt.aiAnswer}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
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
}
