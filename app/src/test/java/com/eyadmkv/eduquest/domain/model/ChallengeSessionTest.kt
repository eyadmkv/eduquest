package com.eyadmkv.eduquest.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A timed attempt as a value: one answer per question, nothing scored after the clock runs out,
 * and a result whose numbers always add up to the draw. This is the state the lifecycle harness
 * drives without a device.
 */
class ChallengeSessionTest {

    private val start = 2_000_000L
    private val questions = (1..10).map { "q$it" }

    private fun session(limit: Int = 300) = ChallengeSession(
        topicId = "topic:fractions",
        kind = ChallengeKind.TIMED,
        questionIds = questions,
        startedAtMillis = start,
        limitSeconds = limit,
    )

    @Test
    fun anAnswerIsRecordedOnce() {
        val answered = session().answer("q1", "opt-a", isCorrect = true, nowMillis = start + 1_000)
        assertEquals(1, answered.answers.size)
        val again = answered.answer("q1", "opt-b", isCorrect = false, nowMillis = start + 2_000)
        assertEquals("a second answer for the same question changes nothing", 1, again.answers.size)
        assertTrue(again.answers.single().isCorrect)
    }

    @Test
    fun anAnswerForAQuestionOutsideTheDrawIsIgnored() {
        val answered = session().answer("q99", "opt-a", isCorrect = true, nowMillis = start + 1_000)
        assertEquals(0, answered.answers.size)
    }

    @Test
    fun nothingIsScoredAfterTheClockRunsOut() {
        val expired = session().answer("q1", "opt-a", isCorrect = true, nowMillis = start + 300_000)
        assertEquals("a tap at the deadline is not scored", 0, expired.answers.size)
        assertTrue(expired.isExpired(start + 300_000))
    }

    @Test
    fun theNextQuestionIsTheFirstUnanswered() {
        val s = session()
            .answer("q1", "a", true, start + 1_000)
            .answer("q2", "b", false, start + 2_000)
        assertEquals("q3", s.nextQuestionId())
        assertTrue(s.isAnswered("q1"))
        assertFalse(s.isAnswered("q3"))
    }

    @Test
    fun theResultCountsWhatWasNeverReachedAsSkipped() {
        val s = session()
            .answer("q1", "a", true, start + 1_000)
            .answer("q2", "b", false, start + 2_000)
            .answer("q3", "c", true, start + 3_000)
            .finish(start + 300_000)
        val result = s.result(start + 300_000)
        assertEquals("q1 and q3 are right", 2, result.correct)
        assertEquals("q2 is wrong", 1, result.wrong)
        assertEquals("q4 to q10 were never reached", 7, result.skipped)
        assertEquals(result.total, result.correct + result.wrong + result.skipped)
        assertEquals("an attempt that ran out shows the whole limit as used", 300, result.elapsedSeconds)
    }

    @Test
    fun finishingEarlyStopsTheElapsedClock() {
        val s = session()
            .answer("q1", "a", true, start + 10_000)
            .finish(start + 60_000)
        val result = s.result(start + 240_000)
        assertEquals(60, result.elapsedSeconds)
        assertEquals(9, result.skipped)
    }

    @Test
    fun anAttemptResolvesOnce() {
        val once = session().finish(start + 30_000)
        val twice = once.finish(start + 90_000)
        assertEquals(once.finishedAtMillis, twice.finishedAtMillis)
        assertNull("an unfinished attempt has no end", session().finishedAtMillis)
    }

    @Test
    fun anAttemptThatRanOutWhileTheAppWasAwayResolvesOnReturn() {
        val s = session()
            .answer("q1", "a", true, start + 1_000)
        val back = start + 480_000
        assertTrue(s.isExpired(back))
        val resolved = s.finish(back)
        assertEquals("the end is the deadline, not the moment of return", start + 300_000, resolved.finishedAtMillis)
        val result = resolved.result(back)
        assertEquals(1, result.correct)
        assertEquals(9, result.skipped)
        assertEquals(300, result.elapsedSeconds)
    }

    @Test
    fun masteryIsMetAtTheThresholdAndOnlyForAMasteryCheck() {
        val mastery = ChallengeSession(
            topicId = "topic:fractions",
            kind = ChallengeKind.MASTERY,
            questionIds = questions,
            startedAtMillis = start,
            limitSeconds = 600,
        ).answer("q1", "a", true, start + 1_000)
            .answer("q2", "a", true, start + 2_000)
        assertEquals(2, mastery.result(start + 3_000).correct)
        assertTrue(mastery.result(start + 3_000).masteryMet(2))
        assertFalse(mastery.result(start + 3_000).masteryMet(3))
        assertFalse("a timed challenge never grants mastery", session().result(start + 1_000).masteryMet(0))
    }
}
