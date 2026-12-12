package com.eyadmkv.eduquest.data.repository

import com.eyadmkv.eduquest.core.time.AppClock
import com.eyadmkv.eduquest.data.db.AttemptEntity
import com.eyadmkv.eduquest.data.db.ContentDao
import com.eyadmkv.eduquest.data.db.LessonCompletionEntity
import com.eyadmkv.eduquest.data.db.PracticeSessionEntity
import com.eyadmkv.eduquest.data.db.ChallengeAttemptEntity
import com.eyadmkv.eduquest.data.db.LessonEntity
import com.eyadmkv.eduquest.data.db.ProgressDao
import com.eyadmkv.eduquest.domain.rules.ChallengeRules
import com.eyadmkv.eduquest.data.db.ProgressEventEntity
import com.eyadmkv.eduquest.domain.model.AnswerFeedback
import com.eyadmkv.eduquest.domain.model.LessonProgress
import com.eyadmkv.eduquest.domain.model.LessonStatus
import com.eyadmkv.eduquest.domain.model.LocalizedText
import com.eyadmkv.eduquest.domain.model.PracticeDay
import com.eyadmkv.eduquest.domain.model.ProgressSummary
import com.eyadmkv.eduquest.domain.model.Question
import com.eyadmkv.eduquest.domain.model.ReviewRuleDefaults
import com.eyadmkv.eduquest.domain.model.Score
import com.eyadmkv.eduquest.domain.model.SessionStatus
import com.eyadmkv.eduquest.domain.model.TopicProgress
import com.eyadmkv.eduquest.domain.rules.ProgressionRules
import com.eyadmkv.eduquest.domain.rules.ReviewSuggestionRules
import com.eyadmkv.eduquest.domain.rules.ScoringRules
import com.eyadmkv.eduquest.domain.rules.XpAwarder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface SubmitOutcome {
    data class Recorded(val feedback: AnswerFeedback, val attemptIndex: Int) : SubmitOutcome

    /** The question was already answered in this session; nothing new was written. */
    data class AlreadyAnswered(val feedback: AnswerFeedback) : SubmitOutcome

    data class Rejected(val reason: String) : SubmitOutcome
}

/**
 * Learner progress: practice sessions, attempts, completions, and the summary screens.
 *
 * Every write is idempotent at the storage layer (unique index on session + question), and
 * every read is derived from recorded rows. Nothing on a progress screen is computed from
 * anything other than what the learner actually did.
 */
