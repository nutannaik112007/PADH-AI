package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.data.GeminiAiRepository
import com.example.data.TutorMode
import com.example.model.AiChapterSummaryResult
import com.example.model.AnswerEvaluationResult
import com.example.model.AppLanguage
import com.example.model.AsyncUiState
import com.example.model.EssayEvaluationResult
import com.example.model.FlashcardItem
import com.example.model.PyqPredictionResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "AiTutorViewModel"

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modeLabel: String = ""
)

class AiTutorViewModel(
    private val aiRepository: GeminiAiRepository,
    private val firestoreRepository: FirestoreRepository
) : ViewModel() {

    private val _chatMessages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                isUser = false,
                text = "Namaskar! I am PadhAI, your UPSC & Odisha Exam Mentor. Ask any doubt in English, Hindi, Odia, or Hinglish—or upload an NCERT/question photo!"
            )
        )
    )
    val chatMessages: StateFlow<List<TutorChatMessage>> = _chatMessages.asStateFlow()

    private val _chatStreamState = MutableStateFlow<AsyncUiState<String>>(AsyncUiState.Idle)
    val chatStreamState: StateFlow<AsyncUiState<String>> = _chatStreamState.asStateFlow()

    private val _ncertAiState = MutableStateFlow<AsyncUiState<AiChapterSummaryResult>>(AsyncUiState.Idle)
    val ncertAiState: StateFlow<AsyncUiState<AiChapterSummaryResult>> = _ncertAiState.asStateFlow()

    private val _answerEvalState = MutableStateFlow<AsyncUiState<AnswerEvaluationResult>>(AsyncUiState.Idle)
    val answerEvalState: StateFlow<AsyncUiState<AnswerEvaluationResult>> = _answerEvalState.asStateFlow()

    private val _essayEvalState = MutableStateFlow<AsyncUiState<EssayEvaluationResult>>(AsyncUiState.Idle)
    val essayEvalState: StateFlow<AsyncUiState<EssayEvaluationResult>> = _essayEvalState.asStateFlow()

    private val _wrongMcqState = MutableStateFlow<AsyncUiState<String>>(AsyncUiState.Idle)
    val wrongMcqState: StateFlow<AsyncUiState<String>> = _wrongMcqState.asStateFlow()

    private val _caDigestState = MutableStateFlow<AsyncUiState<String>>(AsyncUiState.Idle)
    val caDigestState: StateFlow<AsyncUiState<String>> = _caDigestState.asStateFlow()

    private val _pyqPredictionState = MutableStateFlow<AsyncUiState<PyqPredictionResult>>(AsyncUiState.Idle)
    val pyqPredictionState: StateFlow<AsyncUiState<PyqPredictionResult>> = _pyqPredictionState.asStateFlow()

    private val _photoFlashcardsState = MutableStateFlow<AsyncUiState<List<FlashcardItem>>>(AsyncUiState.Idle)
    val photoFlashcardsState: StateFlow<AsyncUiState<List<FlashcardItem>>> = _photoFlashcardsState.asStateFlow()

    private val _interviewHistory = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val interviewHistory: StateFlow<List<Pair<String, String>>> = _interviewHistory.asStateFlow()

    private val _interviewQuestionNum = MutableStateFlow(0)
    val interviewQuestionNum: StateFlow<Int> = _interviewQuestionNum.asStateFlow()

    private val _interviewState = MutableStateFlow<AsyncUiState<String>>(AsyncUiState.Idle)
    val interviewState: StateFlow<AsyncUiState<String>> = _interviewState.asStateFlow()

    private val _communityPostState = MutableStateFlow<AsyncUiState<String>>(AsyncUiState.Idle)
    val communityPostState: StateFlow<AsyncUiState<String>> = _communityPostState.asStateFlow()

    fun askTutor(
        question: String,
        language: AppLanguage,
        mode: TutorMode,
        image: Bitmap?
    ) {
        if (question.isBlank() && image == null) return
        val promptText = question.ifBlank { "Analyze this uploaded study/question image for UPSC/OPSC." }
        _chatMessages.value = _chatMessages.value + TutorChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = promptText,
            modeLabel = mode.label
        )
        viewModelScope.launch {
            _chatStreamState.value = AsyncUiState.Loading
            var finalReply = ""
            try {
                aiRepository.streamTutorResponse(promptText, language, mode, image).collect { partial ->
                    finalReply = partial
                    _chatStreamState.value = AsyncUiState.Streaming(partial)
                }
                _chatMessages.value = _chatMessages.value + TutorChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = finalReply,
                    modeLabel = mode.label
                )
                _chatStreamState.value = AsyncUiState.Success(finalReply)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor stream timed out", e)
                _chatStreamState.value = AsyncUiState.Error("Request timed out after 60s. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor stream failed", e)
                _chatStreamState.value = AsyncUiState.Error(e.localizedMessage ?: "AI Tutor request failed.")
            }
        }
    }

    fun generateNcertSummaryAndQuiz(chapterTitle: String, content: String, language: AppLanguage) {
        viewModelScope.launch {
            _ncertAiState.value = AsyncUiState.Loading
            try {
                val res = aiRepository.generateNcertSummaryAndQuiz(chapterTitle, content, language)
                _ncertAiState.value = AsyncUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                _ncertAiState.value = AsyncUiState.Error("Summary timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "NCERT AI summary failed", e)
                _ncertAiState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to summarize chapter.")
            }
        }
    }

    fun evaluateMainsAnswer(question: String, answerText: String, bitmap: Bitmap?, language: AppLanguage) {
        if (answerText.isBlank() && bitmap == null) {
            _answerEvalState.value = AsyncUiState.Error("Enter your answer text or attach an answer sheet photo.")
            return
        }
        viewModelScope.launch {
            _answerEvalState.value = AsyncUiState.Loading
            try {
                val res = aiRepository.evaluateMainsAnswer(question, answerText, bitmap, language)
                _answerEvalState.value = AsyncUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                _answerEvalState.value = AsyncUiState.Error("Evaluation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Answer evaluation failed", e)
                _answerEvalState.value = AsyncUiState.Error(e.localizedMessage ?: "Evaluation failed.")
            }
        }
    }

    fun evaluateEssay(topic: String, essayText: String, language: AppLanguage) {
        if (essayText.trim().length < 30) {
            _essayEvalState.value = AsyncUiState.Error("Please write at least 30 characters for AI Essay evaluation.")
            return
        }
        viewModelScope.launch {
            _essayEvalState.value = AsyncUiState.Loading
            try {
                val res = aiRepository.evaluateEssay(topic, essayText, language)
                _essayEvalState.value = AsyncUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                _essayEvalState.value = AsyncUiState.Error("Essay evaluation timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Essay evaluation failed", e)
                _essayEvalState.value = AsyncUiState.Error(e.localizedMessage ?: "Essay evaluation failed.")
            }
        }
    }

    fun explainWrongMcq(question: String, selectedOption: String, correctOption: String, language: AppLanguage) {
        viewModelScope.launch {
            _wrongMcqState.value = AsyncUiState.Loading
            try {
                val text = aiRepository.explainWrongMcq(question, selectedOption, correctOption, language)
                _wrongMcqState.value = AsyncUiState.Success(text)
            } catch (e: TimeoutCancellationException) {
                _wrongMcqState.value = AsyncUiState.Error("Explanation timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Wrong MCQ AI explain failed", e)
                _wrongMcqState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to generate explanation.")
            }
        }
    }

    fun generateCaDigest(language: AppLanguage) {
        viewModelScope.launch {
            _caDigestState.value = AsyncUiState.Loading
            try {
                val digest = aiRepository.generateCurrentAffairsDigest(language)
                _caDigestState.value = AsyncUiState.Success(digest)
            } catch (e: TimeoutCancellationException) {
                _caDigestState.value = AsyncUiState.Error("Digest generation timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "CA digest failed", e)
                _caDigestState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to generate CA Digest.")
            }
        }
    }

    fun predictPyq(topic: String, examName: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _pyqPredictionState.value = AsyncUiState.Loading
            try {
                val pred = aiRepository.predictPyqTopic(topic.trim(), examName)
                _pyqPredictionState.value = AsyncUiState.Success(pred)
            } catch (e: TimeoutCancellationException) {
                _pyqPredictionState.value = AsyncUiState.Error("Prediction timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "PYQ prediction failed", e)
                _pyqPredictionState.value = AsyncUiState.Error(e.localizedMessage ?: "Prediction failed.")
            }
        }
    }

    fun generateFlashcardsFromPhoto(bitmap: Bitmap, deckName: String, language: AppLanguage) {
        viewModelScope.launch {
            _photoFlashcardsState.value = AsyncUiState.Loading
            try {
                val cards = aiRepository.generateFlashcardsFromPhoto(bitmap, deckName, language)
                _photoFlashcardsState.value = AsyncUiState.Success(cards)
            } catch (e: TimeoutCancellationException) {
                _photoFlashcardsState.value = AsyncUiState.Error("Flashcard extraction timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Photo flashcard generation failed", e)
                _photoFlashcardsState.value = AsyncUiState.Error(e.localizedMessage ?: "Could not extract flashcards.")
            }
        }
    }

    fun resetPhotoFlashcardsState() {
        _photoFlashcardsState.value = AsyncUiState.Idle
    }

    fun startInterview(examName: String, language: AppLanguage) {
        _interviewHistory.value = emptyList()
        _interviewQuestionNum.value = 1
        viewModelScope.launch {
            _interviewState.value = AsyncUiState.Loading
            try {
                val reply = aiRepository.runInterviewBoardTurn(examName, 1, emptyList(), null, language)
                _interviewHistory.value = listOf("Board" to reply)
                _interviewState.value = AsyncUiState.Success(reply)
            } catch (e: TimeoutCancellationException) {
                _interviewState.value = AsyncUiState.Error("Interview board timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Interview start failed", e)
                _interviewState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to start interview.")
            }
        }
    }

    fun submitInterviewAnswer(examName: String, answer: String, language: AppLanguage) {
        if (answer.isBlank()) return
        val nextNum = _interviewQuestionNum.value + 1
        val updatedHistory = _interviewHistory.value + ("Candidate" to answer.trim())
        _interviewHistory.value = updatedHistory
        _interviewQuestionNum.value = nextNum
        viewModelScope.launch {
            _interviewState.value = AsyncUiState.Loading
            try {
                val reply = aiRepository.runInterviewBoardTurn(examName, nextNum, updatedHistory, answer.trim(), language)
                _interviewHistory.value = updatedHistory + ("Board" to reply)
                _interviewState.value = AsyncUiState.Success(reply)
            } catch (e: TimeoutCancellationException) {
                _interviewState.value = AsyncUiState.Error("Interview turn timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Interview turn failed", e)
                _interviewState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to evaluate response.")
            }
        }
    }

    fun askCommunityDoubtWithAi(authorName: String, examTag: String, question: String, language: AppLanguage) {
        if (question.trim().length < 3) {
            _communityPostState.value = AsyncUiState.Error("Please write at least 3 characters.")
            return
        }
        viewModelScope.launch {
            _communityPostState.value = AsyncUiState.Loading
            try {
                val aiAns = aiRepository.answerCommunityDoubt(question.trim(), examTag, language)
                val res = firestoreRepository.postDoubt(authorName, examTag, question.trim(), aiAns)
                if (res.isSuccess) {
                    _communityPostState.value = AsyncUiState.Success("Doubt posted with AI Topper Answer!")
                } else {
                    _communityPostState.value = AsyncUiState.Error(
                        res.exceptionOrNull()?.localizedMessage ?: "Failed to post doubt."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _communityPostState.value = AsyncUiState.Error("AI response timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Community doubt failed", e)
                _communityPostState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to post doubt.")
            }
        }
    }
}
