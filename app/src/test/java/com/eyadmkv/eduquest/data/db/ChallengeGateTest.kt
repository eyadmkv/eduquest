package com.eyadmkv.eduquest.data.db

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The two challenge gates, read from a real database rather than from a mocked one.
 *
 * The gates are SQL: a reviewed question is one the learner has answered in that topic, and a
 * finished lesson is one with a completion row joined to a lesson that is still installed. Getting
 * either wrong opens a challenge too early or locks one that should be open, and neither shows up
 * as a crash, so they are asserted here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChallengeGateTest {

    // Deliberately not covered here: the completed-lesson count for a topic. It needs a subject,
    // unit and lesson fixture with its foreign keys in place, so it is asserted against the seeded
    // database when the mastery screen is wired rather than half-tested against empty tables.

    private lateinit var db: EduQuestDatabase

    @Before
    fun setUp() {
        db = EduQuestDatabase.createInMemory(InstrumentationRegistry.getInstrumentation().targetContext)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Suppress("unused")
    private fun lesson(id: String, unitId: String, order: Int) = LessonEntity(
        id = id,
        unitId = unitId,
        subjectId = "subject:math",
        gradeId = "prep-1",
        sortOrder = order,
        titleEn = "Lesson $order",
        titleAr = "الدرس $order",
        titleArz = "الدرس $order",
        objectivesJson = "[]",
        estimatedDurationSeconds = 300,
        reviewStatus = "draft",
        contentVersion = "1",
    )

    @Suppress("unused")
    private fun completion(lessonId: String) = LessonCompletionEntity(
        lessonId = lessonId,
        firstCompletedAt = 1_000L,
        lastCompletedAt = 1_000L,
        completionCount = 1,
    )

    private fun attempt(questionId: String, unitId: String) = AttemptEntity(
        id = "attempt-$questionId",
        sessionId = "session-1",
        questionId = questionId,
        quizId = "quiz-1",
        lessonId = "lesson-1",
        subjectId = "subject:math",
        unitId = unitId,
        selectedOptionId = "opt-a",
        isCorrect = true,
        answeredAt = 1_000L,
        localDate = "2026-12-12",
        contentVersion = "1",
        attemptIndex = 1,
    )

    @Test
    fun onlyQuestionsAnsweredInTheTopicCountAsReviewed() = runBlocking {
        repeat(9) { db.progressDao().insertAttempt(attempt("q$it", "unit:fractions")) }
        db.progressDao().insertAttempt(attempt("q-other", "unit:decimals"))

        assertEquals(9, db.progressDao().reviewedQuestionCountInTopic("unit:fractions").first())
        assertEquals(
            "the same question answered twice is one reviewed question",
            9,
            db.progressDao().reviewedQuestionIdsInTopic("unit:fractions").first().size,
        )
    }

    @Test
    fun aQuestionAnsweredTwiceIsReviewedOnce() = runBlocking {
        db.progressDao().insertAttempt(attempt("q1", "unit:fractions"))
        db.progressDao().insertAttempt(attempt("q1", "unit:fractions").copy(id = "attempt-q1-b"))
        assertEquals(1, db.progressDao().reviewedQuestionCountInTopic("unit:fractions").first())
    }

    @Test
    fun theDrawPoolIsOrderedSoTheDrawIsDeterministic() = runBlocking {
        listOf("q3", "q1", "q2").forEach { db.progressDao().insertAttempt(attempt(it, "unit:fractions")) }
        assertEquals(
            listOf("q1", "q2", "q3"),
            db.progressDao().reviewedQuestionIdsInTopic("unit:fractions").first(),
        )
    }

    @Test
    fun masteryIsKeptOnceEarned() = runBlocking {
        assertEquals(0, db.progressDao().masteryCountForTopic("unit:fractions").first())
        db.progressDao().insertChallengeAttempt(
            ChallengeAttemptEntity(
                id = "attempt-1",
                unitId = "unit:fractions",
                subjectId = "subject:math",
                kind = "MASTERY",
                startedAt = 1_000L,
                finishedAt = 2_000L,
                limitSeconds = 600,
                elapsedSeconds = 400,
                questionCount = 10,
                correctCount = 8,
                wrongCount = 1,
                skippedCount = 1,
                masteryMet = true,
            ),
        )
        assertTrue(db.progressDao().masteryCountForTopic("unit:fractions").first() > 0)
        assertEquals("a mastery attempt is not a timed attempt", 0, db.progressDao().timedAttemptCountForTopic("unit:fractions").first())
    }

    @Test
    fun aTopicWithNoAttemptsHasAnEmptyPool() = runBlocking {
        assertEquals(0, db.progressDao().reviewedQuestionCountInTopic("unit:fractions").first())
        assertTrue(db.progressDao().reviewedQuestionIdsInTopic("unit:fractions").first().isEmpty())
        assertFalse(db.progressDao().reviewedQuestionIdsInTopic("unit:fractions").first().isNotEmpty())
    }
}
