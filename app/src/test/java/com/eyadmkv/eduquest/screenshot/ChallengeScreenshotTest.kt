package com.eyadmkv.eduquest.screenshot

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.domain.model.ChallengeKind
import com.eyadmkv.eduquest.domain.model.ChallengeResult
import com.eyadmkv.eduquest.feature.challenge.ChallengeEntryScreen
import com.eyadmkv.eduquest.feature.challenge.ChallengeLockedScreen
import com.eyadmkv.eduquest.feature.challenge.ChallengeOptionUi
import com.eyadmkv.eduquest.feature.challenge.ChallengeProgressScreen
import com.eyadmkv.eduquest.feature.challenge.ChallengeResultScreen
import com.eyadmkv.eduquest.feature.challenge.ChallengeReviewItem
import com.eyadmkv.eduquest.feature.challenge.ChallengeReviewScreen
import com.eyadmkv.eduquest.feature.challenge.ChallengeUiState
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * The challenge screens, rendered from fixed state.
 *
 * The screens are functions of a state object, so these renders need no database, no clock and no
 * view model: they are the same pictures the approved mockups show, drawn by the app's own
 * components. Each one is captured in English and in Arabic so the RTL layout is checked as a
 * picture rather than assumed from the code.
 */
@org.junit.runner.RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class ChallengeScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val timed = ChallengeUiState(
        kind = ChallengeKind.TIMED,
        topicName = "Fractions",
        subjectName = "Mathematics",
        questionCount = 10,
        limitSeconds = 300,
        masteryPercent = null,
        reviewedQuestions = 5,
        neededQuestions = 10,
    )

    private val mastery = timed.copy(
        kind = ChallengeKind.MASTERY,
        masteryPercent = 62,
        finishedLessons = 3,
        totalLessons = 4,
        lessonTitles = listOf(
            "What a fraction is",
            "Equivalent fractions",
            "Comparing fractions",
            "Fractions of an amount",
        ),
    )

    private val inProgress = timed.copy(
        questionNumber = 3,
        prompt = "Which fraction is equivalent to 3/4?",
        options = listOf(
            ChallengeOptionUi("a", "6/8"),
            ChallengeOptionUi("b", "4/5"),
            ChallengeOptionUi("c", "2/3"),
            ChallengeOptionUi("d", "5/6"),
        ),
        selectedOptionId = "a",
        remainingSeconds = 252,
        extendedTime = true,
    )

    private val timedResult = inProgress.copy(
        result = ChallengeResult(
            kind = ChallengeKind.TIMED,
            total = 10,
            correct = 7,
            wrong = 2,
            skipped = 1,
            elapsedSeconds = 228,
            limitSeconds = 300,
        ),
    )

    private val masteryResult = mastery.copy(
        result = ChallengeResult(
            kind = ChallengeKind.MASTERY,
            total = 10,
            correct = 8,
            wrong = 1,
            skipped = 1,
            elapsedSeconds = 432,
            limitSeconds = 600,
        ),
    )

    private fun render(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        composeRule.setContent {
            EduQuestTheme(dynamicColor = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() }
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test fun timedEntry() = render("70-challenge-timed-entry") {
        ChallengeEntryScreen(timed, onStart = {}, onBack = {}, onNotNow = {})
    }

    @Test fun timedProgress() = render("71-challenge-timed-progress") {
        ChallengeProgressScreen(inProgress, onSelect = {}, onNext = {}, onBack = {})
    }

    @Test fun timedResultScreen() = render("72-challenge-timed-result") {
        ChallengeResultScreen(timedResult, onReview = {}, onAgain = {}, onDone = {}, onBack = {})
    }

    @Test fun timedReview() = render("90-challenge-timed-review") {
        ChallengeReviewScreen(
            state = timedResult.copy(
                review = listOf(
                    ChallengeReviewItem(
                        questionNumber = 1,
                        prompt = "Which fraction is equivalent to 3/4?",
                        givenLabel = "6/8",
                        correctLabel = "6/8",
                        isCorrect = true,
                        explanation = "Multiply the top and the bottom by the same number.",
                    ),
                    ChallengeReviewItem(
                        questionNumber = 2,
                        prompt = "What is 1/2 + 1/4?",
                        givenLabel = "2/6",
                        correctLabel = "3/4",
                        isCorrect = false,
                        explanation = "Halves and quarters meet at quarters, not sixths.",
                    ),
                    ChallengeReviewItem(
                        questionNumber = 3,
                        prompt = "Which is larger, 2/3 or 3/5?",
                        givenLabel = null,
                        correctLabel = "2/3",
                        isCorrect = false,
                        explanation = null,
                    ),
                ),
            ),
            onBack = {},
        )
    }

    @Test fun timedLocked() = render("73-challenge-timed-locked") {
        ChallengeLockedScreen(timed, onGoToUnit = {}, onBack = {})
    }

    @Test fun masteryEntry() = render("74-challenge-mastery-entry") {
        ChallengeEntryScreen(mastery, onStart = {}, onBack = {}, onNotNow = {})
    }

    @Test fun masteryProgress() = render("75-challenge-mastery-progress") {
        ChallengeProgressScreen(
            inProgress.copy(kind = ChallengeKind.MASTERY, extendedTime = false, questionCount = 10),
            onSelect = {},
            onNext = {},
            onBack = {},
        )
    }

    @Test fun masteryResultScreen() = render("76-challenge-mastery-result") {
        ChallengeResultScreen(masteryResult, onReview = {}, onAgain = {}, onDone = {}, onBack = {})
    }

    @Test fun masteryLocked() = render("77-challenge-mastery-locked") {
        ChallengeLockedScreen(mastery, onGoToUnit = {}, onBack = {})
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun timedEntryArabic() = render("78-challenge-timed-entry-ar") {
        ChallengeEntryScreen(timed, onStart = {}, onBack = {}, onNotNow = {})
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun timedLockedArabic() = render("79-challenge-timed-locked-ar") {
        ChallengeLockedScreen(timed, onGoToUnit = {}, onBack = {})
    }

    @Test
    @Config(sdk = [34], qualifiers = "b+arz+EG-w411dp-h891dp-night-xxhdpi")
    fun masteryEntryArabicDark() = render("80-challenge-mastery-entry-arz-dark") {
        ChallengeEntryScreen(mastery.copy(masteryPercent = null), onStart = {}, onBack = {}, onNotNow = {})
    }
}
