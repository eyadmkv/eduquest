package com.eyadmkv.eduquest.feature

import com.eyadmkv.eduquest.domain.model.ChallengeAnswer
import com.eyadmkv.eduquest.domain.model.ChallengeKind
import com.eyadmkv.eduquest.domain.model.ChallengeSession
import com.eyadmkv.eduquest.domain.model.LocalizedText
import com.eyadmkv.eduquest.domain.model.Question
import com.eyadmkv.eduquest.domain.model.QuestionOption
import com.eyadmkv.eduquest.domain.model.QuestionType
import com.eyadmkv.eduquest.feature.challenge.challengeReview
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The review of a finished timed attempt.
 *
 * The result screen counts the attempt; this is what sits behind "Review answers", and it has to
 * report the attempt that actually happened: the option the learner picked, the option that was
 * right, and nothing at all for a question the clock ran past. A review that filled in the blanks
 * would be a nicer screen and a false record.
 */
class ChallengeReviewTest {

    private fun question(id: String, correct: String, explanation: String? = null) = Question(
        id = id,
        position = 0,
        type = QuestionType.SINGLE_CHOICE,
        prompt = LocalizedText(en = "Prompt $id"),
        options = listOf(
            QuestionOption(id = "a", text = LocalizedText(en = "Answer A")),
            QuestionOption(id = "b", text = LocalizedText(en = "Answer B")),
        ),
        correctOptionIds = setOf(correct),
        explanation = explanation?.let { LocalizedText(en = it) },
    )

    private val questions = mapOf(
        "q1" to question("q1", correct = "a", explanation = "Because A."),
        "q2" to question("q2", correct = "a"),
        "q3" to question("q3", correct = "b"),
    )

    /** One right, one wrong, one the learner never reached: exactly what a timed run leaves. */
    private val session = ChallengeSession(
        topicId = "unit:fractions",
        kind = ChallengeKind.TIMED,
        questionIds = listOf("q1", "q2", "q3"),
        startedAtMillis = 0L,
        limitSeconds = 300,
        answers = listOf(
            ChallengeAnswer("q1", "a", isCorrect = true),
            ChallengeAnswer("q2", "b", isCorrect = false),
        ),
    )

    @Test
    fun theReviewReportsWhatWasPickedAndWhatWasRight() {
        val review = challengeReview(session, questions, "en")

        assertEquals(3, review.size)
        assertEquals(listOf(1, 2, 3), review.map { it.questionNumber })

        val right = review[0]
        assertEquals("Answer A", right.givenLabel)
        assertEquals("Answer A", right.correctLabel)
        assertTrue(right.isCorrect)
        assertEquals("Because A.", right.explanation)

        val wrong = review[1]
        assertEquals("Answer B", wrong.givenLabel)
        assertEquals("Answer A", wrong.correctLabel)
        assertFalse(wrong.isCorrect)
    }

    @Test
    fun aQuestionTheClockRanPastHasNoGivenAnswer() {
        val skipped = challengeReview(session, questions, "en")[2]

        assertNull(skipped.givenLabel)
        assertEquals("Answer B", skipped.correctLabel)
        assertFalse(skipped.isCorrect)
    }

    @Test
    fun theReviewKeepsEveryQuestionInTheOrderItWasAsked() {
        val review = challengeReview(session, questions, "en")

        assertEquals(listOf("Prompt q1", "Prompt q2", "Prompt q3"), review.map { it.prompt })
    }

    @Test
    fun aQuestionWithNoLocalisedTextIsLeftOutRatherThanShownBlank() {
        val withoutQ2 = questions - "q2"

        val review = challengeReview(session, withoutQ2, "en")

        assertEquals(listOf("Prompt q1", "Prompt q3"), review.map { it.prompt })
    }
}
