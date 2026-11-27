package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AiChapterSummaryResult
import com.example.model.AnswerEvaluationResult
import com.example.model.AppLanguage
import com.example.model.EssayEvaluationResult
import com.example.model.FlashcardItem
import com.example.model.PyqPredictionResult
import com.example.model.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiRepo"
private const val MODEL_DEFAULT = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

enum class TutorMode(val label: String) {
    STANDARD("Standard Tutor"),
    ELI5("Explain Like I'm 5"),
    MNEMONIC("Give Mnemonic"),
    PYQ_EXAMPLES("Give PYQ Examples")
}

class GeminiAiRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(MODEL_DEFAULT)
    }

    private fun languageInstruction(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> "Respond in clear, structured academic English suitable for UPSC/OPSC."
        AppLanguage.HI -> "Respond in clear Hindi (Devanagari script) with important English technical terms in parentheses."
        AppLanguage.OR -> "Respond in clear Odia (ଓଡ଼ିଆ script) suitable for OPSC/Odisha exams, with key technical terms in English brackets."
        AppLanguage.HINGLISH -> "Respond in conversational Hinglish (mix of Hindi & English in Latin script) like a friendly Indian UPSC mentor."
    }

    private fun scaleBitmapForUpload(bitmap: Bitmap): Bitmap {
        val maxDim = 1280
        if (bitmap.width <= maxDim && bitmap.height <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height)
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    fun streamTutorResponse(
        question: String,
        language: AppLanguage,
        mode: TutorMode,
        attachedImage: Bitmap?
    ): Flow<String> = flow {
        val modePrompt = when (mode) {
            TutorMode.STANDARD -> "Provide a crisp, high-yield competitive exam explanation with Prelims & Mains points."
            TutorMode.ELI5 -> "Explain this concept as simply as possible as if teaching a curious 5-year-old, using an everyday Indian analogy."
            TutorMode.MNEMONIC -> "Create a memorable, funny, or clever acronym/mnemonic so an aspirant never forgets this topic in the exam hall."
            TutorMode.PYQ_EXAMPLES -> "Explain the concept and list 2-3 realistic UPSC Prelims / OPSC OAS / SSC Previous Year Question patterns on this topic."
        }
        val systemText = """
            You are PadhAI, an expert UPSC CSE, OPSC OAS, and Indian Competitive Exams mentor.
            ${languageInstruction(language)}
            $modePrompt
            Student Question: $question
        """.trimIndent()

        val promptContent: Content = content {
            if (attachedImage != null) {
                image(scaleBitmapForUpload(attachedImage))
            }
            text(systemText)
        }

        val sb = StringBuilder()
        withTimeout(AI_TIMEOUT_MS) {
            chatModel.generateContentStream(promptContent).collect { chunk ->
                val text = chunk.text.orEmpty()
                if (text.isNotEmpty()) {
                    sb.append(text)
                    emit(sb.toString())
                }
            }
        }
        if (sb.isBlank()) {
            throw IllegalStateException("AI Tutor returned an empty response.")
        }
    }

    suspend fun explainWrongMcq(
        question: String,
        selectedOption: String,
        correctOption: String,
        language: AppLanguage
    ): String {
        val prompt = """
            You are PadhAI Exam Mentor.
            ${languageInstruction(language)}
            A student answered an MCQ incorrectly.
            Question: $question
            Student picked: $selectedOption
            Correct answer: $correctOption
            Explain in 4 concise bullet points: why the student's choice is wrong, why the correct answer is right, and an elimination trick for the exam hall.
        """.trimIndent()

        return withTimeout(AI_TIMEOUT_MS) {
            val response = chatModel.generateContent(prompt)
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Empty AI explanation received.")
        }
    }

    suspend fun generateNcertSummaryAndQuiz(
        chapterTitle: String,
        chapterContent: String,
        language: AppLanguage
    ): AiChapterSummaryResult {
        val schema = Schema.obj(
            properties = mapOf(
                "onePageSummary" to Schema.string("Concise 1-page UPSC/OPSC revision summary in bullet points"),
                "keyTerms" to Schema.array(Schema.string(), "4-6 important terms or articles/dates"),
                "mcqs" to Schema.array(
                    Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(),
                            "options" to Schema.array(Schema.string()),
                            "correctIndex" to Schema.integer("0-based index between 0 and 3"),
                            "explanation" to Schema.string()
                        )
                    ),
                    "Exactly 5 conceptual MCQs based on the chapter"
                )
            )
        )
        val model = Firebase.ai.generativeModel(
            modelName = MODEL_DEFAULT,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
        val prompt = """
            ${languageInstruction(language)}
            Create a 1-page high-yield NCERT revision summary and exactly 5 UPSC/OPSC Prelims-level MCQs (each with 4 options and correctIndex 0..3) from this chapter:
            Title: $chapterTitle
            Content: $chapterContent
        """.trimIndent()

        val response = withTimeout(AI_TIMEOUT_MS) { model.generateContent(prompt) }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty NCERT AI response."))
        val summary = json.getString("onePageSummary")
        val termsArr = json.getJSONArray("keyTerms")
        val terms = (0 until termsArr.length()).map { termsArr.getString(it) }
        val mcqsArr = json.getJSONArray("mcqs")
        val mcqs = (0 until mcqsArr.length()).map { i ->
            val obj = mcqsArr.getJSONObject(i)
            val optsArr = obj.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { optsArr.getString(it) }.ifEmpty { listOf("A", "B", "C", "D") }
            val idx = obj.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
            QuizQuestion(
                id = "ai_ncert_${i + 1}",
                examTag = "NCERT AI",
                year = 2026,
                topic = chapterTitle,
                question = obj.getString("question"),
                options = opts,
                correctIndex = idx,
                explanation = obj.getString("explanation")
            )
        }
        return AiChapterSummaryResult(summary, terms, mcqs)
    }

    suspend fun evaluateMainsAnswer(
        question: String,
        answerText: String,
        answerImage: Bitmap?,
        language: AppLanguage
    ): AnswerEvaluationResult {
        val schema = Schema.obj(
            properties = mapOf(
                "marksOutOf15" to Schema.double("Realistic UPSC/OPSC Mains score out of 15.0"),
                "structureFeedback" to Schema.string("Feedback on Intro, Body dimensions, Headings/Flowchart & Conclusion"),
                "grammarFeedback" to Schema.string("Clarity, presentation, and grammar review"),
                "contentStrengths" to Schema.array(Schema.string(), "2-3 strong points"),
                "improvements" to Schema.array(Schema.string(), "3 actionable improvements for +2 marks")
            )
        )
        val model = Firebase.ai.generativeModel(
            modelName = MODEL_DEFAULT,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
        val contentPayload = content {
            if (answerImage != null) {
                image(scaleBitmapForUpload(answerImage))
            }
            text(
                """
                You are a senior UPSC CSE & OPSC OAS Mains Evaluator.
                ${languageInstruction(language)}
                Evaluate this Mains answer (15-mark question).
                Question: $question
                Student Answer Text: ${answerText.ifBlank { "(See uploaded handwritten answer sheet image)" }}
                """.trimIndent()
            )
        }
        val response = withTimeout(AI_TIMEOUT_MS) { model.generateContent(contentPayload) }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty answer evaluation."))
        val strengthsArr = json.getJSONArray("contentStrengths")
        val imprArr = json.getJSONArray("improvements")
        return AnswerEvaluationResult(
            marksOutOf15 = json.getDouble("marksOutOf15").coerceIn(0.0, 15.0),
            structureFeedback = json.getString("structureFeedback"),
            grammarFeedback = json.getString("grammarFeedback"),
            contentStrengths = (0 until strengthsArr.length()).map { strengthsArr.getString(it) },
            improvements = (0 until imprArr.length()).map { imprArr.getString(it) }
        )
    }

    suspend fun evaluateEssay(
        topic: String,
        essayText: String,
        language: AppLanguage
    ): EssayEvaluationResult {
        val schema = Schema.obj(
            properties = mapOf(
                "scoreOutOf100" to Schema.integer("Score out of 100"),
                "thesisAndFlow" to Schema.string("Evaluation of introduction hook, coherence, and transitions"),
                "philosophicalDepth" to Schema.string("Evaluation of multidimensional PESTEL/philosophical examples"),
                "actionableFixes" to Schema.array(Schema.string(), "3 specific ways to elevate this essay")
            )
        )
        val model = Firebase.ai.generativeModel(
            modelName = MODEL_DEFAULT,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
        val response = withTimeout(AI_TIMEOUT_MS) {
            model.generateContent(
                "${languageInstruction(language)} Evaluate this UPSC/OPSC Essay on '$topic':\n$essayText"
            )
        }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty essay evaluation."))
        val fixesArr = json.getJSONArray("actionableFixes")
        return EssayEvaluationResult(
            scoreOutOf100 = json.getInt("scoreOutOf100").coerceIn(0, 100),
            thesisAndFlow = json.getString("thesisAndFlow"),
            philosophicalDepth = json.getString("philosophicalDepth"),
            actionableFixes = (0 until fixesArr.length()).map { fixesArr.getString(it) }
        )
    }

    suspend fun generateFlashcardsFromPhoto(
        bitmap: Bitmap,
        deckName: String,
        language: AppLanguage
    ): List<FlashcardItem> {
        val schema = Schema.obj(
            properties = mapOf(
                "cards" to Schema.array(
                    Schema.obj(
                        properties = mapOf(
                            "front" to Schema.string("Concise question or fact prompt"),
                            "back" to Schema.string("Crisp answer"),
                            "hint" to Schema.string("Short memory hint")
                        )
                    ),
                    "4 high-yield Anki flashcards extracted from the page"
                )
            )
        )
        val model = Firebase.ai.generativeModel(
            modelName = MODEL_DEFAULT,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
        val payload = content {
            image(scaleBitmapForUpload(bitmap))
            text("${languageInstruction(language)} Extract 4 crisp Anki flashcards from this NCERT/study page image.")
        }
        val response = withTimeout(AI_TIMEOUT_MS) { model.generateContent(payload) }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty flashcard response."))
        val arr = json.getJSONArray("cards")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            FlashcardItem(
                id = "ai_fc_${System.currentTimeMillis()}_$i",
                deckName = deckName.ifBlank { "AI NCERT Photo" }.take(80),
                front = obj.getString("front").take(400),
                back = obj.getString("back").take(1000),
                hint = obj.getString("hint").take(250)
            )
        }
    }

    suspend fun generateCurrentAffairsDigest(language: AppLanguage): String {
        val prompt = """
            ${languageInstruction(language)}
            Generate a crisp 5-minute morning audio-ready Current Affairs Digest (6 AM Brief) covering:
            1) Top 3 National/PIB/The Hindu/Indian Express exam-relevant headlines with GS Paper mapping
            2) Top 2 Odisha State (Sambad/Samaja) developments for OPSC/OSSC
            3) 1 Rapid-Fire Prelims takeaway.
            Keep it energetic, spoken-friendly, and around 220 words.
        """.trimIndent()
        return withTimeout(AI_TIMEOUT_MS) {
            chatModel.generateContent(prompt).text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Empty AI digest.")
        }
    }

    suspend fun predictPyqTopic(topic: String, examName: String): PyqPredictionResult {
        val schema = Schema.obj(
            properties = mapOf(
                "topic" to Schema.string(),
                "probabilityPercent" to Schema.integer("Predicted probability 40 to 96"),
                "reasoning" to Schema.string("Why this topic is trending based on 2013-2025 PYQ cycles and current affairs"),
                "focusSubtopics" to Schema.array(Schema.string(), "3 specific subtopics most likely to be asked")
            )
        )
        val model = Firebase.ai.generativeModel(
            modelName = MODEL_DEFAULT,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
        val response = withTimeout(AI_TIMEOUT_MS) {
            model.generateContent("Analyze 2013-2025 PYQ trends and current affairs for '$topic' in $examName and predict Prelims probability.")
        }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty PYQ predictor response."))
        val arr = json.getJSONArray("focusSubtopics")
        return PyqPredictionResult(
            topic = json.getString("topic"),
            probabilityPercent = json.getInt("probabilityPercent").coerceIn(10, 99),
            reasoning = json.getString("reasoning"),
            focusSubtopics = (0 until arr.length()).map { arr.getString(it) }
        )
    }

    suspend fun runInterviewBoardTurn(
        examName: String,
        questionNumber: Int,
        previousHistory: List<Pair<String, String>>,
        candidateAnswer: String?,
        language: AppLanguage
    ): String {
        val historyText = previousHistory.takeLast(6).joinToString("\n") { (role, msg) -> "$role: $msg" }
        val prompt = """
            You are the Chairperson of a $examName Personality Test / Interview Board.
            ${languageInstruction(language)}
            Current Question Turn: $questionNumber of 10.
            Previous dialogue:
            $historyText
            ${if (!candidateAnswer.isNullOrBlank()) "Candidate's latest answer: $candidateAnswer\nGive brief 2-line constructive board feedback on their answer, then ask Question #$questionNumber." else "Greet the candidate warmly and ask Question #1 (covering DAF, Odisha/National governance, or ethical dilemma)."}
            ${if (questionNumber > 10) "The 10-question interview is now complete! Give an overall Personality Test score out of 275 and final panel remarks." else ""}
        """.trimIndent()
        return withTimeout(AI_TIMEOUT_MS) {
            chatModel.generateContent(prompt).text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Empty Interview Board response.")
        }
    }

    suspend fun answerCommunityDoubt(question: String, examTag: String, language: AppLanguage): String {
        val prompt = """
            ${languageInstruction(language)}
            Provide a concise, topper-verified community answer (max 120 words) for this $examTag student doubt:
            $question
        """.trimIndent()
        return try {
            withTimeout(AI_TIMEOUT_MS) {
                chatModel.generateContent(prompt).text?.takeIf { it.isNotBlank() }
                    ?: "Topper Tip: Break this concept into constitutional basis + 2 current examples."
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate AI community answer", e)
            throw e
        }
    }
}
