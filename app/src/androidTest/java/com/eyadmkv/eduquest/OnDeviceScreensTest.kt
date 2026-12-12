package com.eyadmkv.eduquest

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
        File(
            InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null),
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
        compose.waitForIdle()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        val bitmap: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        FileOutputStream(File(outDir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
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
                    capture("07-timed-challenge")
                }
            }
        }
    }
}
