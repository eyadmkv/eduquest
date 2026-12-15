package com.eyadmkv.eduquest.feature.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import kotlin.math.roundToInt
import androidx.compose.ui.res.stringResource
import com.eyadmkv.eduquest.core.designsystem.theme.Motion
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.Hairline
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.eyadmkv.eduquest.core.designsystem.component.AnswerOption
import com.eyadmkv.eduquest.core.designsystem.component.AnswerVisualState
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EduSecondaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.LessonCallout
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.core.designsystem.component.ProgressRail
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.LocalMotionEnabled
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.designsystem.theme.numericStyle

@Composable
fun QuizScreen(
    lessonId: String,
    viewModel: QuizViewModel,
    onBack: () -> Unit,
    onFinished: (String) -> Unit,
) {
    LaunchedEffect(lessonId) { viewModel.start(lessonId) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    when {
        state.isLoading -> ListSkeleton(
            heights = listOf(16.dp, 140.dp, 64.dp, 64.dp, 64.dp, 64.dp),
            modifier = Modifier.fillMaxSize().padding(top = Space.xxl),
        )
        state.hasError -> Column(Modifier.fillMaxSize().testTag("error-quiz")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.padding(Space.sm).size(48.dp)) {
                    Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Text(
                    stringResource(R.string.quiz_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            com.eyadmkv.eduquest.core.designsystem.component.ErrorState(
                title = stringResource(R.string.error_load_title),
                body = stringResource(R.string.error_load_body),
                retryLabel = stringResource(R.string.common_retry),
                onRetry = viewModel::retry,
            )
        }
        state.unavailable -> EmptyState(
            icon = AppIcons.Cancel,
            title = stringResource(R.string.quiz_no_questions),
            body = stringResource(R.string.lesson_practice_unavailable),
        )
        else -> {
            val question = state.currentQuestion ?: return
            Column(Modifier.fillMaxSize()) {
                Spacer(Modifier.height(Space.md))
                Row(
                    Modifier.padding(horizontal = Space.screenInset),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                    Spacer(Modifier.width(Space.xs))
                    Column {
                        MetaLabel(stringResource(R.string.quiz_title))
                        Text(
                            stringResource(R.string.quiz_question_of, state.questionIndex + 1, state.total),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(Modifier.height(Space.md))
                ProgressRail(
                    fraction = (state.questionIndex + 1).toFloat() / state.total,
                    modifier = Modifier.padding(horizontal = Space.screenInset),
                )
                Spacer(Modifier.height(Space.xl))

                // The question, its answers and the action are one composed block, optically
                // centred between the header and the bottom edge. The button sits next to what it
                // acts on instead of being stranded at the foot of the screen.
                // The question and its feedback scroll; the action does not. The feedback grows
                // with the explanation, and an explanation must never be able to push the button
                // that ends the question off the screen. The bar is a sibling of the scrolling
                // area, not an overlay, so no card can end up underneath it either.
                val motionOn = LocalMotionEnabled.current
                androidx.compose.animation.AnimatedContent(
                    // The question itself is the animated content, so the fade runs when the
                    // question changes and not when feedback for the same question arrives.
                    targetState = question,
                    transitionSpec = {
                        val d = if (motionOn) Motion.Medium else 0
                        (androidx.compose.animation.fadeIn(tween(d)) +
                            androidx.compose.animation.slideInHorizontally(tween(d, easing = Motion.Emphasis)) { it / 10 }) togetherWith
                            (androidx.compose.animation.fadeOut(tween(d)) +
                                androidx.compose.animation.slideOutHorizontally(tween(d)) { -it / 10 })
                    },
                    label = "question",
                    modifier = Modifier.weight(1f),
                ) { current ->
                    // A fresh scroll state per question: arriving at question two halfway down
                    // question one's explanation would be disorienting.
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = Space.screenInset),
                    ) {
                        Text(
                            com.eyadmkv.eduquest.core.localization.BidiText.isolateFractions(current.prompt.resolve(state.contentLocale)),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(Space.xl))
                        // The packs put the correct option second 65% of the time, so a learner
                        // who always taps the second row would score two thirds without reading.
                        // The order is seeded per session and per question: stable while the
                        // learner reads, different every session. Taps still map by option id,
                        // so the recorded answer is unchanged.
                        val orderedOptions = remember(current.id, state.sessionId) {
                            com.eyadmkv.eduquest.domain.rules.OptionOrder.apply(
                                sessionId = state.sessionId,
                                questionId = current.id,
                                options = current.options,
                            )
                        }
                        orderedOptions.forEach { option ->
                            val visual = when {
                                state.feedback == null -> AnswerVisualState.Idle
                                option.id in current.correctOptionIds -> AnswerVisualState.Correct
                                option.id == state.feedback?.selectedOptionId -> AnswerVisualState.Incorrect
                                else -> AnswerVisualState.Idle
                            }
                            AnswerOption(
                                label = com.eyadmkv.eduquest.core.localization.BidiText.isolateFractions(option.text.resolve(state.contentLocale)),
                                selected = state.selectedOptionId == option.id,
                                onClick = { viewModel.select(option.id) },
                                state = visual,
                                enabled = state.feedback == null,
                            )
                            Spacer(Modifier.height(Space.sm))
                        }

                        val feedbackMotion = if (motionOn) Motion.Medium else 0
                        AnimatedVisibility(
                            visible = state.feedback != null,
                            enter = fadeIn(tween(feedbackMotion)) +
                                expandVertically(tween(feedbackMotion, easing = Motion.Emphasis)),
                            exit = fadeOut(tween(if (motionOn) Motion.Short else 0)) +
                                shrinkVertically(tween(if (motionOn) Motion.Short else 0)),
                        ) {
                            state.feedback?.let { feedback ->
                                Column {
                                    Spacer(Modifier.height(Space.md))
                                    FeedbackCard(
                                        isCorrect = feedback.isCorrect,
                                        correctAnswer = question.options
                                            .firstOrNull { it.id in question.correctOptionIds }
                                            ?.text?.resolve(state.contentLocale)
                                            .orEmpty(),
                                        explanation = feedback.explanation?.resolve(state.contentLocale),
                                    )
                                }
                            }
                        }
                        // Breathing room at the end of the scroll, so the last card is not
                        // jammed against the bar when the content is scrolled all the way down.
                        Spacer(Modifier.height(Space.xxl))
                    }
                }

                PinnedActionBar {
                    if (state.feedback == null) {
                        EduPrimaryButton(
                            text = stringResource(R.string.quiz_submit),
                            onClick = viewModel::submit,
                            enabled = state.canSubmit,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        EduPrimaryButton(
                            text = if (state.isLastQuestion) stringResource(R.string.quiz_finish) else stringResource(R.string.quiz_next),
                            onClick = { viewModel.next(onFinished) },
                            modifier = Modifier.fillMaxWidth(),
                            icon = AppIcons.ArrowForward,
                        )
                    }
                }
            }
        }
    }
}

/**
 * The one action a screen offers, pinned to the foot of the screen.
 *
 * It is a sibling of the scrolling content rather than an overlay, so nothing can hide under
 * it, and it carries the navigation-bar inset itself so a gesture bar cannot cover the button.
 */
@Composable
private fun PinnedActionBar(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = Space.screenInset),
    ) {
        Hairline()
        Spacer(Modifier.height(Space.md))
        content()
        Spacer(Modifier.height(Space.md))
    }
}


@Composable
private fun FeedbackCard(isCorrect: Boolean, correctAnswer: String, explanation: String?) {
    val container = if (isCorrect) EduQuestTheme.colors.successContainer else MaterialTheme.colorScheme.errorContainer
    val onContainer = if (isCorrect) EduQuestTheme.colors.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer
    // Announced when it appears: a result that is only visible is a result a screen-reader user
    // has to hunt for.
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.card))
                .background(container)
                .padding(Space.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // No icon here: the answer option above already shows the tick or the cross, and the
            // banner only has to say what the result was.
            Text(
                stringResource(if (isCorrect) R.string.quiz_correct else R.string.quiz_incorrect),
                style = MaterialTheme.typography.titleSmall,
                color = onContainer,
            )
        }
        if (!isCorrect) {
            Spacer(Modifier.height(Space.sm))
            Text(
                stringResource(R.string.quiz_correct_answer, correctAnswer),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (explanation != null) {
            Spacer(Modifier.height(Space.sm))
            LessonCallout(
                toneLabel = stringResource(R.string.quiz_explanation),
                body = explanation,
                icon = AppIcons.Lightbulb,
                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                onContainer = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ScoreRing(percent: Int) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val arc = MaterialTheme.colorScheme.primary
    // The ring fills and the number counts up together, driven by the same float, so the number
    // can never disagree with the arc. Both are zero-length when motion is off.
    val sweep by animateFloatAsState(
        targetValue = percent.coerceIn(0, 100).toFloat(),
        animationSpec = tween(
            if (EduQuestTheme.motionEnabled) Motion.Long * 2 else 0,
            easing = Motion.Emphasis,
        ),
        label = "scoreSweep",
    )
    Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = arc,
                startAngle = -90f,
                sweepAngle = 360f * (sweep / 100f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.percent(sweep.roundToInt()),
            style = numericStyle(24, EduQuestTheme.isArabic),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun ResultScreen(
    sessionId: String,
    viewModel: QuizViewModel,
    onRetry: (String) -> Unit,
    onBackToSubject: (String?) -> Unit,
) {
    LaunchedEffect(sessionId) { viewModel.loadResult(sessionId) }
    val state by viewModel.result.collectAsStateWithLifecycle()
    val motionOn = LocalMotionEnabled.current

    if (state.isLoading) {
        ListSkeleton(
            heights = listOf(160.dp, 96.dp, 96.dp),
            modifier = Modifier.fillMaxSize().padding(top = Space.xxl),
        )
        return
    }

    Column(Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(
            start = Space.screenInset,
            end = Space.screenInset,
            top = Space.xxl,
            bottom = Space.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        item {
            MetaLabel(state.lessonTitle)
            Spacer(Modifier.height(Space.xs))
            Text(
                stringResource(R.string.result_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Space.lg))
            EduCard(elevated = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ScoreRing(percent = state.score.percent)
                    Spacer(Modifier.width(Space.lg))
                    Column {
                        Text(
                            stringResource(R.string.result_score, state.score.correct, state.score.total),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(Modifier.height(Space.md))
                state.level?.let { level ->
                    // What this practice earned comes first and stands alone: the running total
                    // underneath is a different fact and used to be read as this practice's pay.
                    Text(
                        // A replay earns nothing by the owner's rule, and "+0 XP" would read as
                        // a bug. Say why instead.
                        if (state.xpEarned > 0) {
                            stringResource(R.string.result_xp_earned, state.xpEarned)
                        } else {
                            stringResource(R.string.result_xp_none)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(Space.md))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.result_level, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(level)),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.weight(1f))
                        MetaLabel(stringResource(R.string.result_xp_total, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(state.totalXp)))
                    }
                    Spacer(Modifier.height(Space.sm))
                    val progress by animateFloatAsState(
                        targetValue = (state.xpIntoLevel / 100f).coerceIn(0f, 1f),
                        animationSpec = tween(if (motionOn) Motion.Medium else 0, easing = Motion.Emphasis),
                        label = "xp-progress",
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        drawStopIndicator = {},
                        gapSize = 0.dp,
                    )
                    state.xpForNextLevel?.let { remaining ->
                        Spacer(Modifier.height(Space.xs))
                        Text(
                            stringResource(
                            R.string.result_xp_to_next_level,
                            com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(remaining),
                        ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(Space.sm))
                }
                Text(
                    stringResource(R.string.result_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // A heading that says "look at these again" over "every question was correct" is a
        // contradiction. With nothing to review, the heading goes and the sentence stands alone.
        if (state.incorrect.isNotEmpty()) {
            item {
                Text(
                    stringResource(R.string.result_review_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (state.incorrect.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.result_no_review),
                    style = MaterialTheme.typography.bodyMedium,
                    color = EduQuestTheme.colors.success,
                )
            }
        } else {
            state.incorrect.forEach { (question, attempt) ->
                item(key = question.id) {
                    EduCard(accent = MaterialTheme.colorScheme.error) {
                        Text(
                            com.eyadmkv.eduquest.core.localization.BidiText.isolateFractions(question.prompt.resolve(state.contentLocale)),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(Space.sm))
                        val given = question.options.firstOrNull { it.id == attempt.selectedOptionId }
                            ?.text?.resolve(state.contentLocale).orEmpty()
                        val correct = question.options.firstOrNull { it.id in question.correctOptionIds }
                            ?.text?.resolve(state.contentLocale).orEmpty()
                        Text(
                            stringResource(R.string.result_answer_given, given),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            stringResource(R.string.result_answer_correct, correct),
                            style = MaterialTheme.typography.bodySmall,
                            color = EduQuestTheme.colors.success,
                        )
                        question.explanation?.let { explanation ->
                            Spacer(Modifier.height(Space.sm))
                            Text(
                                explanation.resolve(state.contentLocale),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

    }

    // The two actions stay at the foot of the screen, so the score and the review list scroll
    // under them instead of leaving a block of empty paper below the buttons.
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Space.screenInset)
            .padding(top = Space.sm, bottom = Space.lg),
    ) {
        EduPrimaryButton(
            text = stringResource(R.string.result_back_to_subject),
            onClick = { onBackToSubject(state.subjectId) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.sm))
        EduSecondaryButton(
            text = stringResource(R.string.result_retry),
            onClick = { state.lessonId?.let(onRetry) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    }
}
