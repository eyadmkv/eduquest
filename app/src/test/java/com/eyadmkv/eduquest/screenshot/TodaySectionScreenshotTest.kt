package com.eyadmkv.eduquest.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.LocalizedText
import com.eyadmkv.eduquest.domain.model.ReviewStatus
import com.eyadmkv.eduquest.domain.rules.ChallengeRules
import com.eyadmkv.eduquest.feature.home.HomeState
import com.eyadmkv.eduquest.feature.home.TodaySection
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Today list with the topic-mastery gate open and closed, drawn by the app's own composable.
 *
 * The two renders are the difference the audit asked for: with the gate open the mastery row is a
 * way in and says "Start"; with it closed the row is a status line with nothing to press.
 */
@RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TodaySectionScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val lesson = Lesson(
        id = "lesson-1",
        unitId = "unit-fractions",
        subjectId = "subject-maths",
        gradeId = "prep-1",
        title = LocalizedText(en = "What a fraction is"),
        objectives = emptyList(),
        estimatedDurationSeconds = 300,
        sortOrder = 1,
        reviewStatus = ReviewStatus.APPROVED,
        contentVersion = "1",
    )

    private fun render(name: String, reviewed: Int) {
        val state = HomeState(
            isLoading = false,
            reviewedInUnit = reviewed,
            nextUnitId = "unit-fractions",
            nextLessonQuestionCount = 4,
        )
        composeRule.setContent {
            EduQuestTheme(dynamicColor = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                        TodaySection(
                            state = state,
                            contentLocale = "en",
                            nextLesson = lesson,
                            onOpenLesson = {},
                            onStartPractice = {},
                            onStartMastery = {},
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun masteryReady() = render("91-home-today-mastery-ready", ChallengeRules.UNLOCK_REVIEWED_QUESTIONS)

    @Test
    fun masteryLocked() = render("92-home-today-mastery-locked", 0)
}
