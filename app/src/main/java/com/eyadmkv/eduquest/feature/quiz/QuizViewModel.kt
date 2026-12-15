package com.eyadmkv.eduquest.feature.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.data.repository.SubmitOutcome
import com.eyadmkv.eduquest.domain.model.AnswerFeedback
import com.eyadmkv.eduquest.domain.model.Attempt
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.Question
import com.eyadmkv.eduquest.domain.model.Quiz
import com.eyadmkv.eduquest.domain.model.Score
import com.eyadmkv.eduquest.domain.rules.ProgressionRules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QuizState(
    val isLoading: Boolean = true,
    val lesson: Lesson? = null,
    val quiz: Quiz? = null,
    val sessionId: String? = null,
    val questionIndex: Int = 0,
    val selectedOptionId: String? = null,
    val feedback: AnswerFeedback? = null,
    val isSubmitting: Boolean = false,
    val correctCount: Int = 0,
    val answeredIndices: Set<Int> = emptySet(),
    val correctIndices: Set<Int> = emptySet(),
    val contentLocale: String = "en",
    val unavailable: Boolean = false,
    val finished: Boolean = false,
    val unitId: String? = null,
    val hasError: Boolean = false,
) {
    val currentQuestion: Question? = quiz?.questions?.getOrNull(questionIndex)
    val total: Int = quiz?.questions?.size ?: 0
    val canSubmit: Boolean = selectedOptionId != null && feedback == null && !isSubmitting
    val isLastQuestion: Boolean = questionIndex >= total - 1
    val score: Score = Score(correctCount, total)
}

/**
 * Practice session state machine.
 *
 * One submission per question is enforced twice: the UI disables the button while a write is
 * in flight and after feedback arrives, and the repository refuses a second attempt for the
 * same (session, question) at the database level.
 */
class QuizViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(QuizState())
    val state: StateFlow<QuizState> = _state.asStateFlow()

    private var loadedLessonId: String? = null

    fun start(lessonId: String) {
        if (loadedLessonId == lessonId) return
        loadedLessonId = lessonId
        begin(lessonId)
    }

    fun retry() {
        val id = loadedLessonId ?: return
        _state.value = QuizState(isLoading = true)
        begin(id)
    }

    private fun begin(lessonId: String) {
        viewModelScope.launch {
            try {
            com.eyadmkv.eduquest.core.DebugHooks.beforeLoad()
            val detail = container.contentRepository.lessonDetail(lessonId).first()
            if (detail?.quiz == null || detail.quiz.questions.isEmpty()) {
                _state.value = QuizState(isLoading = false, unavailable = true, lesson = detail?.lesson)
                return@launch
            }
            val session = container.progressRepository.startSession(
                quizId = detail.quiz.id,
                lessonId = lessonId,
                subjectId = detail.lesson.subjectId,
                questionCount = detail.quiz.questions.size,
            )
            _state.value = QuizState(
                isLoading = false,
                lesson = detail.lesson,
                quiz = detail.quiz,
                sessionId = session.id,
                contentLocale = AppLanguage.current().contentLocale,
                unitId = detail.lesson.unitId,
            )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = QuizState(isLoading = false, hasError = true)
            }
        }
    }

    fun select(optionId: String) {
        if (_state.value.feedback != null) return
        _state.value = _state.value.copy(selectedOptionId = optionId)
    }

    fun submit() {
        val state = _state.value
        val quiz = state.quiz ?: return
        val question = state.currentQuestion ?: return
        val sessionId = state.sessionId ?: return
        val selected = state.selectedOptionId ?: return
        if (state.feedback != null || state.isSubmitting) return

        _state.value = state.copy(isSubmitting = true)
        viewModelScope.launch {
            val outcome = container.progressRepository.submitAnswer(
                sessionId = sessionId,
                quizId = quiz.id,
                lessonId = state.lesson?.id.orEmpty(),
                subjectId = state.lesson?.subjectId.orEmpty(),
                unitId = state.unitId,
                contentVersion = state.lesson?.contentVersion.orEmpty(),
                question = question,
                selectedOptionId = selected,
            )
            when (outcome) {
                is SubmitOutcome.Recorded -> applyFeedback(outcome.feedback)
                is SubmitOutcome.AlreadyAnswered -> applyFeedback(outcome.feedback)
                is SubmitOutcome.Rejected -> _state.value = _state.value.copy(isSubmitting = false)
            }
        }
    }

    private fun applyFeedback(feedback: AnswerFeedback) {
        _state.value = _state.value.copy(
            isSubmitting = false,
            feedback = feedback,
            answeredIndices = _state.value.answeredIndices + _state.value.questionIndex,
            correctIndices = if (feedback.isCorrect) {
                _state.value.correctIndices + _state.value.questionIndex
            } else {
                _state.value.correctIndices
            },
            correctCount = _state.value.correctCount + if (feedback.isCorrect) 1 else 0,
        )
    }

    fun next(onFinished: (String) -> Unit) {
        val state = _state.value
        if (state.isLastQuestion) {
            viewModelScope.launch {
                container.progressRepository.completeSession(state.sessionId.orEmpty(), state.score)
                _state.value = state.copy(finished = true)
                onFinished(state.sessionId.orEmpty())
            }
        } else {
            _state.value = state.copy(
                questionIndex = state.questionIndex + 1,
                selectedOptionId = null,
                feedback = null,
            )
        }
    }

    // ---- result ----

    private val _result = MutableStateFlow(ResultState())
    val result: StateFlow<ResultState> = _result.asStateFlow()

    fun loadResult(sessionId: String) {
        if (loadedSessionId == sessionId) return
        loadedSessionId = sessionId
        viewModelScope.launch {
            val session = container.progressRepository.session(sessionId)
            if (session == null) {
                _result.value = ResultState(isLoading = false, unavailable = true)
                return@launch
            }
            val attempts = container.progressRepository.attemptsForSession(sessionId).first()
            val xp = container.progressRepository.totalXp().first()
            val detail = container.contentRepository.lessonDetail(session.lessonId).first()
            _result.value = ResultState(
                isLoading = false,
                lessonId = session.lessonId,
                subjectId = detail?.lesson?.subjectId,
                score = Score(session.correctCount, session.questionCount),
                attempts = attempts,
                questions = detail?.quiz?.questions.orEmpty(),
                lessonTitle = detail?.lesson?.title?.resolve(AppLanguage.current().contentLocale).orEmpty(),
                contentLocale = AppLanguage.current().contentLocale,
                totalXp = xp,
                xpEarned = container.progressRepository.xpEarnedInSession(sessionId),
                level = ProgressionRules.levelCurve.levelFor(xp),
                xpIntoLevel = ProgressionRules.levelCurve.xpIntoLevel(xp) ?: 0,
                xpForNextLevel = ProgressionRules.levelCurve.xpForNextLevel(xp),
            )
        }
    }

    private var loadedSessionId: String? = null
}

data class ResultState(
    val isLoading: Boolean = true,
    val lessonId: String? = null,
    /** The subject the practised lesson belongs to, so "back" can land on it. */
    val subjectId: String? = null,
    val lessonTitle: String = "",
    val score: Score = Score(0, 0),
    val attempts: List<Attempt> = emptyList(),
    val questions: List<Question> = emptyList(),
    val contentLocale: String = "en",
    val unavailable: Boolean = false,
    /** Total XP in the ledger after this practice, and the level it puts the learner on. */
    val totalXp: Int = 0,
    /** What this practice earned, as opposed to the running total below it. */
    val xpEarned: Int = 0,
    val level: Int? = null,
    val xpIntoLevel: Int = 0,
    val xpForNextLevel: Int? = null,
) {
    val incorrect: List<Pair<Question, Attempt>> = questions.mapNotNull { question ->
        val attempt = attempts.firstOrNull { it.questionId == question.id } ?: return@mapNotNull null
        if (attempt.isCorrect) null else question to attempt
    }
}
