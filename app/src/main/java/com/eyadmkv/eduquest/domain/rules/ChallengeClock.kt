package com.eyadmkv.eduquest.domain.rules

/**
 * The clock a timed attempt runs on, and what happens to it when the learner leaves.
 *
 * The rules are the owner's (DECISIONS D-023, TESTPLAN LRN-007):
 *  - the clock is wall clock: it does not stop when the app goes to the background or the screen
 *    locks. Pausing on background would be an off switch reached by another route;
 *  - if the clock runs out while the app is backgrounded, the attempt resolves on return with the
 *    unanswered questions counted as skipped, the same as running out in the foreground;
 *  - if the process dies mid-attempt, the attempt is discarded: no score, no mastery credit, no
 *    streak, and a fresh attempt starts next time. Nothing is resumed.
 *
 * Backgrounding is normal on a phone, so the penalty for it is losing the attempt, never losing
 * progress. Everything here is expressed against epoch milliseconds rather than a running counter,
 * so the clock is the same clock after a background round trip.
 */
object ChallengeClock {

    /** Remaining seconds for an attempt that started at [startedAtMillis] with [limitSeconds]. */
    fun remainingSeconds(startedAtMillis: Long, limitSeconds: Int, nowMillis: Long): Int {
        require(limitSeconds >= 0) { "limit must not be negative" }
        val elapsedMillis = (nowMillis - startedAtMillis).coerceAtLeast(0L)
        val remaining = limitSeconds - (elapsedMillis / 1000L)
        return remaining.coerceIn(0L, limitSeconds.toLong()).toInt()
    }

    fun elapsedSeconds(startedAtMillis: Long, nowMillis: Long): Int =
        ((nowMillis - startedAtMillis).coerceAtLeast(0L) / 1000L).toInt()

    fun isExpired(startedAtMillis: Long, limitSeconds: Int, nowMillis: Long): Boolean =
        remainingSeconds(startedAtMillis, limitSeconds, nowMillis) == 0

    /**
     * True when the attempt has run past its limit, which is the moment a result is recorded and
     * every question left unanswered counts as skipped. A caller checks this on resume as well as
     * on tick, so an attempt whose clock ran out while the app was closed lands on its result
     * rather than reopening mid-question.
     */
    fun shouldFinish(startedAtMillis: Long, limitSeconds: Int, nowMillis: Long): Boolean =
        isExpired(startedAtMillis, limitSeconds, nowMillis)

    /**
     * The instant the attempt's clock runs out. Stored with the attempt so a resumed attempt has
     * the same deadline it started with, whatever the font scale is by the time it resumes.
     */
    fun deadlineMillis(startedAtMillis: Long, limitSeconds: Int): Long =
        startedAtMillis + limitSeconds * 1000L
}
