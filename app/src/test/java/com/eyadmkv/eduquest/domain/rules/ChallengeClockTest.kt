package com.eyadmkv.eduquest.domain.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The timed attempt's clock across the things that interrupt it: the app going to the background,
 * the screen locking, the process being killed and the attempt being resumed later (LRN-007).
 */
class ChallengeClockTest {

    private val start = 1_000_000L

    @Test
    fun theClockCountsDownInWallClockTime() {
        assertEquals(300, ChallengeClock.remainingSeconds(start, 300, start))
        assertEquals(299, ChallengeClock.remainingSeconds(start, 300, start + 1_000))
        assertEquals(150, ChallengeClock.remainingSeconds(start, 300, start + 150_000))
        assertEquals(0, ChallengeClock.remainingSeconds(start, 300, start + 300_000))
    }

    @Test
    fun timeSpentInTheBackgroundStillCounts() {
        // Two minutes away with the app closed: the same two minutes are gone from the clock.
        val back = start + 120_000
        assertEquals(180, ChallengeClock.remainingSeconds(start, 300, back))
        assertFalse(ChallengeClock.shouldFinish(start, 300, back))
    }

    @Test
    fun anAttemptWhoseClockRanOutWhileAwayFinishesOnReturn() {
        val back = start + 400_000
        assertEquals(0, ChallengeClock.remainingSeconds(start, 300, back))
        assertTrue(ChallengeClock.shouldFinish(start, 300, back))
        assertEquals("elapsed is not clamped, so a result can say how long it really took", 400, ChallengeClock.elapsedSeconds(start, back))
    }

    @Test
    fun aClockThatJumpsBackwardsDoesNotCreateTime() {
        val earlier = start - 60_000
        assertEquals(300, ChallengeClock.remainingSeconds(start, 300, earlier))
        assertEquals(0, ChallengeClock.elapsedSeconds(start, earlier))
    }

    @Test
    fun theDeadlineIsFixedWhenTheAttemptStarts() {
        val deadline = ChallengeClock.deadlineMillis(start, 450)
        assertEquals(start + 450_000, deadline)
        assertTrue(ChallengeClock.shouldFinish(start, 450, deadline))
        assertFalse(ChallengeClock.shouldFinish(start, 450, deadline - 1))
    }

    @Test
    fun extendedAttemptsGetTheLongerDeadline() {
        val normal = ChallengeClock.deadlineMillis(start, ChallengeRules.limitSeconds(1.0f))
        val extended = ChallengeClock.deadlineMillis(start, ChallengeRules.limitSeconds(2.0f))
        assertEquals(start + 300_000, normal)
        assertEquals(start + 450_000, extended)
    }
}
