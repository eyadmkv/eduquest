package com.eyadmkv.eduquest.domain.rules

/**
 * Rules for the two challenge kinds: a timed challenge on a topic, and a topic mastery check.
 *
 * Deterministic and free of Android types, so the gates, the draw and the clock can be unit
 * tested without a device. The numbers here are owner decisions recorded in DECISIONS.md:
 * D-020 (a timed challenge unlocks at ten reviewed questions, which is also the draw size, and
 * draws vary between attempts when the pool is larger), D-021 (mastery opens after the topic's
 * lessons) and D-022 (extra time is automatic at 1.5x when the system font scale is at or above
 * 1.5x, with no toggle).
 */
object ChallengeRules {

    /** Questions a topic must have reviewed before a timed challenge opens. Equals [DRAW_SIZE]. */
    const val UNLOCK_REVIEWED_QUESTIONS = 10

    /** Questions one timed challenge draws. */
    const val DRAW_SIZE = 10

    /** Questions one mastery check draws. */
    const val MASTERY_DRAW_SIZE = 10

    /** Correct answers that pass a mastery check out of [MASTERY_DRAW_SIZE]. Owner's number, D-021. */
    const val MASTERY_PASS_CORRECT = 7

    /** Base limit for a timed challenge, in seconds. The owner's number, not a guess. */
    const val BASE_LIMIT_SECONDS = 300

    /** The font scale at which extra time applies, and the factor it applies. */
    const val EXTENDED_TIME_MIN_SCALE = 1.5f
    const val EXTENDED_TIME_FACTOR = 1.5f

    /**
     * A timed challenge opens at the draw size. A challenge that draws ten cannot open on a
     * pool of eight, because the draw could never be filled.
     */
    fun timedChallengeUnlocked(reviewedQuestions: Int): Boolean =
        reviewedQuestions >= UNLOCK_REVIEWED_QUESTIONS

    /**
     * Mastery opens when every lesson in the topic is finished. [finishedLessons] counts the
     * topic's lessons the learner has completed, [totalLessons] the topic's lessons.
     */
    fun masteryUnlocked(finishedLessons: Int, totalLessons: Int): Boolean =
        totalLessons > 0 && finishedLessons >= totalLessons

    /**
     * A mastery check passes at seven of ten, the owner's number (D-021). A topic whose pool is
     * smaller than the draw size is checked on what it has, and the same seven-in-ten share decides
     * it: six questions need five, five need four. Without this a six-question topic could never be
     * mastered, which is not a rule the owner made, it is arithmetic he never saw.
     */
    fun masteryMet(correct: Int, total: Int): Boolean =
        total > 0 && correct.toLong() * MASTERY_DRAW_SIZE >= total.toLong() * MASTERY_PASS_CORRECT

    /**
     * The number of correct answers that passes a mastery check of [total] questions: the owner's
     * seven-in-ten share, rounded up, so a learner is told the figure rather than left to find it.
     */
    fun masteryPassMark(total: Int): Int =
        if (total <= 0) 0 else (total * MASTERY_PASS_CORRECT + MASTERY_DRAW_SIZE - 1) / MASTERY_DRAW_SIZE

    /** How many questions a run of [kind] actually asks, given a pool of [poolSize]. */
    fun drawSize(poolSize: Int, wanted: Int = MASTERY_DRAW_SIZE): Int = minOf(poolSize, wanted)

    /** The limit a run gets, given the font scale in force when it starts. */
    fun limitSeconds(fontScale: Float): Int =
        if (fontScale >= EXTENDED_TIME_MIN_SCALE) {
            Math.round(BASE_LIMIT_SECONDS * EXTENDED_TIME_FACTOR)
        } else {
            BASE_LIMIT_SECONDS
        }

    /** True when a run at this font scale is on extended time, so the screen can say so. */
    fun isExtendedTime(fontScale: Float): Boolean = fontScale >= EXTENDED_TIME_MIN_SCALE

    /**
     * The questions one attempt draws.
     *
     * When the pool is no larger than the draw, the whole pool is used. When it is larger, the
     * draw varies between attempts rather than repeating the same questions: [attemptIndex]
     * rotates the pool and the result is still deterministic for a given pool and attempt, so a
     * test can assert it and two attempts do not show the same ten.
     */
    fun draw(pool: List<String>, attemptIndex: Int, size: Int = DRAW_SIZE): List<String> {
        require(size > 0) { "size must be positive" }
        if (pool.isEmpty()) return emptyList()
        val ordered = pool.distinct()
        if (ordered.size <= size) return ordered
        val offset = Math.floorMod(attemptIndex, ordered.size)
        return (ordered + ordered).subList(offset, offset + size)
    }

    /**
     * The time left, clamped at zero. Elapsed time is what the clock has actually run, which the
     * caller tracks so that time spent with the app in the background is handled by one rule in
     * one place rather than by each screen.
     */
    fun remainingSeconds(limitSeconds: Int, elapsedSeconds: Int): Int =
        (limitSeconds - elapsedSeconds).coerceAtLeast(0)

    fun isExpired(limitSeconds: Int, elapsedSeconds: Int): Boolean =
        remainingSeconds(limitSeconds, elapsedSeconds) == 0
}
