package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExamCatalogData
import com.example.data.FirestoreRepository
import com.example.data.StudyCatalogData
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.CommunityDoubt
import com.example.model.FlashcardItem
import com.example.model.LeaderboardEntry
import com.example.model.PlannerTask
import com.example.model.QuizQuestion
import com.example.model.StudyBookmark
import com.example.model.SyllabusProgress
import com.example.model.SyllabusStatus
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val TAG = "MainViewModel"
private const val STOP_TIMEOUT_MS = 5000L

class MainViewModel(
    private val repository: FirestoreRepository,
    val currentUserId: String,
    private val initialDisplayName: String?
) : ViewModel() {

    private fun <T> Flow<T>.toSafeStateFlow(initial: T, label: String): StateFlow<T> =
        this.catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Stream warning [$label]", fsErr ?: error)
            emit(initial)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = initial
        )

    val userProfileState: StateFlow<AsyncUiState<UserProfile>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, AsyncUiState<UserProfile>> { profile ->
                if (profile != null) AsyncUiState.Success(profile)
                else AsyncUiState.Loading
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing user profile", root)
                emit(AsyncUiState.Error(root.message ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = AsyncUiState.Loading
            )

    val syllabusProgress: StateFlow<List<SyllabusProgress>> =
        repository.observeSyllabusProgress(currentUserId)
            .toSafeStateFlow(emptyList(), "syllabus")

    val flashcards: StateFlow<List<FlashcardItem>> =
        repository.observeFlashcards(currentUserId)
            .toSafeStateFlow(emptyList(), "flashcards")

    val testAttempts: StateFlow<List<TestAttempt>> =
        repository.observeTestAttempts(currentUserId)
            .toSafeStateFlow(emptyList(), "testAttempts")

    val bookmarks: StateFlow<List<StudyBookmark>> =
        repository.observeBookmarks(currentUserId)
            .toSafeStateFlow(emptyList(), "bookmarks")

    val plannerTasks: StateFlow<List<PlannerTask>> =
        repository.observePlannerTasks(currentUserId)
            .toSafeStateFlow(emptyList(), "plannerTasks")

    val leaderboard: StateFlow<List<LeaderboardEntry>> =
        repository.observeLeaderboard()
            .toSafeStateFlow(emptyList(), "leaderboard")

    val doubts: StateFlow<List<CommunityDoubt>> =
        repository.observeDoubts()
            .toSafeStateFlow(emptyList(), "doubts")

    private val _offlineMode = MutableStateFlow(false)
    val offlineMode: StateFlow<Boolean> = _offlineMode.asStateFlow()

    private val _studyTimerSeconds = MutableStateFlow(0)
    val studyTimerSeconds: StateFlow<Int> = _studyTimerSeconds.asStateFlow()

    private val _studyTimerRunning = MutableStateFlow(false)
    val studyTimerRunning: StateFlow<Boolean> = _studyTimerRunning.asStateFlow()

    private val _pomodoroSeconds = MutableStateFlow(50 * 60)
    val pomodoroSeconds: StateFlow<Int> = _pomodoroSeconds.asStateFlow()

    private val _pomodoroIsBreak = MutableStateFlow(false)
    val pomodoroIsBreak: StateFlow<Boolean> = _pomodoroIsBreak.asStateFlow()

    private val _pomodoroRunning = MutableStateFlow(false)
    val pomodoroRunning: StateFlow<Boolean> = _pomodoroRunning.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _lastResumeLabel = MutableStateFlow("Class 11 Polity • Fundamental Rights")
    val lastResumeLabel: StateFlow<String> = _lastResumeLabel.asStateFlow()

    private var studyJob: Job? = null
    private var pomodoroJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName)
                .onFailure { e ->
                    Log.e(TAG, "Failed to ensure profile", e)
                    _actionMessage.value = e.localizedMessage ?: "Profile sync error"
                }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun postMessage(msg: String) {
        _actionMessage.value = msg
    }

    fun setLastResumeLabel(label: String) {
        _lastResumeLabel.value = label
    }

    fun toggleOfflineMode() {
        _offlineMode.value = !_offlineMode.value
        _actionMessage.value = if (_offlineMode.value) {
            "Offline Mode ON • Using saved NCERTs, Notes & Tests"
        } else {
            "Online Mode • Live Cloud Sync & AI Active"
        }
    }

    fun toggleStudyTimer() {
        if (_studyTimerRunning.value) {
            _studyTimerRunning.value = false
            studyJob?.cancel()
            val mins = (_studyTimerSeconds.value / 60).coerceAtLeast(1)
            addStudyMinutesAndXp(mins, mins * 2)
        } else {
            _studyTimerRunning.value = true
            studyJob?.cancel()
            studyJob = viewModelScope.launch {
                while (_studyTimerRunning.value) {
                    delay(1000L)
                    _studyTimerSeconds.value += 1
                }
            }
        }
    }

    fun togglePomodoro() {
        if (_pomodoroRunning.value) {
            _pomodoroRunning.value = false
            pomodoroJob?.cancel()
        } else {
            _pomodoroRunning.value = true
            pomodoroJob?.cancel()
            pomodoroJob = viewModelScope.launch {
                while (_pomodoroRunning.value) {
                    delay(1000L)
                    if (_pomodoroSeconds.value > 0) {
                        _pomodoroSeconds.value -= 1
                    } else {
                        val wasBreak = _pomodoroIsBreak.value
                        _pomodoroIsBreak.value = !wasBreak
                        _pomodoroSeconds.value = if (!wasBreak) 10 * 60 else 50 * 60
                        if (!wasBreak) {
                            addStudyMinutesAndXp(50, 75)
                            _actionMessage.value = "50-min Deep Focus complete! +75 XP. Enjoy a 10-min Lo-fi Break."
                        }
                    }
                }
            }
        }
    }

    fun resetPomodoro() {
        _pomodoroRunning.value = false
        pomodoroJob?.cancel()
        _pomodoroIsBreak.value = false
        _pomodoroSeconds.value = 50 * 60
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("selectedLanguage" to language.name))
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun toggleDarkMode(currentDark: Boolean) {
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("darkMode" to !currentDark))
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun toggleExamSelection(examId: String) {
        val profile = (userProfileState.value as? AsyncUiState.Success)?.data ?: return
        val current = profile.selectedExams.toMutableList()
        if (current.contains(examId)) {
            if (current.size > 1) current.remove(examId)
            else {
                _actionMessage.value = "Keep at least 1 active exam selected."
                return
            }
        } else {
            if (current.size < 30) current.add(examId)
        }
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "selectedExams" to current,
                    "targetExam" to current.first()
                )
            )
        }
    }

    fun toggleHabit(habitKey: String, newValue: Boolean) {
        val profile = (userProfileState.value as? AsyncUiState.Success)?.data ?: return
        val xpDelta = if (newValue) 15 else 0
        val newXp = (profile.xp + xpDelta).coerceAtMost(10_000_000)
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(habitKey to newValue, "xp" to newXp)
            ).onSuccess {
                if (xpDelta > 0) {
                    repository.syncLeaderboard(currentUserId, profile.displayName, profile.targetExam, newXp, profile.streakDays)
                }
            }
        }
    }

    fun addStudyMinutesAndXp(minutes: Int, xpGain: Int) {
        val profile = (userProfileState.value as? AsyncUiState.Success)?.data ?: return
        val newMins = (profile.dailyStudyMinutes + minutes).coerceAtMost(1440)
        val newXp = (profile.xp + xpGain).coerceAtMost(10_000_000)
        val updatedBadges = profile.badges.toMutableList()
        if (newXp >= 300 && !updatedBadges.contains("RISING_RANKER")) updatedBadges.add("RISING_RANKER")
        if (newXp >= 1000 && !updatedBadges.contains("IAS_WARRIOR")) updatedBadges.add("IAS_WARRIOR")

        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "dailyStudyMinutes" to newMins,
                    "xp" to newXp,
                    "badges" to updatedBadges.take(30)
                )
            ).onSuccess {
                repository.syncLeaderboard(currentUserId, profile.displayName, profile.targetExam, newXp, profile.streakDays)
            }
        }
    }

    fun cycleSyllabusTopic(topicId: String, examId: String, topicTitle: String, currentStatus: SyllabusStatus) {
        val next = currentStatus.next()
        viewModelScope.launch {
            // Smart Mode: If UPSC + OPSC both selected and topic is shared, sync cleanly
            repository.setTopicStatus(currentUserId, topicId, examId, topicTitle, next)
                .onSuccess {
                    if (next == SyllabusStatus.DONE || next == SyllabusStatus.REVISED) {
                        addStudyMinutesAndXp(15, 25)
                    }
                    val profile = (userProfileState.value as? AsyncUiState.Success)?.data
                    val bothSelected = profile?.selectedExams?.contains("UPSC_CSE") == true &&
                        profile.selectedExams.contains("OPSC_OAS")
                    if (bothSelected && topicId.contains("shared_")) {
                        val suffix = topicId.substringAfter("shared_")
                        val mirrorExam = if (examId == "UPSC_CSE") "OPSC_OAS" else "UPSC_CSE"
                        val mirrorTopicId = "${mirrorExam}_shared_$suffix"
                        repository.setTopicStatus(currentUserId, mirrorTopicId, mirrorExam, topicTitle, next)
                    }
                }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun reviewFlashcardSm2(card: FlashcardItem, quality: Int) {
        // SM-2 Spaced Repetition: quality 0=Again, 3=Hard, 4=Good, 5=Easy
        val q = quality.coerceIn(0, 5)
        var reps = card.repetitions
        var interval = card.intervalDays
        var ef = card.easeFactor

        if (q < 3) {
            reps = 0
            interval = 1
        } else {
            interval = when (reps) {
                0 -> 1
                1 -> 6
                else -> (interval * ef).roundToInt().coerceAtLeast(1)
            }
            reps += 1
        }
        ef = (ef + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceIn(1.3, 5.0)
        val nextEpoch = System.currentTimeMillis() + interval * 24L * 60L * 60L * 1000L

        viewModelScope.launch {
            repository.saveFlashcard(
                currentUserId,
                card.copy(
                    intervalDays = interval,
                    easeFactor = ef,
                    repetitions = reps,
                    nextReviewEpochMs = nextEpoch
                )
            ).onSuccess {
                addStudyMinutesAndXp(2, 10)
            }.onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun createFlashcard(deckName: String, front: String, back: String, hint: String) {
        if (front.isBlank() || back.isBlank()) {
            _actionMessage.value = "Please enter both front and back text."
            return
        }
        viewModelScope.launch {
            repository.saveFlashcard(
                currentUserId,
                FlashcardItem(
                    deckName = deckName.ifBlank { "Custom Deck" },
                    front = front.trim(),
                    back = back.trim(),
                    hint = hint.trim()
                )
            ).onSuccess {
                _actionMessage.value = "Flashcard saved!"
                addStudyMinutesAndXp(2, 10)
            }.onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun saveAiGeneratedFlashcards(cards: List<FlashcardItem>) {
        viewModelScope.launch {
            cards.forEach { card ->
                repository.saveFlashcard(currentUserId, card)
            }
            _actionMessage.value = "${cards.size} AI flashcards added to your deck!"
            addStudyMinutesAndXp(5, 30)
        }
    }

    fun submitQuizAttempt(
        testId: String,
        testTitle: String,
        examTag: String,
        questions: List<QuizQuestion>,
        selectedAnswers: Map<Int, Int>,
        timeTakenSeconds: Int,
        negativeMarking: Double
    ): TestAttempt {
        var correct = 0
        var wrong = 0
        var skipped = 0
        val weakSet = linkedSetOf<String>()

        questions.forEachIndexed { idx, q ->
            val picked = selectedAnswers[idx]
            when {
                picked == null -> skipped++
                picked == q.correctIndex -> correct++
                else -> {
                    wrong++
                    weakSet.add(q.topic)
                }
            }
        }
        val rawScore = (correct * 2.0) - (wrong * negativeMarking)
        val roundedScore = ((rawScore * 100.0).roundToInt() / 100.0)
        val maxScore = questions.size * 2.0
        val attempt = TestAttempt(
            testId = testId,
            testTitle = testTitle,
            examTag = examTag,
            score = roundedScore,
            maxScore = maxScore,
            correctCount = correct,
            wrongCount = wrong,
            skippedCount = skipped,
            timeTakenSeconds = timeTakenSeconds,
            weakTopics = weakSet.take(20)
        )
        viewModelScope.launch {
            repository.saveTestAttempt(currentUserId, attempt)
                .onSuccess {
                    addStudyMinutesAndXp((timeTakenSeconds / 60).coerceAtLeast(3), (correct * 10).coerceAtLeast(15))
                }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
        return attempt
    }

    fun toggleBookmark(bookmarkId: String, itemType: String, title: String, subtitle: String, noteText: String, offlineSaved: Boolean) {
        viewModelScope.launch {
            repository.saveBookmark(currentUserId, bookmarkId, itemType, title, subtitle, noteText, offlineSaved)
                .onSuccess {
                    _actionMessage.value = if (offlineSaved) "Saved offline & bookmarked!" else "Bookmark & notes updated!"
                }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun togglePlannerTask(task: PlannerTask) {
        viewModelScope.launch {
            repository.savePlannerTask(currentUserId, task.copy(completed = !task.completed))
                .onSuccess {
                    if (!task.completed) addStudyMinutesAndXp(task.durationMinutes.coerceAtMost(120), 25)
                }
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun regenerateSmartPlan(targetYear: Int, dailyHours: Int) {
        val safeYear = targetYear.coerceIn(2026, 2030)
        val safeHours = dailyHours.coerceIn(2, 14)
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "targetYear" to safeYear,
                    "dailyHours" to safeHours,
                    "dailyTargetMinutes" to (safeHours * 60)
                )
            )
            StudyCatalogData.buildDefaultPlannerTasks(safeHours, safeYear).forEach { task ->
                repository.savePlannerTask(currentUserId, task)
            }
            _actionMessage.value = "Timetable updated for $safeYear ($safeHours hrs/day)!"
        }
    }

    fun addCustomPlannerTask(title: String, category: String, durationMinutes: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.savePlannerTask(
                currentUserId,
                PlannerTask(
                    title = title.trim(),
                    category = category,
                    durationMinutes = durationMinutes.coerceIn(10, 240),
                    completed = false,
                    scheduledDate = "2026-11-27"
                )
            )
            _actionMessage.value = "Added to Smart Planner!"
        }
    }

    fun upvoteDoubt(doubt: CommunityDoubt) {
        viewModelScope.launch {
            repository.upvoteDoubt(doubt.id, doubt.upvotes)
                .onFailure { _actionMessage.value = it.localizedMessage }
        }
    }

    fun computeExamProgress(examId: String, progressList: List<SyllabusProgress>): Float {
        val exam = ExamCatalogData.allExams.firstOrNull { it.id == examId } ?: return 0f
        if (exam.topics.isEmpty()) return 0f
        val statusMap = progressList.associateBy { it.id }
        val completed = exam.topics.count { t ->
            val st = SyllabusStatus.fromRaw(statusMap[t.id]?.status)
            st == SyllabusStatus.DONE || st == SyllabusStatus.REVISED
        }
        return completed.toFloat() / exam.topics.size.toFloat()
    }
}
