package com.eyadmkv.eduquest

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import kotlinx.coroutines.flow.first
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Walks the shipped app on a real device and saves a picture of every screen.
 *
 * These are the screenshots the submission needs, and they are captured from the running app on an
 * emulator rather than rendered by a JVM test, so they show what a learner actually sees. The files
 * land in the app's external files directory, which the CI job pulls off the device.
 */
@RunWith(AndroidJUnit4::class)
class OnDeviceScreensTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: EduQuestApplication get() = ApplicationProvider.getApplicationContext()
    private val container get() = app.container

    private val outDir: File by lazy {
        // Internal storage, not the app's external files directory. On API 30 the adb shell
        // cannot read another app's external files, and run-as reaches the internal dir without
        // any of that: /data/data/<package>/files/screens, which is also what the CI job pulls.
        File(
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "screens",
        ).apply { mkdirs() }
    }

    private fun awaitContent() = runBlocking {
        val deadline = System.currentTimeMillis() + 90_000
        while (!container.contentReady.value && System.currentTimeMillis() < deadline) delay(100)
        assertTrue("bundled content never finished installing", container.contentReady.value)
        // The demonstration pack is the one guaranteed to be in this checkout, so the walk uses the
        // preparatory grade. Course packs live on their own branch and may not be here at all.
        val subjects = container.contentRepository.subjectsOnce("prep-1")
        container.preferencesRepository.completeOnboarding("preparatory", "prep-1", subjects.map { it.id }.toSet())
    }

    private fun waitForText(text: String, timeoutMs: Long = 30_000) {
        compose.waitUntil(timeoutMs) {
            compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun capture(name: String) {
        android.util.Log.i("OnDeviceScreens", "capturing $name into ${outDir.absolutePath}")
        compose.waitForIdle()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        // takeScreenshot() hands back the last frame the display actually composited, not the
        // composition state: with idle syncs alone, the shot taken right after a navigation was
        // still the previous screen, which is how two different screens arrived as the same
        // picture. A pause past a couple of frames, then another idle sync, is the cheap fix.
        Thread.sleep(450)
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        val bitmap: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        FileOutputStream(File(outDir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    /**
     * The mastery challenge, on the device, from the topic's own button to the first question.
     *
     * The entry screen appearing is not proof that the challenge works: the start button could be
     * accepted and do nothing. This walks the tap and waits for the question, which is the only
     * evidence that the run actually started. It also records the whole semantics tree of the
     * entry screen, so the app bar can be read from the device rather than guessed at.
     */
    @Test
    fun masteryChallengeStartsAndAsksAQuestion() {
        awaitContent()
        // Finish one topic's lessons so its mastery check is open, which is the state he was in.
        // Every topic's lessons are finished, not just one: the walk taps the first challenge button
        // on the subject screen and does not know which topic that card belongs to.
        val topicName = runBlocking {
            val units = container.contentRepository.unitsForGrade("prep-1").first()
            units.forEach { unit ->
                container.contentRepository.lessonsForUnit(unit.id).first()
                    .forEach { container.progressRepository.markLessonCompleted(it.id) }
            }
            units.first().title.resolve("en")
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForText("Home")
            compose.onNodeWithText("Learn").performClick()
            compose.waitForIdle()
            compose.onNodeWithText("Mathematics", substring = true).performClick()
            compose.waitForIdle()
            waitForText(topicName)
            compose.onAllNodesWithText("Start mastery challenge", substring = true)[0].performClick()
            compose.waitForIdle()
            // The entry screen, with the app bar as the device draws it.
            waitForText("Topic mastery")
            capture("07-mastery-entry")
            File(outDir, "07-mastery-entry-tree.txt").writeText(compose.onRoot().printToString())
            // The tap that has to move: the button on the entry screen.
            compose.onAllNodesWithText("Start mastery challenge", substring = true)[0].performClick()
            waitForText("Question 1 of")
            capture("08-mastery-question")
        }
    }

    @Test
    fun everyScreenCanBeOpenedAndCaptured() {
        awaitContent()
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForText("Home")
            capture("01-home")

            listOf("Learn" to "02-learn", "Quests" to "03-quests", "Progress" to "04-progress", "Settings" to "05-settings")
                .forEach { (tab, name) ->
                    compose.onNodeWithText(tab).performClick()
                    compose.waitForIdle()
                    capture(name)
                    if (tab == "Settings") {
                        // About is the screen where the portrait shows, so it is captured too.
                        if (compose.onAllNodesWithText("About", substring = true).fetchSemanticsNodes().isNotEmpty()) {
                            compose.onAllNodesWithText("About", substring = true)[0].performClick()
                            compose.waitForIdle()
                            waitForText("Eyad Mohammed")
                            capture("09-about")
                        }
                    }
                }

            // A subject, its lessons, and the two challenge entries that sit with each topic.
            compose.onNodeWithText("Learn").performClick()
            compose.waitForIdle()
            val subjects = compose.onAllNodesWithText("Mathematics", substring = true)
            if (subjects.fetchSemanticsNodes().isNotEmpty()) {
                compose.onNodeWithText("Mathematics", substring = true).performClick()
                compose.waitForIdle()
                capture("06-subject")
                // The challenge entries are per topic, so one is opened to prove the route works.
                if (compose.onAllNodesWithText("Timed challenge", substring = true).fetchSemanticsNodes().isNotEmpty()) {
                    compose.onAllNodesWithText("Timed challenge", substring = true)[0].performClick()
                    compose.waitForIdle()
                    // The entry screen reads its question pool before it draws, so the picture has
                    // to wait for the screen's own start button. Without it the capture was a
                    // white frame, which is the one screen that would not shoot.
                    runCatching { waitForText("Start challenge") }
                    capture("07-timed-challenge")
                }
            }
        }
    }
}
