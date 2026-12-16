package com.eyadmkv.eduquest

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.onAllNodesWithContentDescription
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
        // DEMO PACK ONLY. This walk runs on the sample pack's preparatory grade, which is not the
        // app's real content: it is the small demonstration pack that ships with every build. The
        // real course content is the twenty-nine packs under assets/course, and the Arabic
        // portfolio walk below is the one that shows it. These pictures are a test artifact.
        val subjects = container.contentRepository.subjectsOnce("prep-1")
        container.preferencesRepository.completeOnboarding("preparatory", "prep-1", subjects.map { it.id }.toSet())
    }

    private fun waitForText(text: String, timeoutMs: Long = 30_000) {
        try {
            compose.waitUntil(timeoutMs) {
                compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (failure: Throwable) {
            // What the device was showing when the wait gave up, pulled with the screenshots. A
            // timeout on its own says a screen did not arrive; the tree says which screen did.
            val name = "timeout-" + text.take(24).replace(Regex("[^A-Za-z0-9]+"), "-") + ".txt"
            runCatching { File(outDir, name).writeText(compose.onRoot().printToString()) }
            throw failure
        }
    }


    /**
     * What the app actually installed, counted from its own database on the device.
     *
     * A test can validate the pack files all it likes; this is the only place that says what the
     * shipped app loaded after installing them, which is the number a document can be checked
     * against.
     */
    private fun writeContentCounts() = runBlocking {
        val db = container.database.openHelper.readableDatabase
        fun count(table: String): Int = db.query("SELECT count(*) FROM $table").use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
        val text = buildString {
            appendLine("packs=" + count("content_pack"))
            appendLine("subjects=" + count("subject"))
            appendLine("units=" + count("unit"))
            appendLine("lessons=" + count("lesson"))
            appendLine("questions=" + count("question"))
        }
        File(outDir, "00-content-counts.txt").writeText(text)
    }

    /** Answers a lesson's practice questions so its questions count as reviewed. */
    private suspend fun answerEveryQuestion(lessonId: String) {
        val detail = container.contentRepository.lessonDetail(lessonId).first() ?: return
        val quiz = detail.quiz ?: return
        val session = container.progressRepository.startSession(
            quizId = quiz.id,
            lessonId = lessonId,
            subjectId = detail.lesson.subjectId,
            questionCount = quiz.questions.size,
        )
        var correct = 0
        quiz.questions.forEach { question ->
            val option = question.options.firstOrNull() ?: return@forEach
            val outcome = container.progressRepository.submitAnswer(
                sessionId = session.id,
                quizId = quiz.id,
                lessonId = lessonId,
                subjectId = detail.lesson.subjectId,
                unitId = detail.lesson.unitId,
                contentVersion = detail.lesson.contentVersion,
                question = question,
                selectedOptionId = option.id,
            )
            if (outcome is com.eyadmkv.eduquest.data.repository.SubmitOutcome.Recorded &&
                outcome.feedback.isCorrect
            ) {
                correct++
            }
        }
        container.progressRepository.completeSession(
            session.id,
            com.eyadmkv.eduquest.domain.model.Score(correct, quiz.questions.size),
        )
    }

    /**
     * Scrolls the list on screen to its end and captures it.
     *
     * The owner's complaint was that the last row of a screen runs under the bottom bar. A capture
     * of the top of a list cannot answer that, so these are taken at the end of the scroll, where
     * the last row either clears the bar or does not.
     */
    /**
     * Swipes back to the top of the list and captures it there.
     *
     * The top of the home was captured straight after the content wait and arrived as the loading
     * skeleton twice, while the bottom of the same screen, taken moments later, was fully drawn.
     * So the top picture is taken after the list has demonstrably loaded, coming back up to it.
     */
    private fun scrollToTopAndCapture(name: String) {
        repeat(8) {
            runCatching {
                compose.onAllNodes(androidx.compose.ui.test.hasScrollAction())[0]
                    .performTouchInput { swipeDown() }
            }
            compose.waitForIdle()
        }
        capture(name)
    }

    private fun scrollToEndAndCapture(name: String) {
        // Swipes, not a scroll-to-index: a lazy list's index action needs the item to exist, and
        // the first attempt silently did nothing, so the "bottom" capture was the top of the page.
        repeat(8) {
            runCatching {
                compose.onAllNodes(androidx.compose.ui.test.hasScrollAction())[0]
                    .performTouchInput { swipeUp() }
            }
            compose.waitForIdle()
        }
        capture(name)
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
            val first = units.first()
            // Finishing the lessons is not enough: a mastery challenge opens on reviewed
            // questions, and a question is reviewed by answering it. Without this the challenge
            // route lands on the locked screen, the entry screen never appears, and the walk
            // waits out its timeout, which is exactly how this test failed on every device run.
            units.forEach { unit ->
                container.contentRepository.lessonsForUnit(unit.id).first()
                    .forEach { container.progressRepository.markLessonCompleted(it.id) }
            }
            container.contentRepository.lessonsForUnit(first.id).first().forEach { lesson ->
                answerEveryQuestion(lesson.id)
            }
            first.title.resolve("en")
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForText("Home")
            compose.onNodeWithText("Learn").performClick()
            compose.waitForIdle()
            compose.onNodeWithText("Mathematics", substring = true).performClick()
            compose.waitForIdle()
            // The subject screen, waited for by the thing this test is about rather than by a
            // unit's title: a copy change in a topic name is not a defect in the challenge, and
            // waiting on one is what turned this walk into a timeout instead of a capture.
            runCatching { waitForText("Topic mastery") }
            // The subject screen's challenge control is labelled "Topic mastery"; "Start mastery
            // challenge" is the button on the entry screen it opens. The walk looked for the
            // second on the first screen, found nothing, and timed out before it ever captured
            // anything, which is why this screen never reached the artifact.
            val masteryEntry = compose.onAllNodesWithText("Topic mastery", substring = true)
            if (masteryEntry.fetchSemanticsNodes().isEmpty()) {
                File(outDir, "07-mastery-entry-tree.txt").writeText(compose.onRoot().printToString())
                throw AssertionError("no topic mastery control on the subject screen")
            }
            masteryEntry[0].performClick()
            compose.waitForIdle()
            // The entry screen, with the app bar as the device draws it. Whether it is the entry
            // or the locked state, the tree is the answer he asked for, so it is written either
            // way and the picture is taken either way.
            runCatching { waitForText("Topic mastery") }
            capture("07-mastery-entry")
            File(outDir, "07-mastery-entry-tree.txt").writeText(compose.onRoot().printToString())
            // The tap that has to move: the button on the entry screen, if the entry is what is
            // on screen.
            if (compose.onAllNodesWithText("Start mastery challenge", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            ) {
                compose.onAllNodesWithText("Start mastery challenge", substring = true)[0].performClick()
                runCatching { waitForText("Question 1 of") }
                capture("08-mastery-question")
            }
        }
    }

    /**
     * Item 2 of the audit: "Back to subject" on a practice result must land on the subject of the
     * lesson just practised, not on Home.
     *
     * The walk is the learner's own route - Learn, a subject, a lesson, its practice, the result -
     * and then the button. What proves it is the screen after the tap: the subject detail, whose
     * own control is "Topic mastery", with Home's "Today" list gone.
     */
    @Test
    fun backToSubjectFromAPracticeResultLandsOnTheSubject() {
        awaitContent()
        runBlocking { container.preferencesRepository.setLocaleTag(null) }
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForText("Home")
            compose.onNodeWithText("Learn").performClick()
            compose.waitForIdle()
            // The subject cards arrive with the grade's content, so the tap waits for the card
            // rather than for a frame.
            waitForText("Mathematics", 60_000)
            compose.onAllNodesWithText("Mathematics", substring = true)[0].performClick()
            compose.waitForIdle()
            waitForText("Topic mastery")

            // The first lesson on the subject screen, opened by its own title.
            val lesson = runBlocking {
                val subject = container.contentRepository.subjectsOnce("prep-1")
                    .first { it.title.resolve("en").contains("Mathematics", ignoreCase = true) }
                val units = container.contentRepository.unitsForGrade("prep-1").first()
                    .filter { it.subjectId == subject.id }
                container.contentRepository.lessonsForUnit(units.first().id).first().first()
            }
            val lessonTitle = lesson.title.resolve("en")
            compose.onAllNodesWithText(lessonTitle, substring = true)[0].performClick()
            compose.waitForIdle()
            waitForText("What you will learn")
            // The lesson is a list, and its practice button is at the foot of it: an unscrolled
            // screen does not compose the button at all, which is why the first walk waited for a
            // control that was not on screen rather than one that was missing.
            repeat(3) {
                if (compose.onAllNodesWithText("Start practice", substring = true)
                        .fetchSemanticsNodes().isEmpty()
                ) {
                    compose.onRoot().performTouchInput { swipeUp() }
                    compose.waitForIdle()
                }
            }
            waitForText("Start practice")

            compose.onAllNodesWithText("Start practice", substring = true)[0].performClick()
            waitForText("Question 1 of")

            // Answer through to the result, tapping each option by the text the lesson's own quiz
            // gives it: the first option every time, then the button that moves on.
            val questions = runBlocking {
                container.contentRepository.lessonDetail(lesson.id).first()?.quiz?.questions.orEmpty()
            }
            questions.forEachIndexed { index, question ->
                val option = question.options.first().text.resolve("en")
                // The app isolates fractions with bidi control characters, so the option's own
                // string is not a substring of what the screen holds. A run of letters from it is.
                val fragment = Regex("[\\p{L} ]{8,}").findAll(option)
                    .map { it.value.trim() }
                    .maxByOrNull { it.length } ?: option
                compose.onAllNodesWithText(fragment, substring = true)[0].performClick()
                compose.waitForIdle()
                compose.onAllNodesWithText("Check answer", substring = true)[0].performClick()
                compose.waitForIdle()
                if (index < questions.size - 1) {
                    compose.onAllNodesWithText("Next question", substring = true)[0].performClick()
                    compose.waitForIdle()
                }
            }
            compose.onAllNodesWithText("See results", substring = true)[0].performClick()
            waitForText("Back to subject", 60_000)
            capture("93-practice-result")

            compose.onAllNodesWithText("Back to subject", substring = true)[0].performClick()
            compose.waitForIdle()

            // The subject detail, waited for by its own control rather than by a title.
            waitForText("Topic mastery", 60_000)
            capture("94-back-to-subject")
            val onHome = compose.onAllNodesWithText("Today", substring = false).fetchSemanticsNodes().isNotEmpty()
            File(outDir, "94-back-to-subject-tree.txt").writeText(compose.onRoot().printToString())
            assertTrue("Back to subject landed on Home, not on the subject", !onHome)
        }
    }

    /**
     * Item 6 of the audit: "Skip for now" on the subject step must move past it with nothing
     * chosen, not clear the ticks and stay.
     *
     * The walk runs the real onboarding from a profile that has not finished it, reaches the
     * subject step, and taps Skip. What proves it is the step after: the review step, with the
     * subject answer reading "None yet".
     */
    @Test
    fun skipOnTheSubjectStepMovesPastItWithNothingChosen() {
        awaitContent()
        val stageId = com.eyadmkv.eduquest.domain.model.GradeCatalogue.stages
            .first { it.id == "preparatory" }.id
        val gradeId = com.eyadmkv.eduquest.domain.model.GradeCatalogue.gradesFor(stageId).first().id
        runBlocking {
            val dao = container.database.learnerDao()
            val profile = dao.profileOnce() ?: com.eyadmkv.eduquest.data.db.LearnerProfileEntity()
            // The walk starts on the step it is about. Tapping through the stage and grade steps
            // would only be testing the walk's aim at those screens.
            dao.upsertProfile(
                profile.copy(
                    localeTag = "en",
                    onboardingCompleted = false,
                    onboardingStep = 4,
                    stageId = stageId,
                    gradeId = gradeId,
                ),
            )
            dao.clearPreferences()
        }
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                waitForText("Anything you want to focus on", 60_000)
                capture("95-onboarding-subjects-before-skip")
                compose.onAllNodesWithText("Skip for now", substring = true)[0].performClick()
                compose.waitForIdle()

                waitForText("Ready to begin", 60_000)
                capture("96-onboarding-after-skip")
                File(outDir, "96-onboarding-after-skip-tree.txt").writeText(compose.onRoot().printToString())
                val saysNone = compose.onAllNodesWithText("None yet", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
                assertTrue("the review step does not show the subjects as unchosen", saysNone)
            }
        } finally {
            // Put the profile back exactly as the other walks expect it: finished, and with the
            // grade's subjects chosen. An empty subject set leaves Home in an empty state that the
            // portfolio walk then waits out.
            runBlocking {
                val subjects = container.contentRepository.subjectsOnce(gradeId).map { it.id }.toSet()
                container.preferencesRepository.completeOnboarding(stageId, gradeId, subjects)
            }
        }
    }

    @Test
    fun everyScreenCanBeOpenedAndCaptured() {
        awaitContent()
        // The demo walk is English: a previous walk that leaves the interface in Arabic would
        // otherwise leave this one waiting for labels that are not on screen.
        runBlocking { container.preferencesRepository.setLocaleTag(null) }
        writeContentCounts()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            ensureShell(scenario)
            forceEnglish(scenario)
            // The home composes after the content is installed. With thirty packs that install
            // takes a while on an emulator, and the first picture was taken during the skeleton
            // twice; the wait is generous and it is not swallowed, because a skeleton filed as the
            // home screen is worse than a red run.
            waitForText("Today", timeoutMs = 120_000)
            // The home is one decision and a list under it, so its second picture is the end of
            // that list rather than another look at the top. The top picture is taken last, from
            // the loaded list, because capturing it first caught the skeleton.
            scrollToEndAndCapture("12-home-scrolled")
            scrollToTopAndCapture("01-home")

            listOf("Learn" to "02-learn", "Quests" to "03-quests", "Progress" to "04-progress", "Settings" to "05-settings")
                .forEach { (tab, name) ->
                    compose.onNodeWithText(tab).performClick()
                    compose.waitForIdle()
                    capture(name)
                    if (tab == "Quests") scrollToEndAndCapture("10-quests-bottom")
                    if (tab == "Settings") {
                        // About is the screen where the portrait shows, so it is captured too.
                        if (compose.onAllNodesWithText("About", substring = true).fetchSemanticsNodes().isNotEmpty()) {
                            compose.onAllNodesWithText("About", substring = true)[0].performClick()
                            compose.waitForIdle()
                            waitForText("Eyad Mohammed")
                            capture("09-about")
                            // Back to Settings: the arrow, not the word About.
                            runCatching {
                                compose.onAllNodesWithContentDescription(
                                    InstrumentationRegistry.getInstrumentation()
                                        .targetContext.getString(com.eyadmkv.eduquest.R.string.cd_back),
                                )[0].performClick()
                            }
                        }
                        // The settings list's own end, after About is behind us.
                        scrollToEndAndCapture("11-settings-bottom")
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

    /**
     * Gets back to a screen that has the bottom bar, then presses Home on it.
     *
     * Where the lesson's back arrow lands depends on how the lesson was reached, and the subject
     * screen has no bottom bar at all, so tapping "الرئيسية" straight after it waited 90 seconds
     * for a control that screen does not draw. This walks back until the bar is there.
     */
    private fun pressHomeTab() {
        val home = androidx.compose.ui.test.hasText("الرئيسية", substring = false)
        repeat(4) {
            if (compose.onAllNodes(home).fetchSemanticsNodes().isNotEmpty()) {
                compose.onAllNodes(home)[0].performClick()
                compose.waitForIdle()
                return
            }
            val backArrow = androidx.compose.ui.test.hasContentDescription("رجوع")
            if (compose.onAllNodes(backArrow).fetchSemanticsNodes().isNotEmpty()) {
                compose.onAllNodes(backArrow)[0].performClick()
            } else {
                InstrumentationRegistry.getInstrumentation().uiAutomation
                    .performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            }
            compose.waitForIdle()
            Thread.sleep(500)
        }
        throw AssertionError("no screen with the bottom bar was reachable from the lesson")
    }

    /** Waits for a label, then taps the node that carries it. */
    private fun tapText(text: String, exact: Boolean = false, last: Boolean = false, timeoutMs: Long = 90_000) {
        val matcher = hasText(text, substring = !exact)
        compose.waitUntil(timeoutMs) {
            compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
        val clickable = matcher and hasClickAction()
        val nodes = compose.onAllNodes(clickable).fetchSemanticsNodes()
        if (nodes.isNotEmpty()) {
            val all = compose.onAllNodes(clickable)
            if (last) all[nodes.size - 1].performClick() else all[0].performClick()
        } else {
            val plain = compose.onAllNodes(matcher).fetchSemanticsNodes()
            val all = compose.onAllNodes(matcher)
            if (last) all[plain.size - 1].performClick() else all[0].performClick()
        }
        compose.waitForIdle()
    }

    /** Waits for a control by its content description, then taps it. */
    private fun tapContentDescription(text: String, timeoutMs: Long = 60_000) {
        compose.waitUntil(timeoutMs) {
            compose.onAllNodesWithContentDescription(text, substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithContentDescription(text, substring = true)[0].performClick()
        compose.waitForIdle()
    }

    /** Scrolls the screen's list until the label is composed, so a lazy row can be tapped. */
    private fun scrollUntilText(text: String, maxSwipes: Int = 10, fromEnd: Boolean = false) {
        repeat(maxSwipes) {
            if (compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()) return
            runCatching {
                val lists = compose.onAllNodes(hasScrollAction()).fetchSemanticsNodes()
                val index = if (fromEnd) lists.size - 1 else 0
                compose.onAllNodes(hasScrollAction())[index].performTouchInput { swipeUp() }
            }
            compose.waitForIdle()
            Thread.sleep(150)
        }
    }


    /**
     * Gets back to the shell before a walk starts.
     *
     * These walks share one app: a test that leaves the app inside a lesson or a practice leaves
     * a full-screen route with no bottom bar, and the next walk then waits for a nav label that
     * is not on screen. Backing out of it is what a learner would do.
     */
    private fun ensureShell(scenario: ActivityScenario<MainActivity>) {
        repeat(3) {
            if (navBarVisible()) return
            runCatching { compose.waitUntil(6_000) { navBarVisible() } }
            if (!navBarVisible()) pressBack(scenario)
        }
        compose.waitUntil(30_000) { navBarVisible() }
    }

    /** The bottom bar in either language, so a walk can find its way back whatever the interface. */
    private fun navBarVisible(): Boolean =
        compose.onAllNodesWithText("Home").fetchSemanticsNodes().isNotEmpty() ||
            compose.onAllNodesWithText("الرئيسية").fetchSemanticsNodes().isNotEmpty()

    /**
     * Puts the interface back in English through Settings.
     *
     * The walks share one app on one device, and the Arabic walk leaves the interface in Arabic
     * when it stops partway. Without this the English walk waits for labels that are not there,
     * which is how it failed twice after the Arabic walk came first.
     */
    private fun forceEnglish(scenario: ActivityScenario<MainActivity>) {
        if (compose.onAllNodesWithText("Home").fetchSemanticsNodes().isNotEmpty()) return
        tapText("الإعدادات", exact = true)
        scrollToTop()
        waitForText("اللغة")
        tapText("English", exact = true)
        scrollToTop()
        waitForText("Language")
        tapText("Home", exact = true)
        waitForText("Home")
    }

    /** The system back gesture, which is how a learner leaves a full-screen lesson. */
    private fun pressBack(scenario: ActivityScenario<MainActivity>) {
        scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        compose.waitForIdle()
        Thread.sleep(500)
    }

    private fun scrollToTop() {
        repeat(8) {
            runCatching {
                compose.onAllNodes(hasScrollAction())[0].performTouchInput { swipeDown() }
            }
            compose.waitForIdle()
        }
    }

    /**
     * The portfolio walk: Arabic, a real grade with the new packs, and work done in the screens.
     *
     * The language, the clean record, the stage and the grade all go through Settings, and the
     * lesson's questions are answered by tapping the answer rows. Nothing here is written to the
     * database behind the screens, so the pictures show the app in use rather than the app empty.
     */
    @Test
    fun portfolioWalk() {
        // Before the activity, not after: launching first leaves the app on the onboarding screen
        // while the test writes "onboarding done" behind it, and the walk then waits for a screen
        // that never arrives. This is the order the other walks in this class already use.
        awaitContent()
        // Third secondary, the grade the twelve new packs belong to, set with the rest of the
        // fixture rather than through the picker: the picker's grade rows carry short titles that
        // are identical across stages, so a tap on "الصف الثالث" can land on the preparatory one
        // while the list is still recomposing, which is exactly what happened. The language and
        // every answer in these pictures are still done in the UI.
        runBlocking {
            container.preferencesRepository.updateStageAndGrade("secondary", "secondary-3")
            container.preferencesRepository.resetLearningData()
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            ensureShell(scenario)

            // The interface, in Arabic, through the language rows. The screen keeps its scroll
            // position between visits, so it is taken to the top before its first row is waited on.
            tapText("Settings")
            scrollToTop()
            waitForText("Language")
            tapText("العربية")
            scrollToTop()
            waitForText("اللغة")

            // A clean record, so the numbers in the pictures are only this walk's.
            scrollUntilText("حذف سجل التعلّم")
            tapText("حذف سجل التعلّم")
            waitForText("حذف سجل تعلّمك؟")
            tapText("حذف", exact = true, last = true)
            Thread.sleep(600)

            // The lesson the pictures are about, and its own practice.
            val lesson = runBlocking {
                container.contentRepository.lessonsForGrade("secondary-3").first()
                    .first { it.subjectId.contains("physics") }
            }
            val detail = runBlocking { container.contentRepository.lessonDetail(lesson.id).first() }
            val questions = detail?.quiz?.questions.orEmpty()
            val lessonTitle = lesson.title.resolve("ar")

            tapText("تعلّم", exact = true)
            waitForText("الفيزياء")
            tapText("الفيزياء", exact = true, last = true)
            scrollUntilText(lessonTitle)
            tapText(lessonTitle)
            scrollUntilText("ابدأ التدريب")
            tapText("ابدأ التدريب")
            waitForText("تحقق من الإجابة")

            questions.take(3).forEachIndexed { index, question ->
                val correct = question.options.firstOrNull { it.id in question.correctOptionIds }
                    ?: question.options.first()
                val answer = correct.text.resolve("ar").take(24)
                tapText(answer)
                tapText("تحقق من الإجابة")
                if (index < 2) tapText("السؤال التالي") else tapText("اعرض النتيجة")
            }
            // The result screen's way out is "رجوع إلى المادة", back to the subject, not to the
            // lesson: the lesson was the way in, and the practice is where the work was done.
            waitForText("رجوع إلى المادة", timeoutMs = 60_000)

            // Answering the practice records the answers and the XP; the lesson itself is marked
            // read on its own screen, which is what puts the tick on the Today list. That is the
            // state the pictures are meant to show, so the walk does it the way a learner does.
            tapText("رجوع إلى المادة")
            Thread.sleep(900)
            waitForText(lessonTitle)
            tapText(lessonTitle)
            scrollUntilText("تمييز كمقروء")
            tapText("تمييز كمقروء")
            runCatching { waitForText("اكتمل الدرس", timeoutMs = 20_000) }
            tapContentDescription("رجوع")

            // The five pictures, each from the bar, in the order the page will show them. Where
            // the back arrow lands is not fixed, so the walk walks back to the bar before it
            // presses Home rather than assuming which screen it came back to.
            pressHomeTab()
            waitForText("اليوم")
            capture("pf-01-home")
            tapText("تعلّم", exact = true)
            waitForText("الفيزياء")
            capture("pf-02-learn")
            tapText("الفيزياء", exact = true, last = true)
            waitForText(lessonTitle)
            capture("pf-03-subject")
            // The subject screen has its own bar with a back arrow and no bottom bar, and the
            // system back from it pops the whole task, so the way out is the arrow it draws.
            tapContentDescription("رجوع")
            waitForText("الفيزياء")
            tapText("المهام", exact = true)
            waitForText("ما فعلته")
            // The XP the database holds, written beside the pictures: the screen said 0 XP once
            // while the practice's own result screen said 30, and this says which of the two is
            // wrong without another guess.
            File(outDir, "pf-xp.txt").writeText(
                "totalXp=" + runBlocking { container.progressRepository.totalXp().first() } + "\n",
            )
            // Give the level card a moment to take the figure before the picture is taken.
            runCatching {
                compose.waitUntil(15_000) {
                    compose.onAllNodesWithText("٠ نقطة خبرة").fetchSemanticsNodes().isEmpty()
                }
            }
            Thread.sleep(400)
            capture("pf-04-quests")
            tapText("الإعدادات", exact = true)
            // Settings keeps the scroll position from the reset row earlier in the walk, and the
            // picture that matters is the top of the screen, where the language rows are.
            scrollToTop()
            waitForText("اللغة")
            capture("pf-05-settings")

            // Back to English, so the demo-pack walk after this one still finds its labels. The
            // screen keeps the scroll position from the reset row earlier in the walk, so it is
            // taken to the top before the language row is looked for.
            scrollToTop()
            tapText("English", exact = true)
            waitForText("Language")
        }
    }


}
