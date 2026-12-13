package com.eyadmkv.eduquest.screenshot

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.EduQuestApplication
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.data.repository.AssetPackReader
import com.eyadmkv.eduquest.data.repository.LessonDetail
import com.eyadmkv.eduquest.feature.learn.LearnViewModel
import com.eyadmkv.eduquest.feature.learn.SubjectDetailViewModel
import com.eyadmkv.eduquest.feature.learn.SubjectDetailScreen
import com.eyadmkv.eduquest.feature.learn.LearnScreen
import com.eyadmkv.eduquest.feature.lesson.LessonScreen
import com.eyadmkv.eduquest.feature.lesson.LessonViewModel
import com.eyadmkv.eduquest.feature.progress.ProgressScreen
import com.eyadmkv.eduquest.feature.progress.ProgressViewModel
import com.eyadmkv.eduquest.feature.quests.QuestsScreen
import com.eyadmkv.eduquest.feature.quests.QuestsViewModel
import com.eyadmkv.eduquest.feature.quiz.QuizScreen
import com.eyadmkv.eduquest.feature.quiz.QuizViewModel
import com.eyadmkv.eduquest.feature.quiz.ResultScreen
import com.eyadmkv.eduquest.feature.settings.ContentPacksScreen
import com.eyadmkv.eduquest.feature.settings.ContentPacksViewModel
import com.eyadmkv.eduquest.feature.settings.SettingsScreen
import com.eyadmkv.eduquest.feature.settings.SettingsViewModel
import com.eyadmkv.eduquest.ui.EduQuestApp
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the shipped screens with real data on the JVM.
 *
 * The content comes from the bundled pack installed through the real installer, and the
 * progress numbers come from real attempts written through the real repository. Nothing here is
 * a mock-up: a screenshot that shows two lessons completed means two lessons were completed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val app: EduQuestApplication get() = ApplicationProvider.getApplicationContext()
    private val container get() = app.container

    // Content ids are stored namespaced by their pack, so the fixtures resolve them from the
    // repository instead of hardcoding a bare id that only exists inside a pack file.
    private fun lessonEndingWith(suffix: String): String = runBlocking {
        container.contentRepository.lessonsForGrade("prep-1").first()
            .first { it.id.endsWith(suffix) }.id
    }

    private fun subjectEndingWith(suffix: String): String = runBlocking {
        container.contentRepository.subjectsOnce("prep-1").first { it.id.endsWith(suffix) }.id
    }

    private val mathLesson get() = lessonEndingWith(":math.prep1.fractions.lesson-01")
    private val scienceLesson get() = lessonEndingWith(":science.prep1.matter.lesson-01")

    @Before
    fun seed() = runBlocking {
        container.contentRepository.install(
            AssetPackReader(app.assets).read("sample-pack"),
        )
        container.preferencesRepository.completeOnboarding("preparatory", "prep-1", setOf(subjectEndingWith(":math")))

        // A completed lesson and a part-finished one, written through the real repository.
        practice(mathLesson, answers = listOf(0, 1, 0, 0), markComplete = true)
        practice(scienceLesson, answers = listOf(1, 2, 0), markComplete = false)
    }

    /** Answers the first questions of a lesson, correctly or not, then optionally completes it. */
    private suspend fun practice(lessonId: String, answers: List<Int>, markComplete: Boolean) {
        val detail: LessonDetail = container.contentRepository.lessonDetail(lessonId).first() ?: return
        val quiz = detail.quiz ?: return
        val session = container.progressRepository.startSession(
            quizId = quiz.id,
            lessonId = lessonId,
            subjectId = detail.lesson.subjectId,
            questionCount = quiz.questions.size,
        )
        var correct = 0
        answers.forEachIndexed { index, pick ->
            val question = quiz.questions.getOrNull(index) ?: return@forEachIndexed
            val option = question.options.getOrNull(pick % question.options.size) ?: return@forEachIndexed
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
            if (outcome is com.eyadmkv.eduquest.data.repository.SubmitOutcome.Recorded && outcome.feedback.isCorrect) correct++
        }
        container.progressRepository.completeSession(
            session.id,
            com.eyadmkv.eduquest.domain.model.Score(correct, quiz.questions.size),
        )
        if (markComplete) container.progressRepository.markLessonCompleted(lessonId)
    }

    /** Waits until real data has arrived, then captures. Loading states are not screenshots. */
    // The CI runner is slower and busier than this machine: a 15 second budget timed out on a
    // different render test on each of three runs, which is a budget problem rather than three
    // defects. Forty-five seconds still lost a different onboarding screen on two runs after the
    // pack count grew to thirty, so the budget is three minutes: a slow pass is honest and a
    // flaky red is not.
    private fun waitForText(text: String, timeoutMs: Long = 180_000) {
        try {
            composeRule.waitUntil(timeoutMs) {
                composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (failure: Throwable) {
            // What was on screen when the wait gave up. A timeout with no tree is a number; with
            // the tree it says which screen the app was actually showing.
            println("waitForText(\"$text\") timed out. Tree follows:")
            println(runCatching { composeRule.onRoot().printToString() }.getOrElse { "tree unavailable: $it" })
            throw failure
        }
    }

    /**
     * Reads the text that actually rendered and fails on a plural mistake.
     *
     * This is deliberately a render-level check: a singular count followed by a plural noun is
     * invisible in the source and obvious on the screen, so the assertion runs against the
     * semantics tree of every captured screen rather than against the string resources.
     */
    private fun assertNoPluralBugs() {
        // Read the text that actually rendered, not the string resources. The match uses a
        // look-behind so "0 of 11 lessons complete" is not mistaken for the bug in "1 lessons":
        // a real mistake has the count standing on its own.
        val wrongForms = listOf(
            "1 lessons", "1 questions", "1 answers", "1 days", "1 sessions",
            "1 active days", "1 questions answered", "1 lessons completed",
            "day days", "days days", "1 practice sessions",
        )
        val rendered = composeRule.onAllNodesWithText("", substring = true, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .flatMap { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty() }
            .map { it.text }
        val offenders = wrongForms.filter { form ->
            val pattern = Regex("(?<![0-9])" + Regex.escape(form))
            rendered.any { pattern.containsMatchIn(it) }
        }
        assertTrue("plural bug rendered on this screen: $offenders", offenders.isEmpty())
    }

    /**
     * Every tappable thing must say what it is.
     *
     * A clickable node with no text, no content description and no state description is silent to
     * a screen reader, which is the same as a button that does nothing for those users.
     */
    private fun assertEveryActionIsLabelled() {
        val unlabelled = composeRule
            .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
            .fetchSemanticsNodes()
            .filter { node ->
                node.config.getOrNull(SemanticsProperties.Text).isNullOrEmpty() &&
                    node.config.getOrNull(SemanticsProperties.ContentDescription).isNullOrEmpty() &&
                    node.config.getOrNull(SemanticsProperties.StateDescription).isNullOrEmpty()
            }
            .map { node -> "node ${node.id} at ${node.boundsInRoot}" }
        assertTrue("unlabelled clickable nodes: $unlabelled", unlabelled.isEmpty())
    }

    /**
     * Every tappable thing must be reachable without scrolling.
     *
     * A screen that lays a primary action out below variable-length content pushes that action
     * past the bottom edge, where it is composed but cannot be tapped. That is invisible to a
     * unit test and to a single-viewport screenshot, so it is checked here against the real
     * bounds of every clickable node that has no scrollable ancestor to rescue it.
     */
    private fun assertEveryActionIsReachable() {
        val root = composeRule.onRoot().fetchSemanticsNode()
        val rootBounds = root.boundsInRoot
        val offenders = mutableListOf<String>()

        fun label(node: androidx.compose.ui.semantics.SemanticsNode): String =
            node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
                ?: "unlabelled node ${node.id}"

        fun walk(node: androidx.compose.ui.semantics.SemanticsNode, insideScroll: Boolean) {
            val config = node.config
            val scrollable = insideScroll ||
                config.contains(SemanticsProperties.VerticalScrollAxisRange) ||
                config.contains(SemanticsProperties.HorizontalScrollAxisRange)
            if (!scrollable && config.contains(SemanticsActions.OnClick)) {
                val bounds = node.boundsInRoot
                if (bounds.bottom > rootBounds.bottom + 1f || bounds.top < rootBounds.top - 1f) {
                    offenders.add("\"${label(node)}\" at $bounds, screen is $rootBounds")
                }
            }
            node.children.forEach { child -> walk(child, scrollable) }
        }

        walk(root, false)
        assertTrue("actions pushed off the screen: $offenders", offenders.isEmpty())
    }

    private fun waitForContentDescription(id: Int, timeoutMs: Long = 20_000) {
        val text = app.getString(id)
        composeRule.waitUntil(timeoutMs) {
            composeRule.onAllNodesWithContentDescription(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForResourceText(id: Int, timeoutMs: Long = 20_000) {
        val text = app.getString(id)
        composeRule.waitUntil(timeoutMs) {
            composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** Taps a bottom-navigation tab, waiting for the bar to exist before touching it. */
    private fun openTab(label: String) {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(label).performClick()
        composeRule.waitForIdle()
    }

    private fun capture(name: String) {
        composeRule.waitForIdle()
        assertNoPluralBugs()
        assertEveryActionIsLabelled()
        assertEveryActionIsReachable()
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun home() {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText("Your subjects")
        capture("03-home")
    }

    @Test
    fun learn() {
        val vm = LearnViewModel(container)
        composeRule.setContent {
            TestTheme {
                LearnScreen(viewModel = vm, contentPadding = PaddingValues(0.dp), onOpenSubject = {}, onOpenSettings = {})
            }
        }
        waitForText("Mathematics")
        capture("04-learn")
    }

    @Test
    fun progress() {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        composeRule.waitForIdle()
        openTab("Progress")
        waitForText("questions answered")
        capture("05-progress")
    }

    @Test
    fun quests() {
        val vm = QuestsViewModel(container)
        composeRule.setContent {
            TestTheme {
                QuestsScreen(viewModel = vm, contentPadding = PaddingValues(0.dp))
            }
        }
        waitForText("Badges")
        capture("06-quests")
    }

    @Test
    fun subjectDetail() {
        val vm = SubjectDetailViewModel(container)
        composeRule.setContent {
            TestTheme {
                SubjectDetailScreen(
                    subjectId = subjectEndingWith(":math"),
                    viewModel = vm,
                    onBack = {},
                    onOpenLesson = {},
                    onStartPractice = {},
                )
            }
        }
        waitForText("Mathematics")
        capture("07-subject-math")
    }

    /**
     * The provenance line in Arabic, on the two screens where content is studied. The sample pack
     * is a demonstration, so the demonstration sentence is the one that should appear.
     */
    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun subjectDetailArabic() {
        val vm = SubjectDetailViewModel(container)
        composeRule.setContent {
            TestTheme {
                SubjectDetailScreen(
                    subjectId = subjectEndingWith(":math"),
                    viewModel = vm,
                    onBack = {},
                    onOpenLesson = {},
                    onStartPractice = {},
                )
            }
        }
        waitForText("محتوى")
        capture("13f-subject-ar")
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun lessonArabic() {
        val vm = LessonViewModel(container)
        composeRule.setContent {
            TestTheme {
                LessonScreen(lessonId = mathLesson, viewModel = vm, onBack = {}, onStartPractice = {})
            }
        }
        waitForText("محتوى")
        capture("13g-lesson-ar")
    }

    @Test
    @Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-xxhdpi")
    fun lessonEgyptianArabic() {
        val vm = LessonViewModel(container)
        composeRule.setContent {
            TestTheme {
                LessonScreen(lessonId = mathLesson, viewModel = vm, onBack = {}, onStartPractice = {})
            }
        }
        waitForText("محتوى")
        capture("13h-lesson-arz")
    }

    /** The counters in Arabic: the digits must be the reader's own, not Latin ones. */
    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun questsArabic() {
        val vm = QuestsViewModel(container)
        composeRule.setContent {
            TestTheme {
                QuestsScreen(viewModel = vm, contentPadding = PaddingValues(0.dp))
            }
        }
        waitForText("شارات")
        capture("13i-quests-ar")
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun contentPacksArabic() {
        val vm = ContentPacksViewModel(container)
        composeRule.setContent {
            TestTheme {
                ContentPacksScreen(viewModel = vm, onBack = {})
            }
        }
        waitForText("المحتوى المثبّت")
        capture("13j-packs-ar")
    }

    @Test
    @Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-xxhdpi")
    fun questsEgyptianArabic() {
        val vm = QuestsViewModel(container)
        composeRule.setContent {
            TestTheme {
                QuestsScreen(viewModel = vm, contentPadding = PaddingValues(0.dp))
            }
        }
        waitForText("الشارات")
        capture("13k-quests-arz")
    }

    /** The Arabic render pass across the screens a learner moves through. */
    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun learnArabic() {
        val vm = LearnViewModel(container)
        composeRule.setContent {
            TestTheme {
                LearnScreen(viewModel = vm, contentPadding = PaddingValues(0.dp), onOpenSubject = {}, onOpenSettings = {})
            }
        }
        waitForText("الرياضيات")
        capture("13l-learn-ar")
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun progressArabic() {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        composeRule.waitForIdle()
        openTab("تقدّمي")
        waitForText("أسئلة")
        capture("13m-progress-ar")
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun homeArabic() {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText("موادك")
        capture("13n-home-ar")
    }

    @Test
    fun lesson() {
        val vm = LessonViewModel(container)
        composeRule.setContent {
            TestTheme {
                LessonScreen(lessonId = mathLesson, viewModel = vm, onBack = {}, onStartPractice = {})
            }
        }
        waitForText("What you will learn")
        capture("08-lesson")
    }

    @Test
    fun practiceQuestion() {
        val vm = QuizViewModel(container)
        composeRule.setContent {
            TestTheme {
                QuizScreen(lessonId = mathLesson, viewModel = vm, onBack = {}, onFinished = {})
            }
        }
        waitForText("Question 1 of")
        capture("09-practice")
    }

    @Test
    fun practiceFeedback() {
        val vm = QuizViewModel(container)
        composeRule.setContent {
            TestTheme {
                QuizScreen(lessonId = mathLesson, viewModel = vm, onBack = {}, onFinished = {})
            }
        }
        waitForText("Question 1 of")
        // The rendered option carries bidi isolates around the fraction, so it is matched by text.
        composeRule.onNode(
            androidx.compose.ui.test.hasText("1/2", substring = true),
            useUnmergedTree = true,
        ).performClick()
        composeRule.onNodeWithText("Check answer", useUnmergedTree = true).performClick()
        capture("10-practice-feedback")
    }

    /**
     * The answered state on a short screen, which is the state that reached him broken: the
     * wrong-answer banner, the correct-answer line and the explanation card all appear at once,
     * and the action has to still be on screen and tappable.
     */
    private fun captureAnsweredPractice(name: String) {
        val vm = QuizViewModel(container)
        composeRule.setContent {
            TestTheme {
                QuizScreen(lessonId = mathLesson, viewModel = vm, onBack = {}, onFinished = {})
            }
        }
        // The screen renders nothing until the first question is loaded, so the back control is
        // the signal that the question is on screen. Waiting on a plain state value does not pump
        // the main looper under Robolectric the way a semantics query does.
        waitForContentDescription(com.eyadmkv.eduquest.R.string.cd_back)
        composeRule.waitForIdle()
        val locale = vm.state.value.contentLocale
        val question = vm.state.value.currentQuestion!!
        val wrong = question.options.first { it.id !in question.correctOptionIds }
        // The rendered option carries bidi isolates around any fraction (BidiText.isolateFractions),
        // so it is matched by its text rather than by an exact string equality.
        composeRule.onNode(
            androidx.compose.ui.test.hasText(wrong.text.resolve(locale), substring = true),
            useUnmergedTree = true,
        ).performClick()
        composeRule.onNodeWithText(app.getString(com.eyadmkv.eduquest.R.string.quiz_submit), useUnmergedTree = true).performClick()
        waitForResourceText(com.eyadmkv.eduquest.R.string.quiz_incorrect)
        composeRule.waitForIdle()
        // The action after feedback must be visible, not below the fold.
        composeRule.onNodeWithText(app.getString(com.eyadmkv.eduquest.R.string.quiz_next), useUnmergedTree = true)
            .assertIsDisplayed()
        capture(name)
    }

    @Test
    @Config(sdk = [34], qualifiers = "en-rGB-w411dp-h600dp-xxhdpi")
    fun practiceAnsweredShortScreen() = captureAnsweredPractice("23-practice-answered-short")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h600dp-xxhdpi")
    fun practiceAnsweredShortScreenArabic() = captureAnsweredPractice("24-practice-answered-short-ar")

    // ---- splash and onboarding: the launch experience, in both languages ----

    private fun onboardingStep(step: Int, name: String, marker: String) {
        val vm = com.eyadmkv.eduquest.feature.onboarding.OnboardingViewModel(container)
        composeRule.setContent {
            TestTheme {
                com.eyadmkv.eduquest.feature.onboarding.OnboardingFlow(viewModel = vm, onFinished = {})
            }
        }
        composeRule.waitForIdle()
        // The flow restores the step it last persisted, so a single goTo() can arrive before the
        // composition collects the state and the screen never moves. The step is asked for again
        // every half second, at most twenty times: the retry is what makes it land, and the cap is
        // what keeps a miss to ten seconds instead of a suite that runs for half an hour.
        var arrived = false
        repeat(20) {
            if (!arrived) {
                runCatching { vm.goTo(step) }
                arrived = runCatching {
                    composeRule.waitUntil(500) {
                        composeRule.onAllNodesWithText(marker, substring = true)
                            .fetchSemanticsNodes().isNotEmpty()
                    }
                    true
                }.getOrDefault(false)
            }
        }
        assertTrue("the onboarding step should show its heading: $marker", arrived)
        capture(name)
    }

    @Test
    fun splash() {
        composeRule.setContent { TestTheme { com.eyadmkv.eduquest.ui.component.SplashMock() } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/25-splash.png")
    }

    @Test
    fun onboardingLanguage() = onboardingStep(0, "26-onboarding-language", "Choose your language")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun onboardingLanguageArabic() = onboardingStep(0, "27-onboarding-language-ar", "اختر لغتك")

    @Test
    fun onboardingWelcome() = onboardingStep(1, "28-onboarding-welcome", "Study with a plan")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun onboardingWelcomeArabic() = onboardingStep(1, "29-onboarding-welcome-ar", "ادرس بخطة")

    @Test
    fun onboardingStage() = onboardingStep(2, "30-onboarding-stage", "Which stage are you in?")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun onboardingStageArabic() = onboardingStep(2, "31-onboarding-stage-ar", "في أي مرحلة")

    @Test
    fun onboardingGrade() = onboardingStep(3, "32-onboarding-grade", "Which grade?")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun onboardingGradeArabic() = onboardingStep(3, "33-onboarding-grade-ar", "أي صف")

    /**
     * Settings has to be reachable from the app itself, not only from a link on two screens.
     * This drives the real shell: tap the Settings destination in the bottom bar.
     */
    @Test
    fun settingsFromTheBottomBar() {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText("Your subjects")
        openTab("Settings")
        // The first section is the language list; the reset row is further down the lazy list and
        // is not composed until it is scrolled to, so it cannot be the arrival signal.
        waitForText("Language")
        capture("34-settings-destination")
    }

    /**
     * Each year is its own list. Two years of content ship together, so the screen has to group
     * them by the grade the learner is in rather than dump seventeen subjects into one list.
     */
    private fun captureLearnForYear(gradeId: String, name: String, expectedSubjects: Int) {
        val outcomes = runBlocking {
            val reader = AssetPackReader(app.assets)
            val roots = com.eyadmkv.eduquest.data.repository.BundledPack.roots(app.assets)
            val results = roots.map { root -> root to container.contentRepository.install(reader.read(root)) }
            container.preferencesRepository.completeOnboarding("secondary", gradeId, emptySet())
            results
        }
        val rejected = outcomes.filter { it.second !is com.eyadmkv.eduquest.data.repository.InstallResult.Installed }
        org.junit.Assert.assertTrue(
            "packs not installed: " + rejected.joinToString { "${it.first} -> ${it.second}" },
            rejected.isEmpty(),
        )
        val subjects = runBlocking { container.contentRepository.subjectsOnce(gradeId) }
        org.junit.Assert.assertEquals(
            "subjects for " + gradeId + ": " + subjects.map { it.id },
            expectedSubjects,
            subjects.size,
        )
        val vm = LearnViewModel(container)
        composeRule.setContent {
            TestTheme {
                LearnScreen(viewModel = vm, contentPadding = PaddingValues(0.dp), onOpenSubject = {}, onOpenSettings = {})
            }
        }
        waitForText(subjects.first().title.resolve("en"))
        capture(name)
    }

    @Test
    fun learnSecondary1() = captureLearnForYear("secondary-1", "35-learn-secondary-1", 7)

    /**
     * Every subject in a year must have its own mark. Three rows wearing the same glyph in one
     * list reads as a missing asset, so the rule is checked rather than eyeballed.
     */
    @Test
    fun everySubjectInAYearHasItsOwnGlyph() = runBlocking {
        val reader = AssetPackReader(app.assets)
        com.eyadmkv.eduquest.data.repository.BundledPack.roots(app.assets).forEach { root ->
            container.contentRepository.install(reader.read(root))
        }
        listOf("secondary-1" to 7, "secondary-2" to 10).forEach { (gradeId, expected) ->
            val subjects = container.contentRepository.subjectsOnce(gradeId)
            org.junit.Assert.assertEquals(gradeId, expected, subjects.size)
            val keys = subjects.map {
                com.eyadmkv.eduquest.ui.component.canonicalSubjectKey(
                    com.eyadmkv.eduquest.core.designsystem.theme.subjectKey(it.id),
                )
            }
            println("glyph keys for " + gradeId + ": " + subjects.map { it.id } + " -> " + keys)
            org.junit.Assert.assertEquals(
                "two subjects in " + gradeId + " share a glyph: " + keys,
                keys.size,
                keys.toSet().size,
            )
        }
    }

    @Test
    fun learnSecondary2() = captureLearnForYear("secondary-2", "36-learn-secondary-2", 10)

    // ---- navigation motion: the frame in the middle of the transition ----

    private fun capturePushMid(name: String) {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.home_subjects))
        // Start the push from the Learn list: it shows every subject in the year in both
        // languages, so the same test drives English and Arabic without guessing a label.
        openTab(app.getString(com.eyadmkv.eduquest.R.string.nav_learn))
        // The row carries a test tag, so this can never drift from the label the list renders,
        // in English or in Arabic.
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.mainClock.autoAdvance = false
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))[0].performClick()
        // Half of the 300 ms shared-axis push. The clock is pumped frame by frame: a single jump
        // can land after the navigation has settled and show the destination at rest.
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
        composeRule.mainClock.autoAdvance = true
    }

    private fun captureTabMid(name: String, tabRes: Int = com.eyadmkv.eduquest.R.string.nav_learn) {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.home_subjects))
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(app.getString(tabRes)).performClick()
        // Fade-through: at 150 ms the outgoing tab is gone and the incoming one is arriving.
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun navPushMidTransition() = capturePushMid("38-nav-push-mid")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navPushMidTransitionArabic() = capturePushMid("39-nav-push-mid-ar")

    @Test
    fun navTabMidTransition() = captureTabMid("40-nav-tab-mid")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navTabMidTransitionArabic() = captureTabMid("41-nav-tab-mid-ar")

    @Test
    fun navTabQuestsMid() = captureTabMid("44-nav-tab-quests-mid", com.eyadmkv.eduquest.R.string.nav_quests)

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navTabQuestsMidArabic() = captureTabMid("45-nav-tab-quests-mid-ar", com.eyadmkv.eduquest.R.string.nav_quests)

    @Test
    fun navTabProgressMid() = captureTabMid("46-nav-tab-progress-mid", com.eyadmkv.eduquest.R.string.nav_progress)

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navTabProgressMidArabic() = captureTabMid("47-nav-tab-progress-mid-ar", com.eyadmkv.eduquest.R.string.nav_progress)

    @Test
    fun navTabSettingsMid() = captureTabMid("48-nav-tab-settings-mid", com.eyadmkv.eduquest.R.string.nav_settings)

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navTabSettingsMidArabic() = captureTabMid("49-nav-tab-settings-mid-ar", com.eyadmkv.eduquest.R.string.nav_settings)

    /** Home as a switch target: from Learn back to the start tab, caught mid fade-through. */
    private fun captureHomeSwitch(name: String) {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.home_subjects))
        openTab(app.getString(com.eyadmkv.eduquest.R.string.nav_learn))
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(app.getString(com.eyadmkv.eduquest.R.string.nav_home)).performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun navHomeSwitchMid() = captureHomeSwitch("50-nav-tab-home-mid")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navHomeSwitchMidArabic() = captureHomeSwitch("51-nav-tab-home-mid-ar")

    /** First frames of the subject screen after tapping a row: shows its loading shape. */
    @Test
    fun subjectFirstFrames() {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.home_subjects))
        openTab(app.getString(com.eyadmkv.eduquest.R.string.nav_learn))
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.mainClock.autoAdvance = false
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))[0].performClick()
        repeat(2) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onRoot().captureRoboImage("build/screenshots/52-subject-first-frames.png")
        composeRule.mainClock.autoAdvance = true
    }

    /** The three reading-flow skeletons side by side. These are the composables the screens use. */
    @Test
    fun readingSkeletons() {
        composeRule.setContent {
            TestTheme {
                androidx.compose.foundation.layout.Row(
                    androidx.compose.ui.Modifier.fillMaxSize(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
                ) {
                    val m = androidx.compose.ui.Modifier.weight(1f).padding(top = 32.dp)
                    com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton(
                        heights = listOf(56.dp, 24.dp, 24.dp, 24.dp, 24.dp, 24.dp, 120.dp), modifier = m)
                    com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton(
                        heights = listOf(16.dp, 140.dp, 64.dp, 64.dp, 64.dp, 64.dp), modifier = m)
                    com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton(
                        heights = listOf(140.dp, 80.dp, 80.dp, 80.dp, 80.dp), modifier = m)
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/53-reading-skeletons.png")
    }

    @org.junit.After
    fun resetDebugHooks() = com.eyadmkv.eduquest.core.DebugHooks.reset()

    /** Cold start: Home's own first load is held open, so the real loading branch is framed. */
    private fun captureHomeColdStart(name: String) {
        com.eyadmkv.eduquest.core.DebugHooks.loadDelayMs = 60_000
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        // Wait until the start destination has resolved and Home is showing its own loading shape.
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("skeleton"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun homeColdStartSkeleton() = captureHomeColdStart("54-home-cold-start")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun homeColdStartSkeletonArabic() = captureHomeColdStart("55-home-cold-start-ar")

    /** A failed load on the real screen, then a Retry that recovers once the fault is gone. */
    private fun captureHomeError(name: String) {
        com.eyadmkv.eduquest.core.DebugHooks.failLoads = true
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.error_load_title))
        assertEveryActionIsLabelled()
        assertEveryActionIsReachable()
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
        // The fault clears; Retry must bring the real Home back.
        com.eyadmkv.eduquest.core.DebugHooks.failLoads = false
        composeRule.onNodeWithText(app.getString(com.eyadmkv.eduquest.R.string.common_retry)).performClick()
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.home_subjects))
    }

    @Test
    fun homeLoadErrorAndRetry() = captureHomeError("56-home-error")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun homeLoadErrorAndRetryArabic() = captureHomeError("57-home-error-ar")

    /** A failed load on a tab: the tab's own view model is created after the fault is set. */
    private fun captureTabError(name: String, tabRes: Int) {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.home_subjects))
        com.eyadmkv.eduquest.core.DebugHooks.failLoads = true
        openTab(app.getString(tabRes))
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.error_load_title))
        assertEveryActionIsLabelled()
        assertEveryActionIsReachable()
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
        com.eyadmkv.eduquest.core.DebugHooks.failLoads = false
        composeRule.onNodeWithText(app.getString(com.eyadmkv.eduquest.R.string.common_retry)).performClick()
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodesWithText(app.getString(com.eyadmkv.eduquest.R.string.error_load_title)).fetchSemanticsNodes().isEmpty()
        }
    }

    @Test fun errorLearn() = captureTabError("60-error-learn", com.eyadmkv.eduquest.R.string.nav_learn)
    @Test fun errorQuests() = captureTabError("61-error-quests", com.eyadmkv.eduquest.R.string.nav_quests)
    @Test fun errorProgress() = captureTabError("62-error-progress", com.eyadmkv.eduquest.R.string.nav_progress)
    @Test fun errorSettings() = captureTabError("63-error-settings", com.eyadmkv.eduquest.R.string.nav_settings)

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun errorLearnArabic() = captureTabError("64-error-learn-ar", com.eyadmkv.eduquest.R.string.nav_learn)

    /** Failed loads on the three screens a learner reads and answers on, composed directly. */
    private fun captureDetailError(
        name: String,
        tag: String,
        content: @androidx.compose.runtime.Composable () -> Unit,
    ) {
        com.eyadmkv.eduquest.core.DebugHooks.failLoads = true
        composeRule.setContent { TestTheme { content() } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.error_load_title))
        // Each route must reach its own error branch, not merely look like another one.
        composeRule.onNodeWithTag(tag).assertExists()
        assertEveryActionIsLabelled()
        assertEveryActionIsReachable()
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun errorSubject() = captureDetailError("65-error-subject", "error-subject") {
        SubjectDetailScreen(subjectId = subjectEndingWith(":math"),
            viewModel = com.eyadmkv.eduquest.feature.learn.SubjectDetailViewModel(container),
            onBack = {}, onOpenLesson = {}, onStartPractice = {})
    }

    @Test
    fun errorLesson() = captureDetailError("66-error-lesson", "error-lesson") {
        LessonScreen(lessonId = mathLesson, viewModel = LessonViewModel(container), onBack = {}, onStartPractice = {})
    }

    @Test
    fun errorQuiz() = captureDetailError("67-error-quiz", "error-quiz") {
        QuizScreen(lessonId = mathLesson, viewModel = QuizViewModel(container), onBack = {}, onFinished = {})
    }

    /** The pop: the destination leaves towards the end edge and the list returns from the start. */
    private fun capturePopMid(name: String) {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.home_subjects))
        openTab(app.getString(com.eyadmkv.eduquest.R.string.nav_learn))
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))[0].performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false
        // The back control is asserted present before it is clicked: the failure this replaces was
        // an index into an empty list, which is a race rather than a real state.
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodesWithContentDescription(app.getString(com.eyadmkv.eduquest.R.string.cd_back))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithContentDescription(app.getString(com.eyadmkv.eduquest.R.string.cd_back))[0].performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun navPopMidTransition() = capturePopMid("42-nav-pop-mid")

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navPopMidTransitionArabic() = capturePopMid("43-nav-pop-mid-ar")

    @Test
    fun result() {
        val vm = QuizViewModel(container)
        val sessionId = runBlocking {
            val detail = container.contentRepository.lessonDetail(mathLesson).first()!!
            val quiz = detail.quiz!!
            val session = container.progressRepository.startSession(quiz.id, mathLesson, subjectEndingWith(":math"), quiz.questions.size)
            var correct = 0
            quiz.questions.forEachIndexed { index, question ->
                val option = if (index == 0) question.options.first { it.id !in question.correctOptionIds } else question.options.first { it.id in question.correctOptionIds }
                val outcome = container.progressRepository.submitAnswer(
                    session.id, quiz.id, mathLesson, subjectEndingWith(":math"), detail.lesson.unitId,
                    detail.lesson.contentVersion, question, option.id,
                )
                if (outcome is com.eyadmkv.eduquest.data.repository.SubmitOutcome.Recorded && outcome.feedback.isCorrect) correct++
            }
            container.progressRepository.completeSession(session.id, com.eyadmkv.eduquest.domain.model.Score(correct, quiz.questions.size))
            session.id
        }
        composeRule.setContent {
            TestTheme {
                ResultScreen(sessionId = sessionId, viewModel = vm, onRetry = {}, onBackToSubject = {})
            }
        }
        waitForText("Practice complete")
        capture("11-result")
    }

    /**
     * A first-time practice pays, and the screen says so. The replay case is captured in
     * 11-result: same layout, "No new XP", because the owner's rule is that a replay pays nothing.
     */
    @Test
    fun resultFirstTimeEarns() {
        val vm = QuizViewModel(container)
        val sessionId = runBlocking {
            val lesson = lessonEndingWith(":math.prep1.fractions.lesson-02")
            val detail = container.contentRepository.lessonDetail(lesson).first()!!
            val quiz = detail.quiz!!
            val session = container.progressRepository.startSession(quiz.id, lesson, detail.lesson.subjectId, quiz.questions.size)
            quiz.questions.forEach { question ->
                val option = question.options.first { it.id in question.correctOptionIds }
                container.progressRepository.submitAnswer(
                    session.id, quiz.id, lesson, detail.lesson.subjectId, detail.lesson.unitId,
                    detail.lesson.contentVersion, question, option.id,
                )
            }
            container.progressRepository.markLessonCompleted(lesson)
            container.progressRepository.completeSession(session.id, com.eyadmkv.eduquest.domain.model.Score(quiz.questions.size, quiz.questions.size))
            session.id
        }
        composeRule.setContent {
            TestTheme {
                ResultScreen(sessionId = sessionId, viewModel = vm, onRetry = {}, onBackToSubject = {})
            }
        }
        waitForText("Practice complete")
        capture("11b-result-first-time")
    }

    /**
     * Removing a pack asks first. The dialog is driven through the real screen: tap Remove on the
     * first pack, then capture the confirmation that appears.
     */
    @Test
    fun packRemovalAsksFirst() {
        val vm = ContentPacksViewModel(container)
        composeRule.setContent {
            TestTheme {
                com.eyadmkv.eduquest.feature.settings.ContentPacksScreen(viewModel = vm, onBack = {})
            }
        }
        waitForText("Remove")
        composeRule.onAllNodesWithText("Remove")[0].performClick()
        waitForText("Remove this pack?")
        composeRule.onNodeWithText("Remove this pack?").assertExists()
        // The confirmation is its own window over the list, so the screen has two roots now.
        // Capturing the dialog's root shows the thing this test is about.
        val roots = composeRule.onAllNodes(androidx.compose.ui.test.isRoot()).fetchSemanticsNodes()
        org.junit.Assert.assertEquals("the confirmation should be its own window", 2, roots.size)
        composeRule.onAllNodes(androidx.compose.ui.test.isRoot())[1]
            .captureRoboImage("build/screenshots/37-pack-removal-confirm.png")
    }

    @Test
    fun settings() {
        val vm = SettingsViewModel(container)
        composeRule.setContent {
            TestTheme {
                SettingsScreen(viewModel = vm, onBack = {}, onOpenPacks = {}, onOpenAbout = {}, onPreferencesChanged = {})
            }
        }
        waitForText("Language")
        capture("12-settings")
    }

    /**
     * A pack installed by an older content layout is reported, never silently kept or deleted.
     * The row is rewritten to the old layout version so the screen has something to show.
     */
    @Test
    fun contentPackNeedingReimport() {
        runBlocking {
            // The bundled pack is installed in the background when the container starts, and it
            // writes the current layout version. Updating the rows before that finishes let the
            // install put them back, so the badge the test waits for never existed.
            val deadline = System.currentTimeMillis() + 60_000
            while (!container.contentReady.value && System.currentTimeMillis() < deadline) {
                kotlinx.coroutines.delay(100)
            }
            container.database.openHelper.writableDatabase
                .execSQL("UPDATE content_pack SET layoutVersion = 0")
        }
        val vm = ContentPacksViewModel(container)
        composeRule.setContent {
            TestTheme {
                ContentPacksScreen(viewModel = vm, onBack = {})
            }
        }
        // Waits on the screen, then scrolls to the badge: the drafts line above the list can push
        // the card that carries it below the fold.
        waitForText(app.getString(com.eyadmkv.eduquest.R.string.packs_title))
        // Waits on the list's own tag, then scrolls to the row's badge by tag. Waiting on the
        // badge's copy timed out on CI whenever the card sat below the fold, because a lazy list
        // has not composed it yet. The copy is asserted separately, once the row is on screen.
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("packs-list"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        // The card merges its own semantics, so the badge's tag lives in the unmerged tree and
        // cannot be a scroll target. The list is scrolled to the pack itself, and the badge is
        // then looked for in the unmerged tree, which is where a tag inside a merged card lives.
        fun badgeOnScreen(): Boolean =
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("pack-badge-reimport"), useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        composeRule.onNode(androidx.compose.ui.test.hasTestTag("packs-list"))
            .performScrollToNode(androidx.compose.ui.test.hasText("Egypt", substring = true))
        // Every installed pack was rewritten to the old layout, so several rows carry the badge;
        // the assertion is that the row that needed scrolling shows it, not that it is unique.
        // The first attempt lands wherever the scroll put the list, and on a busy runner that has
        // been a row above the badge; two more looks down the list settle it without weakening
        // what is being asserted.
        repeat(2) {
            if (!badgeOnScreen()) {
                runCatching {
                    composeRule.onNode(androidx.compose.ui.test.hasTestTag("packs-list"))
                        .performTouchInput { swipeUp() }
                }
                composeRule.waitForIdle()
            }
        }
        org.junit.Assert.assertTrue(
            "the re-import badge should be on screen",
            badgeOnScreen(),
        )
        // The copy is asserted separately from the tag, and the failure message prints the text
        // that was actually on screen so a red run says what the badge said instead of only that
        // it did not match.
        val rendered = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("pack-badge-reimport"), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .flatMap { node ->
                node.children.flatMap { child -> child.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() } }
                    .map { it.text }
            }
        org.junit.Assert.assertTrue(
            "the badge should say it needs re-import, found: $rendered",
            rendered.any { it.contains("Needs re-import") },
        )
        capture("13b-pack-needs-reimport")
    }

    @Test
    fun contentPacks() {
        val vm = ContentPacksViewModel(container)
        composeRule.setContent {
            TestTheme {
                ContentPacksScreen(viewModel = vm, onBack = {})
            }
        }
        waitForText("Installed content")
        capture("13-content-packs")
    }

    /**
     * The technical fields are one tap away, not gone: the card shows what the pack is, and this
     * opens the ids, version and rights for anyone who needs to trace where the content came from.
     */
    @Test
    fun contentPackDetails() {
        val vm = ContentPacksViewModel(container)
        composeRule.setContent {
            TestTheme {
                ContentPacksScreen(viewModel = vm, onBack = {})
            }
        }
        // With twenty-nine packs installed the first card is no longer the first thing on screen,
        // so the list is scrolled to the toggle instead of assuming it is composed.
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("packs-list"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        // With thirty packs the row can sit a swipe or two away and the first tap can land on a
        // row whose toggle is off screen. Three tries, and the assertion still has to hold.
        var opened = false
        repeat(3) {
            if (!opened) {
                runCatching {
                    composeRule.onNode(androidx.compose.ui.test.hasTestTag("packs-list"))
                        .performScrollToNode(hasText("Details", substring = true))
                }
                composeRule.waitForIdle()
                val toggles = composeRule.onAllNodesWithText("Details", substring = true)
                    .fetchSemanticsNodes().size
                for (index in 0 until toggles) {
                    // performScrollTo first: a toggle that is composed but off screen takes the
                    // tap and does nothing, which is why the retry alone did not help.
                    runCatching {
                        composeRule.onAllNodesWithText("Details", substring = true)[index]
                            .performScrollTo()
                            .performClick()
                    }
                    opened = runCatching {
                        composeRule.waitUntil(10_000) {
                            composeRule.onAllNodesWithText("Hide details", substring = true)
                                .fetchSemanticsNodes().isNotEmpty()
                        }
                        true
                    }.getOrDefault(false)
                    if (opened) return@repeat
                }
            }
        }
        org.junit.Assert.assertTrue("the pack's details should open", opened)
        capture("13c-pack-details")
    }

    /**
     * A pack that arrives from outside the app: the folder is read, validated, written, and its
     * images land in the app's own storage. The image is renamed so only the imported file can
     * render it; a bundled drawable of the same picture would hide a broken import.
     */
    private fun stageDemoPackFolder(): java.io.File {
        val dir = java.io.File.createTempFile("pack-import", "").apply { delete(); mkdirs() }
        val assets = androidx.test.core.app.ApplicationProvider
            .getApplicationContext<android.content.Context>().assets
        for (name in listOf("manifest.json", "subjects.json", "units.json", "lessons.json", "quizzes.json")) {
            java.io.File(dir, name).writeText(assets.open("sample-pack/$name").bufferedReader().use { it.readText() })
        }
        val images = java.io.File(dir, "assets").apply { mkdirs() }
        java.io.File(images, "imported-fraction.png").writeBytes(
            assets.open("sample-pack/assets/math-fraction-quarter.png").use { it.readBytes() },
        )
        val lessons = java.io.File(dir, "lessons.json")
        lessons.writeText(
            lessons.readText().replace("assets/math-fraction-quarter.png", "assets/imported-fraction.png"),
        )
        val manifest = java.io.File(dir, "manifest.json")
        manifest.writeText(manifest.readText().replace("eduquest.sample.prep1.core", "eduquest.import.demo"))
        return dir
    }

    @Test
    fun importsAPackFromAFolder() {
        val dir = stageDemoPackFolder()
        // The same two calls the picker makes: read the chosen folder, then install what it read.
        val read = com.eyadmkv.eduquest.data.content.FilePackFolderReader(dir).read()
        org.junit.Assert.assertNull("the folder should read as a pack: ${read.problem}", read.problem)
        val result = runBlocking { container.contentRepository.install(read.source!!) }
        org.junit.Assert.assertTrue(
            "the pack should install: $result",
            result is com.eyadmkv.eduquest.data.repository.InstallResult.Installed,
        )
        val stored = java.io.File(container.filesDir, "packs/eduquest.import.demo/assets/imported-fraction.png")
        org.junit.Assert.assertTrue("the imported image should be stored", stored.isFile)

        val vm = ContentPacksViewModel(container)
        composeRule.setContent {
            TestTheme {
                ContentPacksScreen(viewModel = vm, onBack = {})
            }
        }
        composeRule.waitForIdle()
        // Scrolled to the imported pack, because the point of the capture is that a pack which
        // came from outside the app is in the installed list.
        val imported = runBlocking { vm.state.first { it.packs.any { p -> p.packId == "eduquest.import.demo" } } }
        org.junit.Assert.assertTrue(
            "the imported pack should be in the installed list",
            imported.packs.any { it.packId == "eduquest.import.demo" },
        )
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Prep 1 · Egypt"))
        composeRule.waitForIdle()
        capture("13d-pack-imported")
    }

    @Test
    fun importedPackImageRenders() {
        val dir = stageDemoPackFolder()
        val read = com.eyadmkv.eduquest.data.content.FilePackFolderReader(dir).read()
        runBlocking { container.contentRepository.install(read.source!!) }
        // The lesson that actually carries the image, found by its block rather than by order.
        val lessonId = runBlocking {
            container.database.openHelper.readableDatabase.query(
                "SELECT lessonId FROM lesson_block WHERE assetPath LIKE '%imported-fraction%' LIMIT 1",
            ).use { cursor -> cursor.moveToFirst(); cursor.getString(0) }
        }
        composeRule.setContent {
            TestTheme {
                LessonScreen(lessonId = lessonId, viewModel = LessonViewModel(container), onBack = {}, onStartPractice = {})
            }
        }
        // The reader is fed by a database flow, so the screen has to say it is ready before its
        // blocks exist to scroll to. This is the same wait the plain lesson capture uses.
        waitForText("What you will learn")
        // The image block is described by its alt text, so scrolling to that description puts the
        // picture itself in the frame: if the file had failed, this node would not exist.
        composeRule.onNode(hasScrollAction()).performScrollToNode(
            androidx.compose.ui.test.hasContentDescription(
                "Diagram of a circle divided into four equal quarters with one quarter shaded in indigo.",
                substring = true,
            ),
        )
        composeRule.waitForIdle()
        capture("13e-imported-image")
    }

    @Test
    fun learnEmptyGrade() {
        runBlocking {
            // A grade no bundled pack covers, so the empty state is the real one.
            container.preferencesRepository.updateStageAndGrade("secondary", "secondary-3")
        }
        val vm = LearnViewModel(container)
        composeRule.setContent {
            TestTheme {
                LearnScreen(viewModel = vm, contentPadding = PaddingValues(0.dp), onOpenSubject = {}, onOpenSettings = {})
            }
        }
        waitForText("Nothing installed for this grade")
        capture("14-learn-empty-grade")
    }
    /**
     * Home and practice at the largest font scale Android offers.
     *
     * The point is not a pretty screenshot: it is that nothing clips, nothing overlaps, and the
     * plural check still holds when every string is twice its size. A device pass is still the
     * real test, but this catches the layout that only breaks at large text.
     */
    /**
     * Home and progress at the font scales phones actually use.
     *
     * 1.5 is the harder case for a layout that just fits at 1.0 and just stacks at 2.0, so both
     * are captured. A device pass is still the real test; this catches the layouts that only
     * break when the text is turned up.
     */
    @Test
    fun debugHomeAt2x() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f)
        try {
            composeRule.setContent { TestTheme { EduQuestApp(container) } }
            waitForText(app.getString(com.eyadmkv.eduquest.R.string.nav_home))
            composeRule.waitForIdle()
            composeRule.onRoot().captureRoboImage("build/screenshots/debug-home-2x.png")
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f)
        }
    }

    @Test
    fun largeText15() = captureLargeText(1.5f)

    @Test
    fun largeText20() = captureLargeText(2f)

    private fun captureLargeText(scale: Float) {
        org.robolectric.RuntimeEnvironment.setFontScale(scale)
        try {
            composeRule.setContent { TestTheme { EduQuestApp(container) } }
            // Waits for the list itself, not the navigation bar: the bar draws while the screen is
            // still a skeleton, so waiting on it captures a loading state that is not the screen.
            composeRule.waitUntil(45_000) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("home-list"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNode(androidx.compose.ui.test.hasTestTag("home-list"))
                .performScrollToNode(hasText("Your subjects"))
            capture("15-home-large-text-$scale")
            openTab("Progress")
            // The stat labels can be below the fold at a large font scale, so the wait is on the
            // screen title and the label is scrolled to before it is captured.
            waitForText(app.getString(com.eyadmkv.eduquest.R.string.progress_title))
            // The title can be on screen while the body is still loading, so the scrollable is
            // waited for before it is used. Indexing straight into the list made this fail on CI
            // with an empty list while it passed locally.
            composeRule.waitUntil(45_000) {
                composeRule.onAllNodes(hasScrollAction()).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onAllNodes(hasScrollAction())[0]
                .performScrollToNode(hasText(app.getString(com.eyadmkv.eduquest.R.string.stat_questions_answered)))
            capture("16-progress-large-text-$scale")
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f)
        }
    }

    @Test
    fun about() {
        composeRule.setContent {
            TestTheme {
                com.eyadmkv.eduquest.feature.about.AboutScreen(profileStore = container.profileStore, onBack = {})
            }
        }
        waitForText("Eyad Mohammed")
        capture("17-about")
    }

    /**
     * The mastery entry screen fed by the pack's own titles, in Egyptian Arabic.
     *
     * The other challenge renders use fixed English state, which is right for layout and wrong for
     * judging the product: a Latin topic name inside an Arabic screen is a fixture artefact, not
     * what a learner sees. This test reads the topic and subject names out of the installed content
     * in arz, asserts they are Arabic, and renders the screen a student would actually get.
     */
    @Test
    @Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-night-xxhdpi")
    fun masteryEntryUsesThePacksOwnArabicTitles() {
        val state = runBlocking {
            val unit = container.contentRepository.unitsForGrade("prep-1").first()
                .first { it.id.endsWith(":math.prep1.fractions") }
            val subject = container.contentRepository.subject(unit.subjectId).first()
            val lessons = container.contentRepository.lessonsForUnit(unit.id).first()
            val topicName = unit.title.resolve("arz")
            val subjectName = subject!!.title.resolve("arz")
            assertTrue(
                "the pack's Egyptian Arabic topic name is not Arabic: $topicName",
                topicName.any { it in '\u0600'..'\u06FF' },
            )
            assertTrue(
                "the pack's Egyptian Arabic subject name is not Arabic: $subjectName",
                subjectName.any { it in '\u0600'..'\u06FF' },
            )
            com.eyadmkv.eduquest.feature.challenge.ChallengeUiState(
                kind = com.eyadmkv.eduquest.domain.model.ChallengeKind.MASTERY,
                topicName = topicName,
                subjectName = subjectName,
                questionCount = 6,
                masteryPassMark = 5,
                masteryPercent = 62,
                finishedLessons = lessons.size,
                totalLessons = lessons.size,
                lessonTitles = lessons.map { it.title.resolve("arz") },
                reviewedQuestions = 6,
                neededQuestions = 10,
            )
        }
        composeRule.setContent {
            TestTheme {
                com.eyadmkv.eduquest.feature.challenge.ChallengeEntryScreen(
                    state = state,
                    onStart = {},
                    onBack = {},
                    onNotNow = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/81-challenge-mastery-entry-arz-pack.png")
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun aboutArabicRtl() {
        composeRule.setContent {
            TestTheme {
                com.eyadmkv.eduquest.feature.about.AboutScreen(profileStore = container.profileStore, onBack = {})
            }
        }
        composeRule.waitForIdle()
        assertEveryActionIsLabelled()
        composeRule.onRoot().captureRoboImage("build/screenshots/18-about-ar.png")
    }

    /**
     * Every bundled pack installed, seen the way a student sees it: the six authored subjects for
     * secondary grade 2 as six subjects, not six packs.
     */
    @Test
    fun learnWithEveryBundledPack() {
        val outcomes = runBlocking {
            val reader = AssetPackReader(app.assets)
            val roots = com.eyadmkv.eduquest.data.repository.BundledPack.roots(app.assets)
            val results = roots.map { root -> root to container.contentRepository.install(reader.read(root)) }
            container.preferencesRepository.completeOnboarding("secondary", "secondary-2", emptySet())
            results
        }
        val rejected = outcomes.filter { it.second !is com.eyadmkv.eduquest.data.repository.InstallResult.Installed }
        org.junit.Assert.assertTrue("packs not installed: " + rejected.joinToString { "${it.first} -> ${it.second}" }, rejected.isEmpty())
        // Course packs are authored on their own branch. Until they are on main this test has
        // nothing to check, so it skips rather than failing a checkout that has only the sample.
        org.junit.Assume.assumeTrue("no course packs are bundled in this checkout", outcomes.size > 1)
        val installed = outcomes.filter { it.second is com.eyadmkv.eduquest.data.repository.InstallResult.Installed }
        org.junit.Assert.assertEquals("installed " + installed.map { it.first }, outcomes.size, installed.size)
        val subjects = runBlocking { container.contentRepository.subjectsOnce("secondary-2") }
        // Seventeen packs ship now: ten for secondary-2 and seven for secondary-1. This screen is
        // the secondary-2 year, so it shows ten subjects, not one per pack.
        org.junit.Assert.assertEquals("subjects=" + subjects.map { it.id }, 10, subjects.size)
        val vm = LearnViewModel(container)
        composeRule.setContent {
            TestTheme {
                LearnScreen(viewModel = vm, contentPadding = PaddingValues(0.dp), onOpenSubject = {}, onOpenSettings = {})
            }
        }
        // Waits on the row's identity, not on a subject name: a name can be below the fold of a
        // lazy list, and it can change with the content. The copy is asserted separately.
        composeRule.waitUntil(45_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("subject-row"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Mathematics"))
        composeRule.onNodeWithText("Mathematics").assertExists()
        capture("19-learn-secondary-2-all-packs")
    }


/** The same theme-and-Surface stack MainActivity installs, so a capture paints the device background. */
@androidx.compose.runtime.Composable
private fun TestTheme(content: @androidx.compose.runtime.Composable () -> Unit) {
    EduQuestTheme(dynamicColor = false) {
        androidx.compose.material3.Surface(modifier = androidx.compose.ui.Modifier.fillMaxSize(), color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            content()
        }
    }
}
    /**
     * Every navigation label stays whole at a large font scale.
     *
     * At 2x a label is wider than its tab, so a naive bar truncated them to "Ho..." and a bar that
     * only wrapped split the words ("Hom/e"). The label size now grows only as far as the longest
     * word in the language allows, so each label still renders on a single line with its full text.
     * A broken word shows up here as a second line, which is what this asserts against.
     */
    @Test
    fun navLabelsStayWholeAtLargeText() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f)
        try {
            composeRule.setContent { TestTheme { EduQuestApp(container) } }
            composeRule.waitUntil(20_000) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("home-list")).fetchSemanticsNodes().isNotEmpty()
            }
            assertNavLabelsOnOneLine()
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f)
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun navLabelsStayWholeAtLargeTextArabic() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f)
        try {
            composeRule.setContent { TestTheme { EduQuestApp(container) } }
            composeRule.waitUntil(20_000) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("home-list")).fetchSemanticsNodes().isNotEmpty()
            }
            assertNavLabelsOnOneLine()
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f)
        }
    }

    private fun assertNavLabelsOnOneLine() {
        listOf(
            com.eyadmkv.eduquest.R.string.nav_home,
            com.eyadmkv.eduquest.R.string.nav_learn,
            com.eyadmkv.eduquest.R.string.nav_quests,
            com.eyadmkv.eduquest.R.string.nav_progress,
            com.eyadmkv.eduquest.R.string.nav_settings,
        ).forEach { res ->
            val text = app.getString(res)
            val node = composeRule.onNodeWithText(text).fetchSemanticsNode()
            val results = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            node.config
                .getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)
                ?.action?.invoke(results)
            val layout = results.firstOrNull()
            org.junit.Assert.assertNotNull("no text layout for $text", layout)
            org.junit.Assert.assertEquals("$text broke across lines", 1, layout!!.lineCount)
        }
    }

    /**
     * Home scrolled to the end of the Today list.
     *
     * The home screen is one decision at the top and an ordered list under it, so the picture that
     * shows the list is the picture of the bottom of the scroll, not the top of the page.
     */
    @Test
    fun homeScrolled() {
        composeRule.setContent { TestTheme { EduQuestApp(container) } }
        waitForText("Today")
        repeat(3) {
            runCatching {
                composeRule.onAllNodes(androidx.compose.ui.test.hasScrollAction())[0]
                    .performTouchInput { swipeUp() }
            }
            composeRule.waitForIdle()
        }
        composeRule.mainClock.advanceTimeBy(600)
        capture("12-home-scrolled")
    }
}
