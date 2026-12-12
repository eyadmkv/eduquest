package com.eyadmkv.eduquest.domain.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The challenge gates, the draw and the clock. These are the rules the mockups promise the
 * learner, so they are asserted here rather than inferred from a screen.
 */
class ChallengeRulesTest {

    @Test
    fun aTimedChallengeCannotOpenBelowItsDrawSize() {
        assertFalse(ChallengeRules.timedChallengeUnlocked(0))
        assertFalse(ChallengeRules.timedChallengeUnlocked(9))
        assertTrue(ChallengeRules.timedChallengeUnlocked(10))
        assertTrue(ChallengeRules.timedChallengeUnlocked(11))
        assertEquals(
            "the unlock count and the draw size are the same decision (D-020)",
            ChallengeRules.DRAW_SIZE,
            ChallengeRules.UNLOCK_REVIEWED_QUESTIONS,
        )
    }

    @Test
    fun masteryWaitsForEveryLesson() {
        assertFalse(ChallengeRules.masteryUnlocked(finishedLessons = 3, totalLessons = 4))
        assertTrue(ChallengeRules.masteryUnlocked(finishedLessons = 4, totalLessons = 4))
        assertFalse(
            "a topic with no lessons cannot be mastered",
            ChallengeRules.masteryUnlocked(finishedLessons = 0, totalLessons = 0),
        )
    }

    @Test
    fun extraTimeAppliesAtLargeTextAndNowhereElse() {
        assertEquals(300, ChallengeRules.limitSeconds(1.0f))
        assertEquals(300, ChallengeRules.limitSeconds(1.45f))
        assertEquals(450, ChallengeRules.limitSeconds(1.5f))
        assertEquals(450, ChallengeRules.limitSeconds(2.0f))
        assertFalse(ChallengeRules.isExtendedTime(1.0f))
        assertTrue(ChallengeRules.isExtendedTime(1.5f))
        assertTrue(ChallengeRules.isExtendedTime(2.0f))
    }

    @Test
    fun aSmallPoolIsUsedWhole() {
        val pool = listOf("q1", "q2", "q3")
        assertEquals(pool, ChallengeRules.draw(pool, attemptIndex = 0))
        assertEquals(pool, ChallengeRules.draw(pool, attemptIndex = 7))
    }

    @Test
    fun aLargePoolDrawsTenThatVaryBetweenAttempts() {
        val pool = (1..14).map { "q$it" }
        val first = ChallengeRules.draw(pool, attemptIndex = 0)
        val second = ChallengeRules.draw(pool, attemptIndex = 1)
        assertEquals(ChallengeRules.DRAW_SIZE, first.size)
        assertEquals(ChallengeRules.DRAW_SIZE, second.size)
        assertEquals("a draw holds no duplicates", first.size, first.distinct().size)
        assertTrue("two attempts must not draw the same ten", first != second)
        assertEquals(
            "the draw is deterministic for the same pool and attempt",
            first,
            ChallengeRules.draw(pool, attemptIndex = 0),
        )
        assertTrue("every drawn id comes from the pool", pool.containsAll(first))
    }

    @Test
    fun duplicateIdsInThePoolDoNotFillADraw() {
        val pool = listOf("q1", "q1", "q2", "q3")
        assertEquals(listOf("q1", "q2", "q3"), ChallengeRules.draw(pool, attemptIndex = 0))
    }

    @Test
    fun theClockStopsAtZero() {
        assertEquals(300, ChallengeRules.remainingSeconds(300, 0))
        assertEquals(0, ChallengeRules.remainingSeconds(300, 300))
        assertEquals(0, ChallengeRules.remainingSeconds(300, 301))
        assertFalse(ChallengeRules.isExpired(300, 299))
        assertTrue(ChallengeRules.isExpired(300, 300))
        assertTrue(ChallengeRules.isExpired(300, 900))
    }

    /**
     * A topic with fewer questions than the draw size is challenged on the questions it has. The
     * pool size is what decides it, and the pass mark keeps the owner's seven-in-ten share (D-021)
     * rather than a fixed seven that a six-question topic could never reach.
     */
    @Test
    fun aShortPoolDrawsWhatItHasAndPassesOnTheSameShare() {
        assertEquals(10, ChallengeRules.drawSize(24))
        assertEquals(6, ChallengeRules.drawSize(6))
        assertEquals(0, ChallengeRules.drawSize(0))

        assertTrue(ChallengeRules.masteryMet(7, 10))
        assertFalse(ChallengeRules.masteryMet(6, 10))
        // Six questions: four of six is 66%, five is 83%, so five passes.
        assertFalse(ChallengeRules.masteryMet(4, 6))
        assertTrue(ChallengeRules.masteryMet(5, 6))
        // Five questions: 3.5 rounds up to four.
        assertTrue(ChallengeRules.masteryMet(4, 5))
        assertFalse(ChallengeRules.masteryMet(3, 5))
        assertFalse("no questions is not a pass", ChallengeRules.masteryMet(0, 0))
    }

    /** The pass mark is stated for the questions actually asked, so the learner is not guessing. */
    @Test
    fun thePassMarkIsSaidForTheTopicInFrontOfTheLearner() {
        assertEquals(7, ChallengeRules.masteryPassMark(10))
        assertEquals(5, ChallengeRules.masteryPassMark(6))
        assertEquals(4, ChallengeRules.masteryPassMark(5))
        assertEquals(0, ChallengeRules.masteryPassMark(0))
        for (total in 1..30) {
            assertTrue(
                "a pass mark of ${ChallengeRules.masteryPassMark(total)} of $total must pass",
                ChallengeRules.masteryMet(ChallengeRules.masteryPassMark(total), total),
            )
            if (ChallengeRules.masteryPassMark(total) > 0) {
                assertFalse(
                    "one fewer than the pass mark must not pass on $total",
                    ChallengeRules.masteryMet(ChallengeRules.masteryPassMark(total) - 1, total),
                )
            }
        }
    }
}
