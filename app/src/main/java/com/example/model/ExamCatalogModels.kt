package com.example.model

enum class ExamCategory(val title: String) {
    NATIONAL("National Exams"),
    ODISHA("Odisha State Exams")
}

data class ExamTopic(
    val id: String,
    val stage: String, // Prelims, Mains, Interview
    val paper: String, // GS-1, GS-2, GS-3, GS-4, CSAT, Odisha Special, Paper-I
    val title: String,
    val sharedWithUpscOpsc: Boolean = false
)

data class ExamNotePack(
    val title: String,
    val shortNoteFlowchart: List<String>,
    val keyTableRows: List<Pair<String, String>>,
    val detailedEnglish: String,
    val detailedHindi: String,
    val detailedOdia: String,
    val topperTip: String
)

data class ExamDefinition(
    val id: String,
    val name: String,
    val shortName: String,
    val category: ExamCategory,
    val tagline: String,
    val cutOffHistory: List<Pair<String, String>>,
    val examDate: String,
    val admitCardDate: String,
    val resultDate: String,
    val topics: List<ExamTopic>,
    val notePack: ExamNotePack
)

data class CurrentAffairPoint(
    val id: String,
    val scope: String, // "National" or "Odisha"
    val source: String,
    val title: String,
    val summaryEn: String,
    val summaryHi: String,
    val summaryOr: String,
    val examTags: List<String>
)

data class OdishaSpecialTopic(
    val id: String,
    val category: String, // History, Geography, Polity, Economy, Art & Culture, Odia Grammar, CA
    val title: String,
    val subtitle: String,
    val keyFacts: List<String>,
    val odiaHighlight: String
)

data class NcertChapter(
    val id: String,
    val classLevel: Int,
    val subject: String,
    val chapterTitle: String,
    val readMinutes: Int,
    val content: String,
    val keyHighlights: List<String>
)

data class VideoLesson(
    val id: String,
    val playlist: String, // GS-1, GS-2, GS-3, GS-4, Optional, OPSC, SSC
    val title: String,
    val instructor: String,
    val durationMinutes: Int,
    val keyTakeaways: List<String>,
    val scriptPreview: String
)

data class QuizQuestion(
    val id: String,
    val examTag: String,
    val year: Int, // 0 if current/mock, else 2013..2025
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GrammarDailyRule(
    val ruleTitle: String,
    val explanation: String,
    val examples: List<String>,
    val practiceQuestions: List<QuizQuestion>
)

data class VocabWord(
    val word: String,
    val partOfSpeech: String,
    val meaningEn: String,
    val meaningHi: String,
    val meaningOr: String,
    val upscUsage: String
)

data class OdishaDistrictItem(
    val name: String,
    val zone: String, // Coastal, Central, Western, Southern, Northern
    val famousFor: String,
    val riverOrFeature: String,
    val normX: Float, // 0f..1f on stylized Odisha map canvas
    val normY: Float
)

data class PyqPredictionResult(
    val topic: String,
    val probabilityPercent: Int,
    val reasoning: String,
    val focusSubtopics: List<String>
)

data class AiChapterSummaryResult(
    val onePageSummary: String,
    val keyTerms: List<String>,
    val mcqs: List<QuizQuestion>
)

data class AnswerEvaluationResult(
    val marksOutOf15: Double,
    val structureFeedback: String,
    val grammarFeedback: String,
    val contentStrengths: List<String>,
    val improvements: List<String>
)

data class EssayEvaluationResult(
    val scoreOutOf100: Int,
    val thesisAndFlow: String,
    val philosophicalDepth: String,
    val actionableFixes: List<String>
)

sealed interface AsyncUiState<out T> {
    data object Idle : AsyncUiState<Nothing>
    data object Loading : AsyncUiState<Nothing>
    data class Streaming(val text: String) : AsyncUiState<Nothing>
    data class Success<T>(val data: T) : AsyncUiState<T>
    data class Error(val message: String) : AsyncUiState<Nothing>
}
