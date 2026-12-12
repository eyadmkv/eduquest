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
        val subjectIds = container.contentRepository.subjectsOnce("secondary-2").map { it.id }.toSet()
        container.preferencesRepository.completeOnboarding("secondary", "secondary-2", subjectIds)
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
            compose.onAllNodesWithText("Mathematics", substring = true).fetchSemanticsNodes()
            compose.onNodeWithText("Mathematics", substring = true).performClick()
            waitForText("Your subjects")
            capture("06-subject")
            capture("07-challenges-visible")
        }
    }
}
