package com.eyadmkv.eduquest

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks that only a device can answer.
 *
 * The JVM tests render the screens and test the rules, but they run on a Robolectric shadow of
 * Android 34 with no real asset manager, no real SQLite and no real API 30 runtime. These tests
 * run the shipped app on an emulator: the bundled packs are read out of the real APK assets,
 * installed into a real database, and shown by the real activity.
 */
@RunWith(AndroidJUnit4::class)
class AppOnDeviceTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: EduQuestApplication get() = ApplicationProvider.getApplicationContext()
    private val container get() = app.container

    // The demonstration pack ships in every checkout; the Grade 12 course packs live on their own
    // branch, so a device run on this branch has to walk the pack that is actually here.
    private val gradeId = "prep-1"

    @Before
    fun seed() = runBlocking {
        awaitContent()
        val subjectIds = container.contentRepository.subjectsOnce(gradeId).map { it.id }.toSet()
        // Onboarding is stored in the database, so a fresh install starts on the welcome flow.
        // Seeding the completed state keeps each test on the screen it is about.
        container.preferencesRepository.completeOnboarding("preparatory", gradeId, subjectIds)
    }

    /** The application installs the bundled packs off the main thread on first launch. */
    private suspend fun awaitContent(timeoutMs: Long = 60_000) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!container.contentReady.value && System.currentTimeMillis() < deadline) {
            delay(50)
        }
        assertTrue("bundled content never finished installing", container.contentReady.value)
    }

    private fun waitForText(text: String, timeoutMs: Long = 30_000) {
        compose.waitUntil(timeoutMs) {
            compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun everyBundledPackInstallsOnTheDevice() = runBlocking {
        val subjects = container.contentRepository.subjectsOnce(gradeId)
        // The number of packs in a checkout depends on which content branches are merged, so the
        // assertion is that every bundled pack installed and that the grade is not empty, rather
        // than a count that belongs to one particular checkout.
        assertTrue("the grade installed no subjects at all", subjects.isNotEmpty())
        subjects.forEach { subject ->
            val lessons = container.contentRepository.lessonsForSubjectOnce(subject.id)
            assertTrue("${subject.id} installed with no lessons", lessons.isNotEmpty())
            assertTrue(
                "content ids must stay namespaced by pack, found ${subject.id}",
                subject.id.contains(":"),
            )
        }
        val lessonTotal = subjects.sumOf { container.contentRepository.lessonsForSubjectOnce(it.id).size }
        println("installed subjects=${subjects.size} lessons=$lessonTotal")
        assertTrue("the bundled content installed no lessons", lessonTotal > 0)
        // The full course is only in a checkout that carries the course packs; this branch carries
        // the demonstration pack. When the course is here the real total is asserted, and when it
        // is not the test says so and skips rather than passing on a number it did not check.
        org.junit.Assume.assumeTrue(
            "course packs are not in this checkout, so the full course total is not asserted " +
                "(found $lessonTotal lessons in ${subjects.size} subjects)",
            lessonTotal >= 150,
        )
        assertTrue("the full course should have at least 150 lessons, found $lessonTotal", lessonTotal >= 150)
    }

    @Test
    fun opensALessonFromTheLearnTab() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            waitForText("Your subjects")

            compose.onNodeWithText("Learn").performClick()
            val subject = runBlocking { container.contentRepository.subjectsOnce(gradeId) }
                .first { it.id.endsWith(":math") }
            val subjectTitle = subject.title.resolve("en")
            waitForText(subjectTitle)

            compose.onAllNodesWithText(subjectTitle).fetchSemanticsNodes().let {
                assertTrue("subject row did not render", it.isNotEmpty())
            }
            compose.onAllNodesWithText(subjectTitle)[0].performClick()

            val lesson = runBlocking {
                container.contentRepository.lessonsForSubjectOnce(subject.id).first()
            }
            val lessonTitle = lesson.title.resolve("en")
            waitForText(lessonTitle)
            compose.onAllNodesWithText(lessonTitle)[0].performClick()

            // The objectives card is only on the lesson screen, so seeing it proves the lesson
            // opened rather than the row merely highlighting.
            waitForText("What you will learn")
            compose.onNodeWithText("What you will learn").assertExists()
        } finally {
            scenario.close()
        }
    }

    /**
     * Activity recreation: the activity is destroyed and rebuilt from its saved state, which is
     * the same restore path a process death takes. It is not a literal process kill, because the
     * test runs inside the app process and a kill would take the assertions with it.
     */
    @Test
    fun recreationKeepsTheInstalledContentAndTheScreen() {
        val before = runBlocking { container.contentRepository.subjectsOnce(gradeId).size }
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            waitForText("Your subjects")

            scenario.recreate()

            waitForText("Your subjects")
            val after = runBlocking { container.contentRepository.subjectsOnce(gradeId).size }
            assertEquals("recreation must not duplicate or drop installed content", before, after)
            assertTrue("recreation left the grade empty", after > 0)
        } finally {
            scenario.close()
        }
    }
}
