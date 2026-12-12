package com.eyadmkv.eduquest.data

import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.EduQuestApplication
import com.eyadmkv.eduquest.data.repository.AssetPackReader
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The exact composition of the XP a practice earns, entry by entry.
 *
 * This is the test that would have caught the farming hole on its own: before the ledger key
 * was the question, a replay re-paid for every question it answered correctly.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class XpLedgerCompositionTest {

    private val app get() = ApplicationProvider.getApplicationContext<EduQuestApplication>()
    private val container get() = app.container

    @Test
    fun aReplayPaysOnlyForQuestionsNeverAnsweredCorrectlyBefore() = runBlocking {
        container.contentRepository.install(AssetPackReader(app.assets).read("sample-pack"))
        val mathLesson = container.contentRepository.lessonsForGrade("prep-1").first()
            .first { it.id.endsWith(":math.prep1.fractions.lesson-01") }.id
        val subjectId = container.contentRepository.subjectsOnce("prep-1").first { it.id.endsWith(":math") }.id
        container.preferencesRepository.completeOnboarding("preparatory", "prep-1", setOf(subjectId))

        suspend fun practice(picks: (Int) -> Boolean) {
            val detail = container.contentRepository.lessonDetail(mathLesson).first()!!
            val quiz = detail.quiz!!
            val session = container.progressRepository.startSession(quiz.id, mathLesson, subjectId, quiz.questions.size)
            quiz.questions.forEachIndexed { index, q ->
                val option = if (picks(index)) q.options.first { it.id in q.correctOptionIds }
                else q.options.first { it.id !in q.correctOptionIds }
                container.progressRepository.submitAnswer(
                    session.id, quiz.id, mathLesson, subjectId, detail.lesson.unitId,
                    detail.lesson.contentVersion, q, option.id,
                )
            }
        }

        // 1. the screenshot seed: answers 0,1,0,0 then mark complete
        val detail = container.contentRepository.lessonDetail(mathLesson).first()!!
        val quiz = detail.quiz!!
        val seedSession = container.progressRepository.startSession(quiz.id, mathLesson, subjectId, quiz.questions.size)
        listOf(0, 1, 0, 0).forEachIndexed { index, pick ->
            val q = quiz.questions[index]
            val option = q.options[pick % q.options.size]
            container.progressRepository.submitAnswer(
                seedSession.id, quiz.id, mathLesson, subjectId, detail.lesson.unitId,
                detail.lesson.contentVersion, q, option.id,
            )
        }
        container.progressRepository.markLessonCompleted(mathLesson)
        // The seed practice answers 0, 1, 0, 0 and finishes the lesson: three right, plus the
        // completion bonus.
        assertEquals(50, container.progressRepository.totalXp().first())

        practice { index -> index != 0 }
        // The replay answers everything right, but only q2 was never answered correctly before,
        // so the replay adds exactly one correct answer.
        assertEquals(60, container.progressRepository.totalXp().first())

        val events = container.database.progressDao().recentEvents(100).first()
        assertEquals(5, events.size)
        assertEquals(1, events.count { it.type == "LESSON_COMPLETION" })
        assertEquals(4, events.count { it.type.endsWith("CORRECT_ANSWER") || it.type == "CORRECT_AFTER_RETRY" })
        assertTrue("every entry is the approved version", events.all { it.rulesVersion == "v1-owner-2026-12-12" })
        assertEquals(60, events.sumOf { it.xpDelta })
    }
}
