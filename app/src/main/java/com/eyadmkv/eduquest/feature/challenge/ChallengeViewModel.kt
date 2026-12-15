package com.eyadmkv.eduquest.feature.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.data.db.ChallengeAttemptEntity
import com.eyadmkv.eduquest.domain.model.ChallengeKind
import com.eyadmkv.eduquest.domain.model.ChallengeSession
import com.eyadmkv.eduquest.domain.model.Question
import com.eyadmkv.eduquest.domain.rules.ChallengeClock
import com.eyadmkv.eduquest.domain.rules.ChallengeRules
import com.eyadmkv.eduquest.domain.rules.ScoringRules
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Which of the four screens the challenge is showing. */
enum class ChallengePhase { LOADING, ENTRY, IN_PROGRESS, RESULT, REVIEW, LOCKED, UNAVAILABLE }

data class ChallengeScreenState(
    val phase: ChallengePhase = ChallengePhase.LOADING,
    val ui: ChallengeUiState = ChallengeUiState(),
)

/**
 * One challenge, from the gate to the result.
 *
 * The rules live in `ChallengeRules`, `ChallengeClock` and `ChallengeSession`; this class only
 * moves between the four screens and does the two things a screen cannot: it ticks the clock and
 * it writes the finished attempt. Nothing is written before the attempt finishes, which is the
 * interruption rule (D-023): an attempt whose process died is discarded, not resumed.
 */
class ChallengeViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(ChallengeScreenState())
    val state: StateFlow<ChallengeScreenState> = _state.asStateFlow()

    private var session: ChallengeSession? = null
    private var questions: Map<String, Question> = emptyMap()
    private var languageTag: String = "en"
    private var topicName: String = ""
    private var subjectName: String = ""
    private var ticker: Job? = null
    private var loadedKey: String? = null
    private var attemptCount = 0
    /** The topic's own id, kept beside its display name: attempts and gates key on the id. */
    private var unitId: String = ""
    private var subjectId: String = ""

    /**
     * Loads the gate for one topic and one kind. Called once per screen entry; a second call with
     * the same key is ignored so a recomposition cannot restart a challenge.
     */
    fun load(unitId: String, kind: ChallengeKind, languageTag: String) {
        val key = "$unitId/$kind/$languageTag"
        if (loadedKey == key) return
        loadedKey = key
        this.languageTag = languageTag
        viewModelScope.launch {
            // The topic and its subject are read here rather than passed in, so the screen cannot
            // hand a challenge a name that belongs to another topic.
            val unit = container.contentRepository.unit(unitId).first()
            val subject = unit?.subjectId?.let { container.contentRepository.subject(it).first() }
            val topicName = unit?.title?.resolve(languageTag).orEmpty()
            val subjectName = subject?.title?.resolve(languageTag).orEmpty()
            val totalLessons = container.contentRepository.lessonsForUnit(unitId).first().size
            this@ChallengeViewModel.topicName = topicName
            this@ChallengeViewModel.subjectName = subjectName
            this@ChallengeViewModel.unitId = unitId
            this@ChallengeViewModel.subjectId = unit?.subjectId.orEmpty()
            val base = ChallengeUiState(
                kind = kind,
                topicName = topicName,
                subjectName = subjectName,
                questionCount = if (kind == ChallengeKind.TIMED) ChallengeRules.DRAW_SIZE else ChallengeRules.MASTERY_DRAW_SIZE,
                limitSeconds = ChallengeRules.BASE_LIMIT_SECONDS,
            )
            if (kind == ChallengeKind.TIMED) {
                val gate = container.progressRepository.challengeGate(unitId).first()
                val pool = container.progressRepository.challengePool(unitId).first()
                questions = questionsFor(unitId, pool.toSet())
                val ready = gate.unlocked && questions.size >= ChallengeRules.DRAW_SIZE
                _state.value = ChallengeScreenState(
                    phase = if (ready) ChallengePhase.ENTRY else ChallengePhase.LOCKED,
                    ui = base.copy(reviewedQuestions = gate.reviewedQuestions, neededQuestions = gate.needed),
                )
            } else {
                val gate = container.progressRepository.masteryGate(unitId, totalLessons).first()
                val lessons = container.contentRepository.lessonsForUnit(unitId).first()
                val pool = questionsFor(unitId, null)
                questions = pool
                val ready = gate.unlocked && pool.isNotEmpty()
                // What the learner has actually shown on this topic so far: the best finished
                // mastery run, as a share of the questions it asked. Null, not zero, when no run
                // has happened yet, so the screen can say that instead of printing an empty 0%.
                val best = container.progressRepository
                    .challengeAttempts(unitId, ChallengeKind.MASTERY.name)
                    .first()
                    .filter { it.questionCount > 0 }
                    .maxOfOrNull { (it.correctCount * 100) / it.questionCount }
                val asked = ChallengeRules.drawSize(pool.size, ChallengeRules.MASTERY_DRAW_SIZE)
                _state.value = ChallengeScreenState(
                    phase = if (ready) ChallengePhase.ENTRY else ChallengePhase.LOCKED,
                    ui = base.copy(
                        questionCount = asked,
                        masteryPassMark = ChallengeRules.masteryPassMark(asked),
                        finishedLessons = gate.finishedLessons,
                        totalLessons = gate.totalLessons,
                        lessonTitles = lessons.map { it.title.resolve(languageTag) },
                        reviewedQuestions = pool.size,
                        neededQuestions = ChallengeRules.MASTERY_DRAW_SIZE,
                        masteryPercent = best,
                    ),
                )
            }
        }
    }

    /**
     * The questions a challenge can draw from: the topic's own questions, restricted to the ids
     * the learner has already met when [reviewedIds] is given. A challenge never asks a question
     * the learner has not seen before, which is what "reviewed" buys.
     */
    private suspend fun questionsFor(unitId: String, reviewedIds: Set<String>?): Map<String, Question> {
        val lessons = container.contentRepository.lessonsForUnit(unitId).first()
        val found = LinkedHashMap<String, Question>()
        lessons.forEach { lesson ->
            val detail = container.contentRepository.lessonDetail(lesson.id).first() ?: return@forEach
            detail.quiz?.questions?.forEach { question ->
                if (reviewedIds == null || question.id in reviewedIds) found[question.id] = question
            }
        }
        return found
    }

    /** Starts an attempt. [fontScale] decides whether the run gets extra time (D-022). */
    fun start(fontScale: Float) {
        val ui = _state.value.ui
        val pool = questions.keys.sorted()
        if (pool.isEmpty()) return
        // A topic with fewer questions than the draw size is challenged on the questions it has.
        // Returning here instead is what made the start button do nothing on a topic with six
        // questions: the entry screen appeared, the tap was accepted, and nothing moved.
        val wanted = if (ui.kind == ChallengeKind.TIMED) ChallengeRules.DRAW_SIZE else ChallengeRules.MASTERY_DRAW_SIZE
        val size = ChallengeRules.drawSize(pool.size, wanted)
        val drawn = ChallengeRules.draw(pool, attemptCount, size)
        if (drawn.isEmpty()) return
        val limit = ChallengeRules.limitSeconds(fontScale)
        val session = ChallengeSession(
            topicId = ui.topicName,
            kind = ui.kind,
            questionIds = drawn,
            startedAtMillis = container.clock.nowMillis(),
            limitSeconds = limit,
        )
        this.session = session
        _state.value = ChallengeScreenState(
            phase = ChallengePhase.IN_PROGRESS,
            ui = ui.copy(
                questionCount = drawn.size,
                limitSeconds = limit,
                extendedTime = ChallengeRules.isExtendedTime(fontScale),
                remainingSeconds = limit,
                questionNumber = 1,
            ).withQuestion(drawn.first(), questions, 1, languageTag),
        )
        startTicking()
    }

    fun select(optionId: String) {
        val ui = _state.value.ui
        _state.value = _state.value.copy(ui = ui.copy(selectedOptionId = optionId))
    }

    /** Records the answer for the question on screen and moves on, or finishes on the last one. */
    fun next() {
        val current = session ?: return
        val ui = _state.value.ui
        val questionId = current.questionIds.getOrNull(ui.questionNumber - 1) ?: return
        val selected = ui.selectedOptionId ?: return
        val question = questions[questionId] ?: return
        val answered = current.answer(
            questionId = questionId,
            selectedOptionId = selected,
            isCorrect = ScoringRules.isCorrect(question, selected),
            nowMillis = container.clock.nowMillis(),
        )
        session = answered
        val nextIndex = answered.questionIds.indexOfFirst { !answered.isAnswered(it) }
        if (nextIndex == -1) {
            finish()
        } else {
            _state.value = _state.value.copy(
                ui = _state.value.ui.copy(
                    questionNumber = nextIndex + 1,
                    selectedOptionId = null,
                ).withQuestion(answered.questionIds[nextIndex], questions, nextIndex + 1, languageTag),
            )
        }
    }

    /** Ends the attempt now, records it, and shows the result. */
    fun finish() {
        val current = session ?: return
        ticker?.cancel()
        val now = container.clock.nowMillis()
        val ended = current.finish(now)
        session = ended
        attemptCount += 1
        val result = ended.result(now)
        _state.value = _state.value.copy(
            phase = ChallengePhase.RESULT,
            ui = _state.value.ui.copy(result = result, remainingSeconds = 0),
        )
        viewModelScope.launch {
            container.progressRepository.recordChallengeAttempt(
                ChallengeAttemptEntity(
                    id = UUID.randomUUID().toString(),
                    unitId = this@ChallengeViewModel.unitId,
                    subjectId = this@ChallengeViewModel.subjectId,
                    kind = result.kind.name,
                    startedAt = ended.startedAtMillis,
                    finishedAt = ended.finishedAtMillis ?: now,
                    limitSeconds = result.limitSeconds,
                    elapsedSeconds = result.elapsedSeconds,
                    questionCount = result.total,
                    correctCount = result.correct,
                    wrongCount = result.wrong,
                    skippedCount = result.skipped,
                    masteryMet = result.kind == ChallengeKind.MASTERY &&
                        ChallengeRules.masteryMet(result.correct, result.total),
                ),
            )
        }
    }

    /**
     * The attempt, question by question: what the learner picked and what the right answer was.
     *
     * The result screen's own list is a score; this is the review behind it, built from the
     * session's own answers so it cannot disagree with the result it came from.
     */
    fun review() {
        val ended = session ?: return
        _state.value = _state.value.copy(
            phase = ChallengePhase.REVIEW,
            ui = _state.value.ui.copy(
                review = challengeReview(
                    session = ended,
                    questions = questions,
                    contentLocale = com.eyadmkv.eduquest.core.localization.AppLanguage.current().contentLocale,
                ),
            ),
        )
    }

    /** Back to the result the review was opened from, with the attempt still in hand. */
    fun backToResult() {
        if (_state.value.phase != ChallengePhase.REVIEW) return
        _state.value = _state.value.copy(phase = ChallengePhase.RESULT)
    }

    /** Back to the entry screen for a fresh attempt, with the same gate and the same pool. */
    fun again() {
        val ui = _state.value.ui
        session = null
        _state.value = ChallengeScreenState(
            phase = ChallengePhase.ENTRY,
            ui = ui.copy(
                result = null,
                questionNumber = 0,
                selectedOptionId = null,
                remainingSeconds = ui.limitSeconds,
            ),
        )
    }

    private fun startTicking() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (true) {
                val current = session ?: break
                val now = container.clock.nowMillis()
                val remaining = ChallengeClock.remainingSeconds(current.startedAtMillis, current.limitSeconds, now)
                _state.value = _state.value.copy(ui = _state.value.ui.copy(remainingSeconds = remaining))
                if (ChallengeClock.shouldFinish(current.startedAtMillis, current.limitSeconds, now)) {
                    finish()
                    break
                }
                delay(TICK_MILLIS)
            }
        }
    }

    override fun onCleared() {
        ticker?.cancel()
        super.onCleared()
    }

    private companion object {
        const val TICK_MILLIS = 1_000L

    }
}

private fun ChallengeUiState.withQuestion(
    questionId: String,
    questions: Map<String, Question>,
    number: Int,
    languageTag: String,
): ChallengeUiState {
    val question = questions[questionId] ?: return this
    return copy(
        questionNumber = number,
        prompt = question.prompt.resolve(languageTag),
        options = question.options.map { ChallengeOptionUi(it.id, it.text.resolve(languageTag)) },
        selectedOptionId = null,
    )
}
