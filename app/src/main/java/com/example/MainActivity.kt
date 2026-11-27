package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FirestoreRepository
import com.example.data.GeminiAiRepository
import com.example.data.LocalizationHelper
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.UserProfile
import com.example.ui.components.FloatingPadhAiFab
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BooksAndLearningScreen
import com.example.ui.screens.ExamsHubScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SmartPlannerScreen
import com.example.ui.screens.TestsAndPracticeScreen
import com.example.ui.screens.WarRoomLeaderboardScreen
import com.example.ui.theme.PadhAITheme
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class PadhAiDestination(val routeKey: String, val icon: ImageVector) {
    HOME("home", Icons.Filled.Home),
    EXAMS("exams", Icons.Filled.School),
    BOOKS("books", Icons.Filled.MenuBook),
    TESTS("tests", Icons.Filled.Quiz),
    AI_TUTOR("ai_tutor", Icons.Filled.AutoAwesome),
    FLASHCARDS("flashcards", Icons.Filled.MenuBook),
    PLANNER("planner", Icons.Filled.School),
    LEADERBOARD("leaderboard", Icons.Filled.Quiz)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            PadhAiAppRoot()
        }
    }
}

@Composable
fun PadhAiAppRoot() {
    val authUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )

    val user = authUser
    if (user == null) {
        PadhAITheme {
            AuthScreen(onAuthSuccess = { })
        }
        return
    }

    key(user.uid) {
        val context = LocalContext.current
        val appContext = context.applicationContext
        val scope = rememberCoroutineScope()
        val credentialManager = remember(context) { CredentialManager.create(context) }

        val repository = remember(user.uid) { FirestoreRepository(appContext) }
        val aiRepository = remember { GeminiAiRepository() }

        val mainViewModel: MainViewModel = viewModel(
            key = "main_${user.uid}",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(
                        repository = repository,
                        currentUserId = user.uid,
                        initialDisplayName = user.displayName
                    ) as T
                }
            }
        )

        val aiViewModel: AiTutorViewModel = viewModel(
            key = "ai_${user.uid}",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AiTutorViewModel(
                        aiRepository = aiRepository,
                        firestoreRepository = repository
                    ) as T
                }
            }
        )

        val profileState by mainViewModel.userProfileState.collectAsStateWithLifecycle()
        val actionMessage by mainViewModel.actionMessage.collectAsStateWithLifecycle()
        val darkTheme = (profileState as? AsyncUiState.Success)?.data?.darkMode ?: false

        PadhAITheme(darkTheme = darkTheme) {
            when (val state = profileState) {
                is AsyncUiState.Loading, AsyncUiState.Idle, is AsyncUiState.Streaming -> {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Syncing PadhAI UPSC & OPSC workspace...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is AsyncUiState.Error -> {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Could not load your study profile",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = {
                                    signOutUser(credentialManager, scope)
                                }) {
                                    Text("Switch Account")
                                }
                                OutlinedButton(onClick = {
                                    mainViewModel.postMessage("Retrying profile sync...")
                                }) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }

                is AsyncUiState.Success -> {
                    PadhAiSignedInShell(
                        mainViewModel = mainViewModel,
                        aiViewModel = aiViewModel,
                        profile = state.data,
                        actionMessage = actionMessage,
                        onClearMessage = { mainViewModel.clearMessage() },
                        onSignOut = { signOutUser(credentialManager, scope) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PadhAiSignedInShell(
    mainViewModel: MainViewModel,
    aiViewModel: AiTutorViewModel,
    profile: UserProfile,
    actionMessage: String?,
    onClearMessage: () -> Unit,
    onSignOut: () -> Unit
) {
    val language = AppLanguage.fromCode(profile.selectedLanguage)
    val strings = LocalizationHelper.get(language)

    var destination by rememberSaveable { mutableStateOf(PadhAiDestination.HOME) }
    var booksInitialSubTab by rememberSaveable { mutableIntStateOf(0) }
    var testsInitialSubTab by rememberSaveable { mutableIntStateOf(0) }
    var aiInitialSubTab by rememberSaveable { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        if (!actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionMessage)
            onClearMessage()
        }
    }

    val primaryTabs = remember(strings) {
        listOf(
            PadhAiDestination.HOME to strings.navHome,
            PadhAiDestination.EXAMS to strings.navExams,
            PadhAiDestination.BOOKS to strings.navBooks,
            PadhAiDestination.TESTS to strings.navTests,
            PadhAiDestination.AI_TUTOR to strings.navAiTutor
        )
    }

    val activeBottomTab = when (destination) {
        PadhAiDestination.FLASHCARDS,
        PadhAiDestination.PLANNER,
        PadhAiDestination.LEADERBOARD -> PadhAiDestination.HOME
        else -> destination
    }

    BackHandler(
        enabled = destination in listOf(
            PadhAiDestination.EXAMS,
            PadhAiDestination.BOOKS,
            PadhAiDestination.TESTS,
            PadhAiDestination.AI_TUTOR
        )
    ) {
        destination = PadhAiDestination.HOME
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (destination != PadhAiDestination.AI_TUTOR) {
                    FloatingPadhAiFab(
                        label = strings.askPadhAi,
                        onClick = {
                            aiInitialSubTab = 0
                            destination = PadhAiDestination.AI_TUTOR
                        }
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        primaryTabs.forEach { (dest, label) ->
                            NavigationBarItem(
                                selected = activeBottomTab == dest,
                                onClick = {
                                    when (dest) {
                                        PadhAiDestination.BOOKS -> booksInitialSubTab = 0
                                        PadhAiDestination.TESTS -> testsInitialSubTab = 0
                                        PadhAiDestination.AI_TUTOR -> aiInitialSubTab = 0
                                        else -> {}
                                    }
                                    destination = dest
                                },
                                icon = { Icon(dest.icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.routeKey}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        Spacer(Modifier.height(12.dp))
                        primaryTabs.forEach { (dest, label) ->
                            NavigationRailItem(
                                selected = activeBottomTab == dest,
                                onClick = {
                                    when (dest) {
                                        PadhAiDestination.BOOKS -> booksInitialSubTab = 0
                                        PadhAiDestination.TESTS -> testsInitialSubTab = 0
                                        PadhAiDestination.AI_TUTOR -> aiInitialSubTab = 0
                                        else -> {}
                                    }
                                    destination = dest
                                },
                                icon = { Icon(dest.icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.routeKey}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        when (destination) {
                            PadhAiDestination.HOME -> HomeScreen(
                                mainViewModel = mainViewModel,
                                aiViewModel = aiViewModel,
                                profile = profile,
                                onNavigateToBooks = {
                                    booksInitialSubTab = 0
                                    destination = PadhAiDestination.BOOKS
                                },
                                onNavigateToFlashcards = { destination = PadhAiDestination.FLASHCARDS },
                                onNavigateToPlanner = { destination = PadhAiDestination.PLANNER },
                                onNavigateToLeaderboard = { destination = PadhAiDestination.LEADERBOARD },
                                onNavigateToOdishaMap = {
                                    testsInitialSubTab = 2
                                    destination = PadhAiDestination.TESTS
                                },
                                onNavigateToEnglish = {
                                    booksInitialSubTab = 2
                                    destination = PadhAiDestination.BOOKS
                                },
                                onNavigateToDoubts = {
                                    aiInitialSubTab = 3
                                    destination = PadhAiDestination.AI_TUTOR
                                },
                                onSignOut = onSignOut
                            )

                            PadhAiDestination.EXAMS -> ExamsHubScreen(
                                mainViewModel = mainViewModel,
                                profile = profile
                            )

                            PadhAiDestination.BOOKS -> BooksAndLearningScreen(
                                mainViewModel = mainViewModel,
                                aiViewModel = aiViewModel,
                                profile = profile,
                                initialSubTab = booksInitialSubTab
                            )

                            PadhAiDestination.TESTS -> TestsAndPracticeScreen(
                                mainViewModel = mainViewModel,
                                aiViewModel = aiViewModel,
                                profile = profile,
                                initialSubTab = testsInitialSubTab
                            )

                            PadhAiDestination.AI_TUTOR -> AiTutorScreen(
                                mainViewModel = mainViewModel,
                                aiViewModel = aiViewModel,
                                profile = profile,
                                initialSubTab = aiInitialSubTab
                            )

                            PadhAiDestination.FLASHCARDS -> FlashcardsScreen(
                                mainViewModel = mainViewModel,
                                aiViewModel = aiViewModel,
                                profile = profile,
                                onBack = { destination = PadhAiDestination.HOME }
                            )

                            PadhAiDestination.PLANNER -> SmartPlannerScreen(
                                mainViewModel = mainViewModel,
                                profile = profile,
                                onBack = { destination = PadhAiDestination.HOME }
                            )

                            PadhAiDestination.LEADERBOARD -> WarRoomLeaderboardScreen(
                                mainViewModel = mainViewModel,
                                profile = profile,
                                onBack = { destination = PadhAiDestination.HOME }
                            )
                        }
                    }
                }
            }
        }
    }
}
