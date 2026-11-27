package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.CommunityDoubt
import com.example.model.FlashcardItem
import com.example.model.LeaderboardEntry
import com.example.model.PlannerTask
import com.example.model.StudyBookmark
import com.example.model.SyllabusProgress
import com.example.model.SyllabusStatus
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun sanitizeId(raw: String): String {
        val clean = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return clean.ifBlank { "item_${System.currentTimeMillis()}" }
    }

    private fun <T> Flow<T>.guardStream(op: OperationType, path: String, expectedUid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- User Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Mismatched userId for profile stream." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardStream(OperationType.GET, path, uid)
        )
    }

    suspend fun ensureUserProfile(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile creation." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName?.trim()?.take(60).takeUnless { it.isNullOrBlank() } ?: "Aspirant"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "targetExam" to "UPSC_CSE",
                    "targetYear" to 2027,
                    "dailyHours" to 6,
                    "selectedLanguage" to "EN",
                    "darkMode" to false,
                    "selectedExams" to listOf("UPSC_CSE", "OPSC_OAS"),
                    "streakDays" to 3,
                    "xp" to 150,
                    "dailyStudyMinutes" to 45,
                    "dailyTargetMinutes" to 360,
                    "badges" to listOf("EARLY_BIRD", "ODISHA_SCHOLAR"),
                    "habitRevision" to false,
                    "habitNewspaper" to true,
                    "habitMock" to false,
                    "habitAnswerWriting" to false,
                    "lastActiveDate" to "2026-11-27",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()

                // Seed starter flashcards, planner tasks, and public leaderboard entry
                seedStarterData(uid, safeName)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedStarterData(uid: String, displayName: String) {
        val batch = db.batch()
        StudyCatalogData.defaultFlashcards().forEach { card ->
            val ref = db.collection("users").document(uid).collection("flashcards").document(sanitizeId(card.id))
            batch.set(
                ref,
                mapOf(
                    "deckName" to card.deckName.take(80),
                    "front" to card.front.take(400),
                    "back" to card.back.take(1000),
                    "hint" to card.hint.take(250),
                    "intervalDays" to 0,
                    "easeFactor" to 2.5,
                    "repetitions" to 0,
                    "nextReviewEpochMs" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        StudyCatalogData.buildDefaultPlannerTasks(6, 2027).forEach { task ->
            val ref = db.collection("users").document(uid).collection("plannerTasks").document(sanitizeId(task.id))
            batch.set(
                ref,
                mapOf(
                    "title" to task.title.take(180),
                    "category" to task.category.take(60),
                    "durationMinutes" to task.durationMinutes.coerceIn(5, 480),
                    "completed" to task.completed,
                    "scheduledDate" to task.scheduledDate.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        val lbRef = db.collection("leaderboard").document(uid)
        batch.set(
            lbRef,
            mapOf(
                "userId" to uid,
                "displayName" to displayName.take(60),
                "targetExam" to "UPSC_CSE",
                "xp" to 150,
                "streakDays" to 3,
                "weeklyBattleScore" to 150,
                "isPublic" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun updateUserFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val safeUpdates = updates.toMutableMap().apply {
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncLeaderboard(userId: String, displayName: String, targetExam: String, xp: Int, streakDays: Int): Result<Unit> {
        val path = "leaderboard/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cannot update another user's leaderboard entry." }
            val docRef = db.collection("leaderboard").document(uid)
            val snap = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "Aspirant" }.take(60)
            val safeExam = targetExam.trim().ifBlank { "UPSC_CSE" }.take(60)
            val safeXp = xp.coerceIn(0, 10_000_000)
            val safeStreak = streakDays.coerceIn(0, 10_000)
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "targetExam" to safeExam,
                        "xp" to safeXp,
                        "streakDays" to safeStreak,
                        "weeklyBattleScore" to safeXp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "targetExam" to safeExam,
                        "xp" to safeXp,
                        "streakDays" to safeStreak,
                        "weeklyBattleScore" to safeXp,
                        "isPublic" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Syllabus Progress ---
    fun observeSyllabusProgress(userId: String): Flow<List<SyllabusProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/syllabusProgress"
        emitAll(
            db.collection("users").document(uid).collection("syllabusProgress")
                .snapshots()
                .map { snap -> snap.toObjects(SyllabusProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardStream(OperationType.LIST, path, uid)
        )
    }

    suspend fun setTopicStatus(userId: String, topicId: String, examId: String, topicTitle: String, status: SyllabusStatus): Result<Unit> {
        val safeId = sanitizeId(topicId)
        val path = "users/$userId/syllabusProgress/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("syllabusProgress").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "topicTitle" to topicTitle.take(160),
                        "status" to status.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "examId" to examId.take(60),
                        "topicTitle" to topicTitle.take(160),
                        "status" to status.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Flashcards ---
    fun observeFlashcards(userId: String): Flow<List<FlashcardItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/flashcards"
        emitAll(
            db.collection("users").document(uid).collection("flashcards")
                .snapshots()
                .map { snap -> snap.toObjects(FlashcardItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardStream(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveFlashcard(userId: String, card: FlashcardItem): Result<Unit> {
        val safeId = if (card.id.isBlank()) "fc_${System.currentTimeMillis()}" else sanitizeId(card.id)
        val path = "users/$userId/flashcards/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("flashcards").document(safeId)
            val existing = docRef.get().await()
            val safeEase = card.easeFactor.coerceIn(1.3, 5.0)
            val safeInterval = card.intervalDays.coerceIn(0, 36500)
            val safeReps = card.repetitions.coerceIn(0, 1000)
            val safeNext = card.nextReviewEpochMs.coerceAtLeast(0L)
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "deckName" to card.deckName.ifBlank { "General" }.take(80),
                        "front" to card.front.ifBlank { "Question" }.take(400),
                        "back" to card.back.ifBlank { "Answer" }.take(1000),
                        "hint" to card.hint.take(250),
                        "intervalDays" to safeInterval,
                        "easeFactor" to safeEase,
                        "repetitions" to safeReps,
                        "nextReviewEpochMs" to safeNext,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "deckName" to card.deckName.ifBlank { "General" }.take(80),
                        "front" to card.front.ifBlank { "Question" }.take(400),
                        "back" to card.back.ifBlank { "Answer" }.take(1000),
                        "hint" to card.hint.take(250),
                        "intervalDays" to safeInterval,
                        "easeFactor" to safeEase,
                        "repetitions" to safeReps,
                        "nextReviewEpochMs" to safeNext,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Test Attempts ---
    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/testAttempts"
        emitAll(
            db.collection("users").document(uid).collection("testAttempts")
                .snapshots()
                .map { snap -> snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardStream(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveTestAttempt(userId: String, attempt: TestAttempt): Result<Unit> {
        val safeId = sanitizeId("att_${System.currentTimeMillis()}")
        val path = "users/$userId/testAttempts/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("testAttempts").document(safeId).set(
                mapOf(
                    "testId" to attempt.testId.ifBlank { "quiz" }.take(80),
                    "testTitle" to attempt.testTitle.ifBlank { "Mock Test" }.take(160),
                    "examTag" to attempt.examTag.ifBlank { "UPSC_CSE" }.take(40),
                    "score" to attempt.score.coerceIn(-200.0, 500.0),
                    "maxScore" to attempt.maxScore.coerceIn(1.0, 500.0),
                    "correctCount" to attempt.correctCount.coerceIn(0, 500),
                    "wrongCount" to attempt.wrongCount.coerceIn(0, 500),
                    "skippedCount" to attempt.skippedCount.coerceIn(0, 500),
                    "timeTakenSeconds" to attempt.timeTakenSeconds.coerceIn(0, 36000),
                    "weakTopics" to attempt.weakTopics.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Bookmarks & Offline Mode ---
    fun observeBookmarks(userId: String): Flow<List<StudyBookmark>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snap -> snap.toObjects(StudyBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardStream(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveBookmark(
        userId: String,
        bookmarkId: String,
        itemType: String,
        title: String,
        subtitle: String,
        noteText: String,
        offlineSaved: Boolean
    ): Result<Unit> {
        val safeId = sanitizeId(bookmarkId)
        val path = "users/$userId/bookmarks/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val validType = if (itemType in listOf("NCERT", "NOTE", "CA", "VIDEO")) itemType else "NCERT"
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to title.take(180),
                        "subtitle" to subtitle.take(240),
                        "noteText" to noteText.take(2000),
                        "offlineSaved" to offlineSaved,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "itemType" to validType,
                        "title" to title.take(180),
                        "subtitle" to subtitle.take(240),
                        "noteText" to noteText.take(2000),
                        "offlineSaved" to offlineSaved,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Smart Planner Tasks ---
    fun observePlannerTasks(userId: String): Flow<List<PlannerTask>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/plannerTasks"
        emitAll(
            db.collection("users").document(uid).collection("plannerTasks")
                .snapshots()
                .map { snap -> snap.toObjects(PlannerTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardStream(OperationType.LIST, path, uid)
        )
    }

    suspend fun savePlannerTask(userId: String, task: PlannerTask): Result<Unit> {
        val safeId = if (task.id.isBlank()) "task_${System.currentTimeMillis()}" else sanitizeId(task.id)
        val path = "users/$userId/plannerTasks/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("plannerTasks").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to task.title.take(180),
                        "category" to task.category.take(60),
                        "durationMinutes" to task.durationMinutes.coerceIn(5, 480),
                        "completed" to task.completed,
                        "scheduledDate" to task.scheduledDate.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "title" to task.title.take(180),
                        "category" to task.category.take(60),
                        "durationMinutes" to task.durationMinutes.coerceIn(5, 480),
                        "completed" to task.completed,
                        "scheduledDate" to task.scheduledDate.take(20),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Public Leaderboard (filtered by isPublic == true) ---
    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("isPublic", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .guardStream(OperationType.LIST, path, uid)
        )
    }

    // --- Doubt Community (filtered by isPublic == true) ---
    fun observeDoubts(): Flow<List<CommunityDoubt>> = flow {
        val uid = requireUserId()
        val path = "doubts"
        emitAll(
            db.collection("doubts")
                .whereEqualTo("isPublic", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityDoubt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.upvotes }
                }
                .guardStream(OperationType.LIST, path, uid)
        )
    }

    suspend fun postDoubt(authorName: String, examTag: String, question: String, aiAnswer: String): Result<Unit> {
        val safeId = "doubt_${System.currentTimeMillis()}"
        val path = "doubts/$safeId"
        return try {
            val uid = requireUserId()
            require(question.trim().length >= 3) { "Doubt must be at least 3 characters." }
            db.collection("doubts").document(safeId).set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.ifBlank { "Aspirant" }.take(60),
                    "examTag" to examTag.ifBlank { "UPSC_CSE" }.take(40),
                    "question" to question.trim().take(1000),
                    "aiAnswer" to aiAnswer.take(4000),
                    "upvotes" to 1,
                    "isPublic" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun upvoteDoubt(doubtId: String, currentUpvotes: Int): Result<Unit> {
        val safeId = sanitizeId(doubtId)
        val path = "doubts/$safeId"
        return try {
            requireUserId()
            db.collection("doubts").document(safeId).update(
                mapOf(
                    "upvotes" to (currentUpvotes + 1).coerceAtMost(100_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
