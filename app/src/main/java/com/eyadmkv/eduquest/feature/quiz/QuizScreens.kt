package com.eyadmkv.eduquest.feature.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.AnswerOption
import com.eyadmkv.eduquest.core.designsystem.component.AnswerVisualState
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EduSecondaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.LessonCallout
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.core.designsystem.component.ProgressRail
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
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
        state.isLoading -> LoadingState()
        state.unavailable -> EmptyState(
            icon = Icons.Rounded.Cancel,
            title = stringResource(R.string.quiz_no_questions),
            body = stringResource(R.string.lesson_practice_unavailable),
        )
        else -> {
            val question = state.currentQuestion ?: return
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = Space.screenInset),
            ) {
                Spacer(Modifier.height(Space.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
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
                ProgressRail(fraction = (state.questionIndex + 1).toFloat() / state.total)
                Spacer(Modifier.height(Space.xxl))

                // The question, its answers and the action are one composed block, optically
                // centred between the header and the bottom edge. The button sits next to what it
                // acts on instead of being stranded at the foot of the screen.
                Column(Modifier.weight(1f)) {
                    // Optical centring: slightly above true centre, which is where a block of
                    // text and controls looks balanced on a tall screen.
                    Spacer(Modifier.weight(1f))
                    Text(
                        question.prompt.resolve(state.contentLocale),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(Space.xl))
                    question.options.forEach { option ->
                        val visual = when {
                            state.feedback == null -> AnswerVisualState.Idle
                            option.id in question.correctOptionIds -> AnswerVisualState.Correct
                            option.id == state.feedback?.selectedOptionId -> AnswerVisualState.Incorrect
                            else -> AnswerVisualState.Idle
                        }
                        AnswerOption(
                            label = option.text.resolve(state.contentLocale),
                            selected = state.selectedOptionId == option.id,
                            onClick = { viewModel.select(option.id) },
                            state = visual,
                            enabled = state.feedback == null,
                        )
                        Spacer(Modifier.height(Space.sm))
                    }

                    state.feedback?.let { feedback ->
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

                    Spacer(Modifier.height(Space.xl))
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
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        )
                    }
                    Spacer(Modifier.weight(1.15f))
                }
                Spacer(Modifier.height(Space.xl))
            }
        }
    }
}

@Composable
private fun FeedbackCard(isCorrect: Boolean, correctAnswer: String, explanation: String?) {
    val container = if (isCorrect) EduQuestTheme.colors.successContainer else MaterialTheme.colorScheme.errorContainer
    val onContainer = if (isCorrect) EduQuestTheme.colors.onSuccessContainer else MaterialTheme.colorScheme.onErrorContainer
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.card))
                .background(container)
                .padding(Space.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                contentDescription = null,
                tint = onContainer,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(Space.sm))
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
                icon = Icons.Rounded.Lightbulb,
                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                onContainer = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun ResultScreen(
    sessionId: String,
    viewModel: QuizViewModel,
    onRetry: (String) -> Unit,
    onBackToSubject: () -> Unit,
) {
    LaunchedEffect(sessionId) { viewModel.loadResult(sessionId) }
    val state by viewModel.result.collectAsStateWithLifecycle()

    if (state.isLoading) {
        LoadingState()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Space.screenInset,
            end = Space.screenInset,
            top = Space.xxl,
            bottom = Space.xxxl,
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
            EduCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "${state.score.percent}%",
                            style = numericStyle(26, EduQuestTheme.isArabic),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.width(Space.lg))
                    Column {
                        Text(
                            stringResource(R.string.result_score, state.score.correct, state.score.total),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            stringResource(R.string.result_accuracy, state.score.percent.toString()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(Space.md))
                Text(
                    stringResource(R.string.result_saved),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    stringResource(R.string.result_reward_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            Text(
                stringResource(R.string.result_review_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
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
                            question.prompt.resolve(state.contentLocale),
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

        item {
            Spacer(Modifier.height(Space.sm))
            EduPrimaryButton(
                text = stringResource(R.string.result_back_to_subject),
                onClick = onBackToSubject,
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
