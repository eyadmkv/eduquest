package com.eyadmkv.eduquest.domain.model

import com.eyadmkv.eduquest.domain.rules.ChallengeClock

/** Which kind of challenge an attempt is. The two have different gates and different screens. */
enum class ChallengeKind { TIMED, MASTERY }

/** One answered question inside an attempt. A question is answered at most once. */
data class ChallengeAnswer(
    val questionId: String,
    val selectedOptionId: String,
    val isCorrect: Boolean,
)

/**
 * One attempt at a timed challenge or a mastery check, as a value.
 *
 * The session owns the rules the screens must not each reinvent: a question is answered once, an
 * answer that arrives after the clock has run out is refused rather than recorded, and the result
 * counts every question the learner never reached as skipped. It holds no Android types and no
 * clock of its own, so the lifecycle harness can drive it to any moment in an attempt without a
 * device.
 *
 * The interruption rules are D-023: the clock is wall clock and keeps running in the background,
 * and an attempt whose clock runs out while the app is away resolves on return with the questions
 * left unanswered counted as skipped.
 */
data class ChallengeSession(
    val topicId: String,
    val kind: ChallengeKind,
    val questionIds: List<String>,
    val startedAtMillis: Long,
    val limitSeconds: Int,
    val answers: List<ChallengeAnswer> = emptyList(),
    val finishedAtMillis: Long? = null,
) {
    init {
        require(questionIds.isNotEmpty()) { "a session needs questions" }
        require(questionIds.size == questionIds.distinct().size) { "a session cannot draw a question twice" }
        require(limitSeconds > 0) { "a session needs a positive limit" }
    }

    val total: Int = questionIds.size

    private val answeredIds: Set<String> = answers.map { it.questionId }.toSet()

    fun isAnswered(questionId: String): Boolean = questionId in answeredIds

    fun remainingSeconds(nowMillis: Long): Int =
        ChallengeClock.remainingSeconds(startedAtMillis, limitSeconds, nowMillis)

    fun isExpired(nowMillis: Long): Boolean = finishedAtMillis != null ||
        ChallengeClock.isExpired(startedAtMillis, limitSeconds, nowMillis)

    /** The first question not yet answered, or null when every question has an answer. */
    fun nextQuestionId(): String? = questionIds.firstOrNull { it !in answeredIds }

    /**
     * Records an answer. An answer for a question that is not in this session, a second answer for
     * the same question, or an answer that arrives after the clock ran out changes nothing: the
     * session is returned unchanged so a late tap cannot be scored.
     */
    fun answer(
        questionId: String,
        selectedOptionId: String,
        isCorrect: Boolean,
        nowMillis: Long,
    ): ChallengeSession {
        if (questionId !in questionIds) return this
        if (questionId in answeredIds) return this
        if (isExpired(nowMillis)) return this
        return copy(answers = answers + ChallengeAnswer(questionId, selectedOptionId, isCorrect))
    }

    /**
     * Ends the attempt. [finishedAtMillis] is the moment it ended, which is the deadline when the
     * clock ran out and the moment of the last answer when the learner finished early.
     */
    fun finish(nowMillis: Long): ChallengeSession {
        if (finishedAtMillis != null) return this
        val deadline = ChallengeClock.deadlineMillis(startedAtMillis, limitSeconds)
        return copy(finishedAtMillis = minOf(nowMillis, deadline))
    }

    fun result(nowMillis: Long): ChallengeResult {
        val ended = finishedAtMillis ?: minOf(nowMillis, ChallengeClock.deadlineMillis(startedAtMillis, limitSeconds))
        val correct = answers.count { it.isCorrect }
        val wrong = answers.count { !it.isCorrect }
        return ChallengeResult(
            kind = kind,
            total = total,
            correct = correct,
            wrong = wrong,
            skipped = total - answers.size,
            elapsedSeconds = ChallengeClock.elapsedSeconds(startedAtMillis, ended),
            limitSeconds = limitSeconds,
        )
    }
}

/** The numbers a result screen shows. Correct plus wrong plus skipped always equals the total. */
data class ChallengeResult(
    val kind: ChallengeKind,
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val elapsedSeconds: Int,
    val limitSeconds: Int,
) {
    init {
        require(total > 0) { "a result needs questions" }
        require(correct + wrong + skipped == total) {
            "correct $correct + wrong $wrong + skipped $skipped must equal $total"
        }
    }

    /** Mastery is met when the learner answered the challenge's threshold of questions correctly. */
    fun masteryMet(threshold: Int): Boolean = kind == ChallengeKind.MASTERY && correct >= threshold
}
