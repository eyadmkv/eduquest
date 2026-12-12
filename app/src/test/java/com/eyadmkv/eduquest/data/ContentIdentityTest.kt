package com.eyadmkv.eduquest.data

import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.EduQuestApplication
import com.eyadmkv.eduquest.data.repository.AssetPackReader
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A question id has to mean one question.
 *
 * The authored packs call their questions q1, q2, q3 in every quiz, so a pack-scoped id made
 * "pack:q1" the first question of every quiz at once: attempts from different lessons shared one
 * identity and XP for a question could only ever be paid once per pack. These tests keep the quiz
 * in the id.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContentIdentityTest {

    private val app get() = ApplicationProvider.getApplicationContext<EduQuestApplication>()
    private val container get() = app.container

    @Before
    fun installPack() = runBlocking {
        container.contentRepository.install(AssetPackReader(app.assets).read("sample-pack"))
        container.preferencesRepository.completeOnboarding("preparatory", "prep-1", emptySet())
    }

    @Test
    fun everyQuestionInThePackIsItsOwnQuestion() = runBlocking {
        val lessons = container.contentRepository.lessonsForGrade("prep-1").first()
        val ids = mutableListOf<String>()
        lessons.forEach { lesson ->
            container.contentRepository.lessonDetail(lesson.id).first()?.quiz?.questions?.forEach { ids += it.id }
        }
        assertTrue("the pack has questions", ids.isNotEmpty())
        assertEquals("no question id may repeat", ids.size, ids.toSet().size)
    }

    @Test
    fun twoQuizzesFirstQuestionAreDifferentQuestions() = runBlocking {
        val quizzes = container.contentRepository.lessonsForGrade("prep-1").first()
            .mapNotNull { container.contentRepository.lessonDetail(it.id).first()?.quiz }
        assertTrue("need two quizzes to compare", quizzes.size >= 2)
        val firstOfEach = quizzes.map { it.questions.first().id }
        assertEquals(firstOfEach.size, firstOfEach.toSet().size)
        assertNotEquals(firstOfEach[0], firstOfEach[1])
    }

    @Test
    fun theInstalledRowsMatchThePackFile() = runBlocking {
        // The sample pack ships six quizzes of four questions; a collapsed install would show
        // four rows in total.
        val lessons = container.contentRepository.lessonsForGrade("prep-1").first()
        val questionIds = lessons.flatMap { lesson ->
            container.contentRepository.lessonDetail(lesson.id).first()?.quiz?.questions.orEmpty().map { it.id }
        }.toSet()
        assertTrue("expected every authored question, got ${questionIds.size}", questionIds.size >= 20)
    }
}
