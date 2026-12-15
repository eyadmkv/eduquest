package com.eyadmkv.eduquest.feature.challenge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.AnswerOption
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EduSecondaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EduTextButton
import com.eyadmkv.eduquest.core.designsystem.component.ProgressRail
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.domain.model.ChallengeKind
import com.eyadmkv.eduquest.domain.model.ChallengeResult
import com.eyadmkv.eduquest.ui.component.AppIcons

/**
 * The two challenge kinds' four states, drawn from the approved mockups.
 *
 * Everything here is a function of [ChallengeUiState] and callbacks: no view model, no database,
 * no clock of its own. That is what lets a screenshot test render every state in every locale, and
 * what keeps the rules in `ChallengeRules` and `ChallengeSession` rather than in a screen.
 */
data class ChallengeUiState(
    val kind: ChallengeKind = ChallengeKind.TIMED,
    val topicName: String = "",
    val subjectName: String = "",
    /** The question being asked, for the in-progress state. */
    val questionNumber: Int = 0,
    val questionCount: Int = 0,
    val prompt: String = "",
    val options: List<ChallengeOptionUi> = emptyList(),
    val selectedOptionId: String? = null,
    val remainingSeconds: Int = 0,
    val limitSeconds: Int = 0,
    val extendedTime: Boolean = false,
    val result: ChallengeResult? = null,
    val masteryPercent: Int? = null,
    /** Correct answers that pass this topic's mastery check, said on the entry screen. */
    val masteryPassMark: Int = 0,
    /** Reviewed questions so far, and how many the gate asks for. */
    val reviewedQuestions: Int = 0,
    val neededQuestions: Int = 0,
    val finishedLessons: Int = 0,
    val totalLessons: Int = 0,
    val lessonTitles: List<String> = emptyList(),
    /** The attempt question by question, filled when the learner asks to review it. */
    val review: List<ChallengeReviewItem> = emptyList(),
)

/**
 * One question of a finished attempt, as the review shows it.
 *
 * [givenLabel] is null when the learner never answered that question, which is what a timed
 * attempt leaves behind when the clock ran out: there is no answer to report, and inventing one
 * would be a lie about what happened.
 */
data class ChallengeReviewItem(
    val questionNumber: Int,
    val prompt: String,
    val givenLabel: String?,
    val correctLabel: String,
    val isCorrect: Boolean,
    val explanation: String?,
)

/**
 * Builds the review of a finished attempt from the session's own answers.
 *
 * Questions the learner never reached stay in the list with no given answer, so the count in the
 * review always matches the count the result screen quoted.
 */
fun challengeReview(
    session: com.eyadmkv.eduquest.domain.model.ChallengeSession,
    questions: Map<String, com.eyadmkv.eduquest.domain.model.Question>,
    contentLocale: String,
): List<ChallengeReviewItem> = session.questionIds.mapIndexedNotNull { index, questionId ->
    val question = questions[questionId] ?: return@mapIndexedNotNull null
    val answer = session.answers.firstOrNull { it.questionId == questionId }
    val given = answer?.let { a ->
        question.options.firstOrNull { it.id == a.selectedOptionId }
            ?.text?.resolve(contentLocale).orEmpty()
    }
    val correct = question.options.firstOrNull { it.id in question.correctOptionIds }
        ?.text?.resolve(contentLocale).orEmpty()
    ChallengeReviewItem(
        questionNumber = index + 1,
        prompt = question.prompt.resolve(contentLocale),
        givenLabel = given?.takeIf { it.isNotBlank() },
        correctLabel = correct,
        isCorrect = answer?.isCorrect == true,
        explanation = question.explanation?.resolve(contentLocale),
    )
}

data class ChallengeOptionUi(val id: String, val label: String)

/** `m:ss`, because a countdown read as "252" is a number, not a clock. */
fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return "${safe / 60}:${(safe % 60).toString().padStart(2, '0')}"
}

