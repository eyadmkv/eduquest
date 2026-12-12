package com.eyadmkv.eduquest.domain

import com.eyadmkv.eduquest.domain.rules.ApprovedXpRules
import com.eyadmkv.eduquest.domain.rules.FlatLevelCurve
import com.eyadmkv.eduquest.domain.rules.ProgressionRules
import com.eyadmkv.eduquest.domain.rules.XpAwarder
import com.eyadmkv.eduquest.domain.rules.XpContext
import com.eyadmkv.eduquest.domain.rules.XpEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * The owner approved these numbers on 2026-12-12: 10 XP a correct answer, 20 XP a completed
 * lesson, a level every 100 XP flat, a streak day is a lesson finished. These tests pin them.
 */
class ProgressionTest {

    @Test
    fun theApprovedXpValuesAreTheOnesHeAgreed() {
        assertEquals(10, ApprovedXpRules.xpFor(XpEventType.FIRST_CORRECT_ANSWER, context()))
        assertEquals(10, ApprovedXpRules.xpFor(XpEventType.CORRECT_AFTER_RETRY, context()))
        assertEquals(20, ApprovedXpRules.xpFor(XpEventType.LESSON_COMPLETION, context()))
        assertNull(ApprovedXpRules.xpFor(XpEventType.QUIZ_COMPLETION, context()))
        assertNull(ApprovedXpRules.xpFor(XpEventType.DAILY_GOAL, context()))
        assertTrue(ApprovedXpRules.isApproved)
    }

    @Test
    fun theAppUsesTheApprovedRules() {
        assertTrue("XP must be live, not the unapproved default", ProgressionRules.xpRules.isApproved)
        assertTrue(ProgressionRules.levelCurve.isApproved)
        assertEquals(10, ProgressionRules.xpRules.xpFor(XpEventType.FIRST_CORRECT_ANSWER, context()))
    }

    @Test
    fun aLevelIsEveryHundredXpFlat() {
        val curve = FlatLevelCurve()
        assertEquals(1, curve.levelFor(0))
        assertEquals(1, curve.levelFor(99))
        assertEquals(2, curve.levelFor(100))
        assertEquals(2, curve.levelFor(199))
        assertEquals(3, curve.levelFor(200))
        assertEquals(3, curve.levelFor(250))
        assertEquals(50, curve.xpIntoLevel(250))
        assertEquals(50, curve.xpForNextLevel(250))
        assertEquals(100, curve.xpForNextLevel(0))
    }

    @Test
    fun oneCorrectAnswerPaysTenAndTheSameQuestionNeverPaysTwice() {
        val awarder = XpAwarder()
        val first = awarder.forCorrectAnswer("q1", "lesson-1", "quiz-1", isFirstAttemptForQuestion = true, attemptIndex = 1)
        assertEquals(10, first?.xpDelta)
        val again = awarder.forCorrectAnswer("q1", "lesson-1", "quiz-1", isFirstAttemptForQuestion = false, attemptIndex = 2)
        assertEquals(10, again?.xpDelta)
        assertEquals(first?.eventId, awarder.forCorrectAnswer("q1", "lesson-1", "quiz-1", true, 1)?.eventId)
        assertEquals(again?.eventId, awarder.forCorrectAnswer("q1", "lesson-1", "quiz-1", false, 2)?.eventId)
    }

    @Test
    fun completingALessonPaysTwenty() {
        assertEquals(20, XpAwarder().forLessonCompletion("lesson-1")?.xpDelta)
    }

    @Test
    fun aStreakDayIsALessonFinishedAndAMissedDayEndsTheRun() {
        val today = LocalDate.of(2026, 12, 12)
        val policy = ProgressionRules.streakPolicy
        assertTrue(policy.isApproved)
        assertEquals(3, policy.currentRun(listOf(today, today.minusDays(1), today.minusDays(2)), today))
        assertEquals(1, policy.currentRun(listOf(today, today.minusDays(2)), today))
        assertEquals(0, policy.currentRun(emptyList(), today))
    }


    @Test
    fun theFourBadgesAreTheOnesHeNamed() {
        val catalogue = ProgressionRules.badgeCatalogue
        assertTrue(catalogue.isApproved)
        assertEquals(4, catalogue.badges.size)
        assertEquals(
            listOf("badge.first-lesson", "badge.ten-lessons", "badge.perfect-quiz", "badge.seven-day-streak"),
            catalogue.badges.map { it.id },
        )
    }

    @Test
    fun aBadgeUnlocksOnItsOwnCriterionAndNotBefore() {
        val evaluator = com.eyadmkv.eduquest.domain.rules.BadgeEvaluator()
        fun earned(evidence: com.eyadmkv.eduquest.domain.rules.BadgeEvidence) =
            evaluator.evaluate(evidence).map { it.id }.toSet()
        val nothing = com.eyadmkv.eduquest.domain.rules.BadgeEvidence(0, 0, 0, 0, 0)
        assertTrue("no activity earns nothing", earned(nothing).isEmpty())
        assertEquals(setOf("badge.first-lesson"), earned(nothing.copy(lessonsCompleted = 1)))
        assertEquals(
            setOf("badge.first-lesson", "badge.ten-lessons"),
            earned(nothing.copy(lessonsCompleted = 10)),
        )
        assertEquals(setOf("badge.perfect-quiz"), earned(nothing.copy(perfectQuizzes = 1)))
        assertEquals(setOf("badge.seven-day-streak"), earned(nothing.copy(currentStreak = 7)))
        assertTrue("six days is not seven", earned(nothing.copy(currentStreak = 6)).isEmpty())
    }

    private fun context() = XpContext(questionId = "q1", lessonId = "lesson-1", quizId = "quiz-1")
}
