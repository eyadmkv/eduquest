package com.eyadmkv.eduquest.feature.lesson

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.data.db.EduQuestDatabase
import com.eyadmkv.eduquest.data.db.ContentPackEntity
import com.eyadmkv.eduquest.data.db.LessonCompletionEntity
import com.eyadmkv.eduquest.data.db.LessonEntity
import com.eyadmkv.eduquest.data.db.SubjectEntity
import com.eyadmkv.eduquest.data.db.UnitEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A lesson that was finished on an earlier visit opens as finished.
 *
 * The screen draws its "Mark as read" button only while the state says the lesson is open, so a
 * state that forgot the completion offered the button again on a lesson already done: pressing it
 * recorded the same completion a second time.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LessonCompletionOnLoadTest {

    private lateinit var db: EduQuestDatabase
    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        // Unconfined, so the view model's own coroutines start as soon as they are launched; the
        // database work still happens on Room's executors, which is why the assertions wait.
        Dispatchers.setMain(Dispatchers.Unconfined)
        val app = ApplicationProvider.getApplicationContext<Application>()
        db = EduQuestDatabase.createInMemory(app)
        container = AppContainer(app, databaseOverride = db)
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    private suspend fun seedLesson(lessonId: String) {
        // The subject hangs off the pack, so the pack row has to exist first.
        db.contentDao().upsertPack(
            ContentPackEntity(
                packId = "sample",
                packVersion = "1",
                schemaVersion = 1,
                region = "EG",
                curriculumId = "prep",
                academicYear = "2026",
                stageId = "prep",
                gradeIds = "prep-1",
                publisher = "test",
                license = "test",
                reviewStatus = "approved",
                locales = "en,ar,arz",
                isSample = true,
                installedAt = 0L,
                itemCount = 1,
                warningCount = 0,
                warningSummary = "",

            ),
        )
        db.contentDao().insertSubjects(
            listOf(
                SubjectEntity(
                    id = "subject-maths",
                    packId = "sample",
                    gradeId = "prep-1",
                    sortOrder = 1,
                    titleEn = "Mathematics",
                    titleAr = "الرياضيات",
                    titleArz = "رياضيات",
                    mascotKey = null,
                    reviewStatus = "approved",
                ),
            ),
        )
        db.contentDao().insertUnits(
            listOf(
                UnitEntity(
                    id = "unit-fractions",
                    subjectId = "subject-maths",
                    gradeId = "prep-1",
                    sortOrder = 1,
                    titleEn = "Fractions",
                    titleAr = "الكسور",
                    titleArz = "الكسور",
                ),
            ),
        )
        db.contentDao().insertLessons(
            listOf(
                LessonEntity(
                    id = lessonId,
                    unitId = "unit-fractions",
                    subjectId = "subject-maths",
                    gradeId = "prep-1",
                    sortOrder = 1,
                    titleEn = "What a fraction is",
                    titleAr = "ما الكسر",
                    titleArz = "إيه الكسر",
                    objectivesJson = "[]",
                    estimatedDurationSeconds = 300,
                    reviewStatus = "approved",
                    contentVersion = "1",
                ),
            ),
        )
    }

    private suspend fun loaded(vm: LessonViewModel): LessonState =
        withTimeout(3_000) {
            var state = vm.state.value
            while (state.isLoading) {
                delay(20)
                state = vm.state.value
            }
            state
        }

    @Test
    fun aFinishedLessonOpensAsFinished() = runBlocking {
        seedLesson("lesson-1")
        db.progressDao().upsertCompletion(
            LessonCompletionEntity(
                lessonId = "lesson-1",
                firstCompletedAt = 1_000L,
                lastCompletedAt = 1_000L,
                completionCount = 1,
            ),
        )
        val vm = LessonViewModel(container)

        vm.load("lesson-1")

        assertTrue(loaded(vm).completed)
    }

    @Test
    fun anOpenLessonStillOpensAsOpen() = runBlocking {
        seedLesson("lesson-2")
        val vm = LessonViewModel(container)

        vm.load("lesson-2")

        assertFalse(loaded(vm).completed)
    }
}
