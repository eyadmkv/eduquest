package com.eyadmkv.eduquest.feature.home

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.LocalizedText
import com.eyadmkv.eduquest.domain.model.ReviewStatus
import com.eyadmkv.eduquest.domain.rules.ChallengeRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The Today list on Home.
 *
 * Two things it must never do: quote a question count the lesson does not have, and offer a row
 * that says it is ready and then does nothing when tapped. Both are asserted here on the composable
 * itself, so a change that quietly drops the click action fails.
 */
@RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class TodaySectionTest {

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

    private fun state(reviewed: Int, questionCount: Int) = HomeState(
        isLoading = false,
        reviewedInUnit = reviewed,
        nextUnitId = "unit-fractions",
        nextLessonQuestionCount = questionCount,
    )

    private fun render(state: HomeState, onStartMastery: (String) -> Unit) {
        composeRule.setContent {
            EduQuestTheme {
                Column {
                    TodaySection(
                        state = state,
                        contentLocale = "en",
                        nextLesson = lesson,
                        onOpenLesson = {},
                        onStartPractice = {},
                        onStartMastery = onStartMastery,
                    )
                }
            }
        }
    }

    @Test
    fun thePracticeRowQuotesTheLessonsOwnQuestionCount() {
        render(state(reviewed = 0, questionCount = 4), onStartMastery = {})

        composeRule.onNodeWithText("4 questions").assertExists()
        composeRule.onNodeWithText("6 questions").assertDoesNotExist()
    }

    @Test
    fun theMasteryRowOpensTheChallengeOnceItsGateIsOpen() {
        val opened = mutableListOf<String>()
        val needed = ChallengeRules.UNLOCK_REVIEWED_QUESTIONS
        render(state(reviewed = needed, questionCount = 3), onStartMastery = { opened += it })

        val row = composeRule.onNode(hasText("Topic mastery") and hasText("Start"))
        row.assertExists()
        row.assertHasClickAction()
        row.performClick()

        assertEquals(listOf("unit-fractions"), opened)
    }

    @Test
    fun theMasteryRowStaysAStatusLineWhileItsGateIsClosed() {
        render(state(reviewed = 0, questionCount = 3), onStartMastery = {})

        // The row is there, says how far off the gate is, and offers nothing to press: the only
        // "Start" on the screen belongs to the practice row above it.
        composeRule.onNode(hasText("Topic mastery")).assertExists()
        composeRule.onNode(hasText("Topic mastery") and hasText("Start")).assertDoesNotExist()
        val closed = composeRule.onNode(hasText("Topic mastery"))
        val actions = closed.fetchSemanticsNode().config.map { it.key.name }
        assertFalse("the closed mastery row must not be clickable: $actions", actions.contains("OnClick"))
    }
}
