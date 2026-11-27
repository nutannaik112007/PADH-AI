package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val label: String, val nativeLabel: String) {
    EN("EN", "English", "English"),
    HI("HI", "Hindi", "हिन्दी"),
    OR("OR", "Odia", "ଓଡ଼ିଆ"),
    HINGLISH("HINGLISH", "Hinglish", "Hinglish");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.name == code } ?: EN
    }
}

enum class SyllabusStatus(val label: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    DONE("Done"),
    REVISED("Revised");

    fun next(): SyllabusStatus = when (this) {
        NOT_STARTED -> IN_PROGRESS
        IN_PROGRESS -> DONE
        DONE -> REVISED
        REVISED -> NOT_STARTED
    }

    companion object {
        fun fromRaw(raw: String?): SyllabusStatus =
            entries.firstOrNull { it.name == raw } ?: NOT_STARTED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Aspirant",
    val targetExam: String = "UPSC_CSE",
    val targetYear: Int = 2027,
    val dailyHours: Int = 6,
    val selectedLanguage: String = "EN",
    val darkMode: Boolean = false,
    val selectedExams: List<String> = listOf("UPSC_CSE", "OPSC_OAS"),
    val streakDays: Int = 1,
    val xp: Int = 120,
    val dailyStudyMinutes: Int = 45,
    val dailyTargetMinutes: Int = 360,
    val badges: List<String> = listOf("EARLY_BIRD"),
    val habitRevision: Boolean = false,
    val habitNewspaper: Boolean = true,
    val habitMock: Boolean = false,
    val habitAnswerWriting: Boolean = false,
    val lastActiveDate: String = "2026-11-27",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SyllabusProgress(
    @DocumentId val id: String = "",
    val examId: String = "",
    val topicTitle: String = "",
    val status: String = SyllabusStatus.NOT_STARTED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FlashcardItem(
    @DocumentId val id: String = "",
    val deckName: String = "Polity Articles",
    val front: String = "",
    val back: String = "",
    val hint: String = "",
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val repetitions: Int = 0,
    val nextReviewEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val examTag: String = "UPSC_CSE",
    val score: Double = 0.0,
    val maxScore: Double = 20.0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val skippedCount: Int = 0,
    val timeTakenSeconds: Int = 0,
    val weakTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyBookmark(
    @DocumentId val id: String = "",
    val itemType: String = "NCERT",
    val title: String = "",
    val subtitle: String = "",
    val noteText: String = "",
    val offlineSaved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlannerTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Prelims",
    val durationMinutes: Int = 60,
    val completed: Boolean = false,
    val scheduledDate: String = "2026-11-27",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Aspirant",
    val targetExam: String = "UPSC_CSE",
    val xp: Int = 0,
    val streakDays: Int = 1,
    val weeklyBattleScore: Int = 0,
    @get:PropertyName("isPublic")
    @PropertyName("isPublic")
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityDoubt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "Aspirant",
    val examTag: String = "UPSC_CSE",
    val question: String = "",
    val aiAnswer: String = "",
    val upvotes: Int = 1,
    @get:PropertyName("isPublic")
    @PropertyName("isPublic")
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
