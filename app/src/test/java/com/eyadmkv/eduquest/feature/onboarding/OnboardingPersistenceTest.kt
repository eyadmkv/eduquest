package com.eyadmkv.eduquest.feature.onboarding

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.data.db.ContentPackEntity
import com.eyadmkv.eduquest.data.db.EduQuestDatabase
import com.eyadmkv.eduquest.data.db.SubjectEntity
import com.eyadmkv.eduquest.data.repository.LearnerPreferences
import com.eyadmkv.eduquest.domain.model.GradeCatalogue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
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
 * What onboarding remembers while the learner is still in it.
 *
 * Every answer on that flow has to survive the app being closed, because a first run is exactly
 * where a phone gets interrupted. The subject choice was the one answer that did not, and "Skip
 * for now" was a button that cleared ticks and stayed on the step; both are asserted here against
 * a real database rather than a stub.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OnboardingPersistenceTest {

    private lateinit var db: EduQuestDatabase
    private lateinit var container: AppContainer

    private val stageId = GradeCatalogue.stages.first().id
    private val gradeId = GradeCatalogue.gradesFor(stageId).first().id

    @Before
    fun setUp() {
        // Unconfined, so the view model's own coroutines run as soon as they are launched. The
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

    private fun viewModel() = OnboardingViewModel(container)

    /**
     * The view model loads the saved profile in its own coroutine and writes the step back when
     * it lands. A test that drove the flow before that finished would be racing the load, not
     * testing the flow, so every test starts from a settled view model.
     */
    private suspend fun settledViewModel(): OnboardingViewModel {
        val vm = OnboardingViewModel(container)
        delay(200)
        return vm
    }

    /** Waits for the saved profile to satisfy [until], or fails after three seconds. */
    private suspend fun savedWhen(until: (LearnerPreferences) -> Boolean): LearnerPreferences =
        withTimeout(15_000) {
            var preferences = container.preferencesRepository.current()
            while (!until(preferences)) {
                delay(20)
                preferences = container.preferencesRepository.current()
            }
            preferences
        }

    @Test
    fun theSubjectChoiceIsSavedWhenTheStepIsLeft() = runBlocking {
        val vm = settledViewModel()
        vm.selectStage(stageId)
        vm.selectGrade(gradeId)
        vm.goTo(4)
        vm.toggleSubject("subject:math")
        vm.next()

        val saved = savedWhen { it.onboardingStep == 5 && it.selectedSubjectIds.isNotEmpty() }
        assertEquals(setOf("subject:math"), saved.selectedSubjectIds)
        assertEquals(5, saved.onboardingStep)
    }

    @Test
    fun skipLeavesTheSubjectStepWithNothingChosen() = runBlocking {
        val vm = settledViewModel()
        vm.selectStage(stageId)
        vm.selectGrade(gradeId)
        vm.goTo(4)
        vm.toggleSubject("subject:math")
        savedWhen { it.onboardingStep == 4 }

        vm.skipSubjects()

        val saved = savedWhen { it.onboardingStep == 5 }
        assertEquals(5, vm.state.value.step)
        assertTrue(saved.selectedSubjectIds.isEmpty())
    }

    @Test
    fun changingAnAnswerFromTheReviewSavesTheStepItWentTo() = runBlocking {
        val vm = settledViewModel()
        vm.selectStage(stageId)
        vm.selectGrade(gradeId)
        vm.goTo(5)
        savedWhen { it.onboardingStep == 5 }

        vm.goTo(0)

        assertEquals(0, savedWhen { it.onboardingStep == 0 }.onboardingStep)
    }

    @Test
    fun finishingWithoutAStageAndGradeSaysSoInsteadOfDoingNothing() = runBlocking {
        val vm = settledViewModel()
        val finished = java.util.concurrent.atomic.AtomicBoolean(false)

        vm.finish { finished.set(true) }
        delay(300)

        assertTrue(vm.state.value.finishError)
        assertFalse(finished.get())
        assertFalse(container.preferencesRepository.current().onboardingCompleted)
    }

    @Test
    fun finishingWithAStageAndGradeCompletesTheOnboarding() = runBlocking {
        // The grade's subjects exist, as they do in the app: picking a grade loads them, and a
        // choice that is not among them would be dropped, which is the right behaviour and would
        // make this test prove nothing.
        db.contentDao().upsertPack(
            ContentPackEntity(
                packId = "sample",
                packVersion = "1",
                schemaVersion = 1,
                region = "EG",
                curriculumId = "prep",
                academicYear = "2026",
                stageId = stageId,
                gradeIds = gradeId,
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
                    id = "subject:math",
                    packId = "sample",
                    gradeId = gradeId,
                    sortOrder = 1,
                    titleEn = "Mathematics",
                    titleAr = "الرياضيات",
                    titleArz = "رياضيات",
                    mascotKey = null,
                    reviewStatus = "approved",
                ),
            ),
        )
        val vm = settledViewModel()
        vm.selectStage(stageId)
        vm.selectGrade(gradeId)
        vm.toggleSubject("subject:math")
        val finished = java.util.concurrent.atomic.AtomicBoolean(false)

        vm.finish { finished.set(true) }

        val saved = savedWhen { it.onboardingCompleted && it.selectedSubjectIds.isNotEmpty() }
        assertTrue(finished.get())
        assertFalse(vm.state.value.finishError)
        assertEquals(setOf("subject:math"), saved.selectedSubjectIds)
    }
}