@Composable
fun ChallengeEntryScreen(
    state: ChallengeUiState,
    onStart: () -> Unit,
    onBack: () -> Unit,
    onNotNow: () -> Unit,
) {
    ChallengeScaffold(title = stringResource(entryTitle(state.kind)), onBack = onBack) {
        EduCard {
            Text(
                text = stringResource(
                    R.string.challenge_eyebrow,
                    state.topicName,
                    state.subjectName,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(Space.sm))
            Text(
                text = stringResource(
                    if (state.kind == ChallengeKind.TIMED) R.string.challenge_timed_headline
                    else R.string.challenge_mastery_headline,
                    state.topicName,
                ),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Space.md))
            Text(
                text = stringResource(
                    if (state.kind == ChallengeKind.TIMED) R.string.challenge_entry_body_timed
                    else R.string.challenge_entry_body_mastery,
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Space.lg))
            if (state.kind == ChallengeKind.TIMED) {
                RuleRow(stringResource(R.string.challenge_rule_count, state.questionCount), leading = null)
                Spacer(Modifier.height(Space.md))
                RuleRow(stringResource(R.string.challenge_rule_clock, formatClock(state.limitSeconds)), leading = null)
                Spacer(Modifier.height(Space.md))
                RuleRow(stringResource(R.string.challenge_rule_score), leading = null)
            } else {
                // A figure the learner has not earned yet is said in words, not printed as a bare
                // zero: in Arabic-Indic digits zero is a dot, so "0%" reads as a stray percent sign.
                val percent = state.masteryPercent
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.challenge_mastery_meter_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (percent == null) {
                            stringResource(R.string.challenge_mastery_not_measured)
                        } else {
                            EduQuestTheme.percent(percent)
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(Space.sm))
                ProgressRail(fraction = (percent ?: 0) / 100f)
                Spacer(Modifier.height(Space.md))
                // The pass mark for this topic, not a fixed seven: a short topic asks fewer
                // questions and passes on the same share (D-024).
                RuleRow(
                    stringResource(
                        R.string.challenge_mastery_pass_mark,
                        // Passed as text, not as %d: the placeholders carry the locale's own
                        // numerals, and a %d would put Latin digits in an Arabic sentence.
                        EduQuestTheme.number(state.masteryPassMark),
                        EduQuestTheme.number(state.questionCount),
                    ),
                    leading = null,
                )
                Spacer(Modifier.height(Space.lg))
                Text(
                    stringResource(R.string.challenge_mastery_entry_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(Space.md))
        EduCard(container = MaterialTheme.colorScheme.surfaceContainerLow) {
            Text(
                text = stringResource(
                    if (state.kind == ChallengeKind.TIMED) R.string.challenge_timing_note
                    else R.string.challenge_mastery_clock_note,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.weight(1f))
        EduPrimaryButton(
            text = stringResource(
                if (state.kind == ChallengeKind.TIMED) R.string.challenge_start
                else R.string.challenge_start_mastery,
            ),
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
        )
        EduTextButton(stringResource(R.string.challenge_not_now), onNotNow)
    }
}

@Composable
fun ChallengeProgressScreen(
    state: ChallengeUiState,
    onSelect: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    ChallengeScaffold(title = stringResource(entryTitle(state.kind)), onBack = onBack) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.challenge_question_of, state.questionNumber, state.questionCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.kind == ChallengeKind.TIMED) {
                TimerChip(state.remainingSeconds)
            } else {
                TopicChip(state.topicName)
            }
        }
        Spacer(Modifier.height(Space.sm))
        ProgressRail(
            fraction = if (state.questionCount == 0) 0f
            else state.questionNumber.toFloat() / state.questionCount,
        )
        if (state.kind == ChallengeKind.TIMED && state.extendedTime) {
            Spacer(Modifier.height(Space.sm))
            Text(
                text = stringResource(R.string.challenge_extra_time_on),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(Space.lg))
        Text(
            text = com.eyadmkv.eduquest.core.localization.BidiText.isolateFractions(state.prompt),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Space.md))
        state.options.forEach { option ->
            AnswerOption(
                label = com.eyadmkv.eduquest.core.localization.BidiText.isolateFractions(option.label),
                selected = option.id == state.selectedOptionId,
                onClick = { onSelect(option.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Space.sm),
            )
        }
        Spacer(Modifier.weight(1f))
        EduPrimaryButton(
            text = stringResource(R.string.challenge_next),
            onClick = onNext,
            enabled = state.selectedOptionId != null,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun ChallengeResultScreen(
    state: ChallengeUiState,
    onReview: () -> Unit,
    onAgain: () -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
) {
    val result = state.result ?: return
    ChallengeScaffold(title = stringResource(entryTitle(state.kind)), onBack = onBack) {
        EduCard {
            if (state.kind == ChallengeKind.MASTERY) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        com.eyadmkv.eduquest.ui.component.AppIcons.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Spacer(Modifier.height(Space.md))
                Text(
                    text = stringResource(R.string.challenge_mastered_headline, state.topicName),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.height(Space.sm))
                Text(
                    text = stringResource(R.string.challenge_mastered_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.lg))
            } else {
                Text(
                    text = "${result.correct} / ${result.total}",
                    style = MaterialTheme.typography.displayMedium,
                )
                Text(
                    text = stringResource(R.string.challenge_result_correct),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.md))
            }
            LedgerRow(stringResource(R.string.challenge_result_wrong), "${result.wrong}")
            LedgerRow(stringResource(R.string.challenge_result_skipped), "${result.skipped}")
            LedgerRow(
                stringResource(
                    if (state.kind == ChallengeKind.TIMED) R.string.challenge_result_time_used
                    else R.string.challenge_result_time_taken,
                ),
                if (state.kind == ChallengeKind.TIMED) {
                    stringResource(
                        R.string.challenge_result_time_of_limit,
                        formatClock(result.elapsedSeconds),
                        formatClock(result.limitSeconds),
                    )
                } else {
                    formatClock(result.elapsedSeconds)
                },
            )
        }
        Spacer(Modifier.weight(1f))
        EduPrimaryButton(
            text = stringResource(
                if (state.kind == ChallengeKind.TIMED) R.string.challenge_result_review
                else R.string.challenge_back_to_topic,
            ),
            onClick = if (state.kind == ChallengeKind.TIMED) onReview else onDone,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.kind == ChallengeKind.TIMED) {
            Spacer(Modifier.height(Space.sm))
            EduSecondaryButton(
                text = stringResource(R.string.challenge_result_again),
                onClick = onAgain,
                modifier = Modifier.fillMaxWidth(),
            )
            EduTextButton(stringResource(R.string.challenge_done), onDone)
        }
    }
}

/**
 * The attempt behind the result, question by question.
 *
 * It shows what the learner picked and what the right answer was, from the same session the result
 * was counted from. A question the clock ran past is here with no given answer rather than a blank
 * or a guess, and the review says so by leaving that line out.
 */
@Composable
fun ChallengeReviewScreen(
    state: ChallengeUiState,
    onBack: () -> Unit,
) {
    ChallengeScaffold(title = stringResource(R.string.challenge_result_review), onBack = onBack) {
        if (state.review.isEmpty()) {
            Text(
                text = stringResource(R.string.challenge_review_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        state.review.forEach { item ->
            EduCard {
                Text(
                    text = stringResource(R.string.challenge_question_of, item.questionNumber, state.review.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    text = com.eyadmkv.eduquest.core.localization.BidiText.isolateFractions(item.prompt),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(Space.sm))
                item.givenLabel?.let { given ->
                    Text(
                        text = stringResource(R.string.result_answer_given, given),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.isCorrect) EduQuestTheme.colors.success
                        else MaterialTheme.colorScheme.error,
                    )
                }
                Text(
                    text = stringResource(R.string.result_answer_correct, item.correctLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = EduQuestTheme.colors.success,
                )
                item.explanation?.let { explanation ->
                    Spacer(Modifier.height(Space.sm))
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(Space.md))
        }
        Spacer(Modifier.weight(1f))
        EduPrimaryButton(
            text = stringResource(R.string.challenge_done),
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun ChallengeLockedScreen(
    state: ChallengeUiState,
    onGoToUnit: () -> Unit,
    onBack: () -> Unit,
) {
    ChallengeScaffold(title = stringResource(entryTitle(state.kind)), onBack = onBack) {
        EduCard {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    com.eyadmkv.eduquest.ui.component.AppIcons.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(Space.md))
            Text(
                text = stringResource(
                    if (state.kind == ChallengeKind.TIMED) R.string.challenge_locked_headline
                    else R.string.challenge_mastery_locked_headline,
                ),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(Space.sm))
            if (state.kind == ChallengeKind.TIMED) {
                Text(
                    text = stringResource(
                        R.string.challenge_locked_body,
                        state.topicName,
                        state.neededQuestions,
                        state.reviewedQuestions,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.lg))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(R.string.challenge_locked_reviewed),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${state.reviewedQuestions} / ${state.neededQuestions}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Spacer(Modifier.height(Space.sm))
                ProgressRail(
                    fraction = if (state.neededQuestions == 0) 0f
                    else state.reviewedQuestions.toFloat() / state.neededQuestions,
                )
            } else {
                Text(
                    text = stringResource(R.string.challenge_mastery_locked_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.lg))
                state.lessonTitles.forEachIndexed { index, title ->
                    LessonCheckRow(title = title, done = index < state.finishedLessons)
                    Spacer(Modifier.height(Space.sm))
                }
            }
        }
        Spacer(Modifier.weight(1f))
        EduPrimaryButton(
            text = stringResource(R.string.challenge_locked_go),
            onClick = onGoToUnit,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ChallengeScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            // The app draws edge to edge, so a screen that does not take the system bars draws its
            // header under the status bar clock.
            .windowInsetsPadding(WindowInsets.systemBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.screenInset),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Spacer(Modifier.width(Space.xs))
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(Space.sm))
        content()
        Spacer(Modifier.height(Space.xxl))
    }
}

@Composable
private fun RuleRow(text: String, leading: String?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(Radius.tab))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(leading, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(Space.md))
        }
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * The countdown, as words and as a rail. The time is written out because a bar alone tells a
 * learner that time is passing without telling them how much is left.
 */
@Composable
private fun TimerChip(remainingSeconds: Int) {
    val label = stringResource(R.string.challenge_time_left, formatClock(remainingSeconds))
    Box(
        Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = Space.md, vertical = Space.sm)
            .semantics { stateDescription = label },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun TopicChip(topic: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(horizontal = Space.md, vertical = Space.sm),
    ) {
        Text(
            text = topic,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LedgerRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = Space.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun LessonCheckRow(title: String, done: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    if (done) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (done) {
                Icon(
                    com.eyadmkv.eduquest.ui.component.AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Spacer(Modifier.width(Space.md))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Start,
            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun entryTitle(kind: ChallengeKind): Int =
    if (kind == ChallengeKind.TIMED) R.string.challenge_timed_title else R.string.challenge_mastery_title