class ProgressRepository(
    private val progressDao: ProgressDao,
    private val contentDao: ContentDao,
    private val clock: AppClock,
    private val xpAwarder: XpAwarder = XpAwarder(),
) {

    /**
     * Whether a topic's timed challenge is open, and how far along it is.
     *
     * The gate is the reviewed question count against the draw size (D-020): a challenge that
     * draws ten questions cannot open on a pool of eight. The pool is what the draw selects from,
     * so the screen can say how many questions it will choose between.
     */
    fun challengeGate(unitId: String): Flow<ChallengeGate> =
        progressDao.reviewedQuestionCountInTopic(unitId).map { reviewed ->
            ChallengeGate(
                unitId = unitId,
                reviewedQuestions = reviewed,
                needed = ChallengeRules.UNLOCK_REVIEWED_QUESTIONS,
            )
        }

    /**
     * Whether a topic's mastery check is open (D-021). Mastery waits for every lesson in the topic
     * to be finished, so the challenge can draw on all of them rather than on whichever lessons
     * happen to be done.
     */
    fun masteryGate(unitId: String, totalLessons: Int): Flow<MasteryGate> =
        progressDao.completedLessonCountInUnit(unitId).map { finished ->
            MasteryGate(unitId = unitId, finishedLessons = finished, totalLessons = totalLessons)
        }

    /** The topic's lesson rows, for the locked screen that lists what is left in the reader's locale. */
    fun lessonsInUnit(unitId: String): Flow<List<LessonEntity>> = progressDao.lessonsInUnit(unitId)

    /** Whether this topic has ever been mastered. Mastery is kept, so this only ever grows. */
    fun masteryKept(unitId: String): Flow<Boolean> =
        progressDao.masteryCountForTopic(unitId).map { it > 0 }

    /** Finished attempts on one topic, newest first, for the mastery figure on the entry screen. */
    fun challengeAttempts(unitId: String, kind: String): Flow<List<ChallengeAttemptEntity>> =
        progressDao.challengeAttemptsForTopic(unitId).map { rows -> rows.filter { it.kind == kind } }

    /** Records a finished attempt. Only finished attempts are written (D-023). */
    suspend fun recordChallengeAttempt(attempt: ChallengeAttemptEntity) {
        progressDao.insertChallengeAttempt(attempt)
    }

    /** The pool a timed challenge draws from, in the order the draw uses. */
    fun challengePool(unitId: String): Flow<List<String>> =
        progressDao.reviewedQuestionIdsInTopic(unitId)

    suspend fun startSession(quizId: String, lessonId: String, subjectId: String, questionCount: Int): PracticeSessionEntity {
        // A session left open by a crash is abandoned rather than resumed, so a learner never
        // lands mid-quiz with no idea why.
        progressDao.latestUnfinishedSession()?.let { stale ->
            if (stale.quizId != quizId) {
                progressDao.upsertSession(stale.copy(status = SessionStatus.ABANDONED.name))
            }
        }
        val session = PracticeSessionEntity(
            id = UUID.randomUUID().toString(),
            quizId = quizId,
            lessonId = lessonId,
            subjectId = subjectId,
            startedAt = clock.nowMillis(),
            completedAt = null,
            questionCount = questionCount,
            correctCount = 0,
            status = SessionStatus.IN_PROGRESS.name,
        )
        progressDao.upsertSession(session)
        return session
    }

    suspend fun session(sessionId: String): PracticeSessionEntity? = progressDao.session(sessionId)

    /**
     * XP this practice earned, not the running total. The two are different facts and the result
     * screen shows both, because a learner reading "3 of 4 correct" beside a lifetime balance
     * would read the balance as this practice's reward.
     */
    suspend fun xpEarnedInSession(sessionId: String): Int {
        val session = progressDao.session(sessionId) ?: return 0
        return progressDao.xpBetween(session.startedAt, session.completedAt ?: Long.MAX_VALUE)
    }

    suspend fun submitAnswer(
        sessionId: String,
        quizId: String,
        lessonId: String,
        subjectId: String,
        unitId: String?,
        contentVersion: String,
        question: Question,
        selectedOptionId: String?,
    ): SubmitOutcome = withContext(Dispatchers.IO) {
        if (!ScoringRules.isValidSelection(question, selectedOptionId)) {
            return@withContext SubmitOutcome.Rejected("The selected answer does not belong to this question.")
        }
        val existing = progressDao.attemptCount(sessionId, question.id)
        if (existing > 0) {
            return@withContext SubmitOutcome.AlreadyAnswered(feedbackFor(question, selectedOptionId!!))
        }

        val priorAttempts = progressDao.totalAttemptsForQuestion(question.id)
        val isCorrect = ScoringRules.isCorrect(question, selectedOptionId)
        val now = clock.nowMillis()
        val attempt = AttemptEntity(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            questionId = question.id,
            quizId = quizId,
            lessonId = lessonId,
            subjectId = subjectId,
            unitId = unitId,
            selectedOptionId = selectedOptionId!!,
            isCorrect = isCorrect,
            answeredAt = now,
            localDate = clock.localDateOf(now).toString(),
            contentVersion = contentVersion,
            attemptIndex = priorAttempts + 1,
        )
        val award = if (isCorrect) {
            xpAwarder.forCorrectAnswer(
                questionId = question.id,
                lessonId = lessonId,
                quizId = quizId,
                isFirstAttemptForQuestion = priorAttempts == 0,
                attemptIndex = priorAttempts + 1,
            )
        } else {
            null
        }
        // The attempt and its XP land together or not at all, so a kill between them can never
        // leave an answered question that was never paid for.
        val rowId = progressDao.recordAttemptAndAward(
            attempt = attempt,
            event = award?.let { a ->
                ProgressEventEntity(
                    eventId = a.eventId,
                    type = a.type.name,
                    sourceId = a.sourceId,
                    xpDelta = a.xpDelta,
                    rulesVersion = a.rulesVersion,
                    occurredAt = now,
                    localDate = clock.localDateOf(now).toString(),
                )
            },
        )
        if (rowId == -1L) {
            // Lost a race with a second tap: the first write stands.
            return@withContext SubmitOutcome.AlreadyAnswered(feedbackFor(question, selectedOptionId))
        }

        SubmitOutcome.Recorded(feedbackFor(question, selectedOptionId), attemptIndex = priorAttempts + 1)
    }

    private fun feedbackFor(question: Question, selectedOptionId: String) = AnswerFeedback(
        questionId = question.id,
        selectedOptionId = selectedOptionId,
        isCorrect = ScoringRules.isCorrect(question, selectedOptionId),
        correctOptionIds = question.correctOptionIds,
        explanation = question.explanation?.takeIf { it.en.isNotBlank() || it.ar.isNotBlank() || it.arz.isNotBlank() },
    )

    suspend fun completeSession(sessionId: String, score: Score) {
        val session = progressDao.session(sessionId) ?: return
        if (session.status == SessionStatus.COMPLETED.name) return
        progressDao.upsertSession(
            session.copy(
                completedAt = clock.nowMillis(),
                correctCount = score.correct,
                questionCount = score.total,
                status = SessionStatus.COMPLETED.name,
            ),
        )
    }

    suspend fun markLessonCompleted(lessonId: String) {
        val now = clock.nowMillis()
        val existing = progressDao.completion(lessonId)
        val completion = if (existing == null) {
            LessonCompletionEntity(lessonId = lessonId, firstCompletedAt = now, lastCompletedAt = now, completionCount = 1)
        } else {
            existing.copy(lastCompletedAt = now, completionCount = existing.completionCount + 1)
        }
        // A first completion and its 20 XP are one write. A replay writes the new timestamp and
        // earns nothing, which is the owner's rule.
        val award = if (existing == null) xpAwarder.forLessonCompletion(lessonId) else null
        progressDao.recordCompletionAndAward(
            completion = completion,
            event = award?.let { a ->
                ProgressEventEntity(
                    eventId = a.eventId,
                    type = a.type.name,
                    sourceId = a.sourceId,
                    xpDelta = a.xpDelta,
                    rulesVersion = a.rulesVersion,
                    occurredAt = now,
                    localDate = clock.localDateOf(now).toString(),
                )
            },
        )
    }

    fun attemptsForSession(sessionId: String): Flow<List<com.eyadmkv.eduquest.domain.model.Attempt>> =
        progressDao.attemptsForSession(sessionId).map { rows -> rows.map { it.toDomain() } }

    fun lessonProgress(): Flow<Map<String, LessonProgress>> =
        combine(progressDao.lessonAttempts(), progressDao.completions()) { attempts, completions ->
            val byLesson = attempts.associateBy { it.lessonId }
            val completed = completions.associateBy { it.lessonId }
            val ids = byLesson.keys + completed.keys
            ids.associateWith { lessonId ->
                val stats = byLesson[lessonId]
                val isCompleted = completed.containsKey(lessonId)
                LessonProgress(
                    lessonId = lessonId,
                    status = when {
                        isCompleted -> LessonStatus.COMPLETED
                        (stats?.attempts ?: 0) > 0 -> LessonStatus.IN_PROGRESS
                        else -> LessonStatus.NOT_STARTED
                    },
                    attempts = stats?.attempts ?: 0,
                    correct = stats?.correct ?: 0,
                    lastAttemptAt = stats?.lastAttemptAt,
                )
            }
        }

    fun completedLessonCount(): Flow<Int> = progressDao.completions().map { it.size }

    fun totalXp(): Flow<Int> = progressDao.totalXp()

    fun recentEvents(limit: Int = 20) = progressDao.recentEvents(limit)

    /**
     * Builds the progress summary for one grade.
     *
     * [gradeId] scopes topics to the learner's current grade; a null grade yields an empty
     * summary rather than a global one, because "progress" only means something in the context
     * of a grade's subjects.
     */
    fun summary(gradeId: String?): Flow<ProgressSummary> {
        if (gradeId == null) {
            return kotlinx.coroutines.flow.flowOf(
                ProgressSummary(0, 0, 0, 0, 0, 0, emptyList(), emptyList(), emptyList()),
            )
        }
        val since = clock.nowMillis() - ReviewRuleDefaults.WINDOW_DAYS * 86_400_000L

        val countsFlow = combine(
            progressDao.totalAttempts(),
            progressDao.totalCorrect(),
            progressDao.activeDayCount(),
            progressDao.completedSessionCount(),
            // combine takes five flows, so the completion facts travel as one pair.
            combine(progressDao.completions(), progressDao.perfectSessionCount()) { completions, perfect ->
                completions to perfect
            },
        ) { attempts, correct, activeDays, sessions, completionFacts ->
            val (completions, perfectSessions) = completionFacts
            SummaryCounts(
                attempts = attempts,
                correct = correct,
                activeDays = activeDays,
                sessions = sessions,
                lessonsCompleted = completions.size,
                perfectQuizzes = perfectSessions,
                completionDays = completions.map { clock.localDateOf(it.firstCompletedAt) },
            )
        }

        val topicsFlow = combine(
            progressDao.dailyAttemptsSince(since),
            progressDao.unitAttemptsSince(since),
            contentDao.unitsForGrade(gradeId),
            contentDao.subjectsForGrade(gradeId),
            kotlinx.coroutines.flow.flow { emit(contentDao.questionCountsByUnit()) },
        ) { daily, unitStats, units, subjects, questionCounts ->
            SummaryTopics(daily, unitStats, units, subjects, questionCounts)
        }

        return combine(countsFlow, topicsFlow) { counts, topics -> buildSummary(counts, topics) }
    }

    private data class SummaryCounts(
        val attempts: Int,
        val correct: Int,
        val activeDays: Int,
        val sessions: Int,
        val lessonsCompleted: Int,
        val perfectQuizzes: Int = 0,
        val completionDays: List<java.time.LocalDate> = emptyList(),
    )

    private data class SummaryTopics(
        val daily: List<com.eyadmkv.eduquest.data.db.DailyAttemptStats>,
        val unitStats: List<com.eyadmkv.eduquest.data.db.UnitAttemptStats>,
        val units: List<com.eyadmkv.eduquest.data.db.UnitEntity>,
        val subjects: List<com.eyadmkv.eduquest.data.db.SubjectEntity>,
        val questionCounts: List<com.eyadmkv.eduquest.data.db.UnitQuestionCount>,
    )

    private fun buildSummary(counts: SummaryCounts, topics: SummaryTopics): ProgressSummary {
        val subjectTitles = topics.subjects.associate { it.id to LocalizedText(it.titleEn, it.titleAr, it.titleArz) }
        val unitById = topics.units.associateBy { it.id }
        val countByUnit = topics.questionCounts.associate { it.unitId to it.count }

        val topicProgress = topics.unitStats.mapNotNull { stats ->
            val unit = stats.unitId?.let { unitById[it] } ?: return@mapNotNull null
            TopicProgress(
                unitId = unit.id,
                subjectId = unit.subjectId,
                title = LocalizedText(unit.titleEn, unit.titleAr, unit.titleArz),
                subjectTitle = subjectTitles[unit.subjectId] ?: LocalizedText.EMPTY,
                questionsAnswered = stats.attempts,
                correctAnswers = stats.correct,
                distinctQuestionsPractised = stats.distinctQuestions,
                questionsAvailable = countByUnit[unit.id] ?: 0,
                lastAttemptAt = stats.lastAttemptAt,
            )
        }.sortedByDescending { it.lastAttemptAt ?: 0L }

        return ProgressSummary(
            lessonsCompleted = counts.lessonsCompleted,
            lessonsStarted = 0,
            questionsAnswered = counts.attempts,
            correctAnswers = counts.correct,
            sessionsCompleted = counts.sessions,
            activeDays = counts.activeDays,
            practiceDays = topics.daily.map { PracticeDay(it.localDate, it.attempts, it.correct) },
            topics = topicProgress,
            reviewSuggestions = ReviewSuggestionRules.suggestions(topicProgress),
            perfectQuizzes = counts.perfectQuizzes,
            currentStreak = ProgressionRules.streakPolicy
                .currentRun(counts.completionDays, clock.localDateOf(clock.nowMillis())) ?: 0,
        )
    }

    /** True when reward rules are still awaiting an owner decision. Drives the honest UI state. */
    fun rewardRulesApproved(): Boolean = ProgressionRules.xpRules.isApproved && ProgressionRules.levelCurve.isApproved
}

/**
 * A topic's challenge gate: how many of its questions the learner has reviewed, and how many the
 * gate asks for. The screen states both, so a locked challenge says what would open it.
 */
data class ChallengeGate(
    val unitId: String,
    val reviewedQuestions: Int,
    val needed: Int,
) {
    val unlocked: Boolean get() = reviewedQuestions >= needed
    val remaining: Int get() = (needed - reviewedQuestions).coerceAtLeast(0)
}

/** A topic's mastery gate: lessons finished against the topic's lessons (D-021). */
data class MasteryGate(
    val unitId: String,
    val finishedLessons: Int,
    val totalLessons: Int,
) {
    val unlocked: Boolean get() = ChallengeRules.masteryUnlocked(finishedLessons, totalLessons)
    val remaining: Int get() = (totalLessons - finishedLessons).coerceAtLeast(0)
}
