package com.eyadmkv.eduquest.data

import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.EduQuestApplication
import com.eyadmkv.eduquest.data.repository.AssetPackReader
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The XP the owner approved has to reach the ledger through the real repository, and it has to
 * stop paying on a replay. This runs against the real database and the bundled sample pack.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class XpLedgerTest {

    private val app get() = ApplicationProvider.getApplicationContext<EduQuestApplication>()
    private val container get() = app.container

    private val lessonId: String get() = runBlocking {
        container.contentRepository.lessonsForGrade("prep-1").first()
            .first { it.id.endsWith(":math.prep1.fractions.lesson-01") }.id
    }

    @Before
    fun installPack() = runBlocking {
        container.contentRepository.install(AssetPackReader(app.assets).read("sample-pack"))
        container.preferencesRepository.completeOnboarding("preparatory", "prep-1", emptySet())
    }

    private suspend fun xp(): Int = container.progressRepository.totalXp().first()

    private suspend fun answer(lesson: String, pickCorrect: Boolean) {
        val detail = container.contentRepository.lessonDetail(lesson).first()!!
        val quiz = detail.quiz!!
        val session = container.progressRepository.startSession(
            quizId = quiz.id,
            lessonId = lesson,
            subjectId = detail.lesson.subjectId,
            questionCount = quiz.questions.size,
        )
        quiz.questions.forEach { question ->
            val option = if (pickCorrect) {
                question.options.first { it.id in question.correctOptionIds }
            } else {
                question.options.first { it.id !in question.correctOptionIds }
            }
            container.progressRepository.submitAnswer(
                sessionId = session.id,
                quizId = quiz.id,
                lessonId = lesson,
                subjectId = detail.lesson.subjectId,
                unitId = detail.lesson.unitId,
                contentVersion = detail.lesson.contentVersion,
                question = question,
                selectedOptionId = option.id,
            )
        }
    }

    @Test
    fun aCorrectAnswerPaysTenXpAndTheLedgerHoldsIt() = runBlocking {
        val before = xp()
        answer(lessonId, pickCorrect = true)
        val detail = container.contentRepository.lessonDetail(lessonId).first()!!
        val questions = detail.quiz!!.questions.size
        assertEquals(before + questions * 10, xp())
    }

    @Test
    fun replayingTheSameQuestionsPaysNothing() = runBlocking {
        answer(lessonId, pickCorrect = true)
        val afterFirst = xp()
        answer(lessonId, pickCorrect = true)
        assertEquals("a replay must not farm XP", afterFirst, xp())
    }

    @Test
    fun completingALessonPaysTwentyAndReplayingItPaysNothing() = runBlocking {
        val before = xp()
        container.progressRepository.markLessonCompleted(lessonId)
        assertEquals(before + 20, xp())
        container.progressRepository.markLessonCompleted(lessonId)
        assertEquals("a second completion earns nothing", before + 20, xp())
    }

    @Test
    fun aWrongAnswerPaysNothing() = runBlocking {
        val before = xp()
        answer(lessonId, pickCorrect = false)
        assertEquals(before, xp())
    }

    @Test
    fun theLevelFollowsTheFlatHundredXpCurve() = runBlocking {
        val curve = com.eyadmkv.eduquest.domain.rules.ProgressionRules.levelCurve
        assertTrue(curve.isApproved)
        assertEquals(1, curve.levelFor(0))
        assertEquals(2, curve.levelFor(100))
    }
}
