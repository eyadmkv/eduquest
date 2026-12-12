package com.eyadmkv.eduquest.feature.home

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import com.eyadmkv.eduquest.core.designsystem.component.quantityText
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduTextButton
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.ErrorState
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.ProgressRail
import com.eyadmkv.eduquest.core.designsystem.component.SectionHeader
import com.eyadmkv.eduquest.core.designsystem.component.StatItem
import com.eyadmkv.eduquest.core.designsystem.component.StatRow
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.designsystem.theme.SubjectTints
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.Subject
import com.eyadmkv.eduquest.ui.component.SubjectGlyph

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    contentPadding: PaddingValues,
    onOpenLesson: (String) -> Unit,
    onOpenSubject: (String) -> Unit,
    onSeeAllSubjects: () -> Unit,
    onOpenSettings: () -> Unit,
    onStartPractice: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locale = state.grade?.let { _ -> null }

    if (state.hasError) {
        ErrorState(
            title = stringResource(R.string.error_load_title),
            body = stringResource(R.string.error_load_body),
            retryLabel = stringResource(R.string.common_retry),
            onRetry = viewModel::retry,
            modifier = Modifier.padding(contentPadding),
        )
        return
    }
    if (state.isLoading) {
        ListSkeleton(
            heights = listOf(64.dp, 170.dp, 112.dp, 44.dp, 64.dp, 64.dp, 64.dp),
            spacing = Space.lg,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(top = Space.lg),
        )
        return
    }

    val greeting = when (state.greeting) {
        GreetingSlot.MORNING -> stringResource(R.string.home_greeting_morning)
        GreetingSlot.AFTERNOON -> stringResource(R.string.home_greeting_afternoon)
        GreetingSlot.EVENING -> stringResource(R.string.home_greeting_evening)
        GreetingSlot.NIGHT -> stringResource(R.string.home_greeting_night)
    }
    val contentLocale = com.eyadmkv.eduquest.core.localization.AppLanguage.current().contentLocale

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(
            start = Space.screenInset,
            end = Space.screenInset,
            top = Space.xl,
            bottom = Space.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(Space.lg),
    ) {
        item {
            Column {
                Text(
                    greeting,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    state.grade?.title?.resolve(contentLocale).orEmpty(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (state.subjects.isEmpty()) {
            item {
                EmptyState(
                    icon = AppIcons.Inventory,
                    title = stringResource(R.string.home_empty_title),
                    body = stringResource(R.string.home_empty_body),
                    actionLabel = stringResource(R.string.home_empty_action),
                    onAction = onOpenSettings,
                )
            }
        } else {
            state.continueLesson?.let { lesson ->
                item {
                    ContinueCard(
                        lesson = lesson,
                        subject = state.continueSubject,
                        contentLocale = contentLocale,
                        onResume = { onOpenLesson(lesson.id) },
                        onPractice = { onStartPractice(lesson.id) },
                    )
                }
            }

            if (state.continueLesson == null) {
                state.suggestedLesson?.let { lesson ->
                    item {
                        StartCard(
                            lesson = lesson,
                            subject = state.suggestedSubject,
                            contentLocale = contentLocale,
                            onOpen = { onOpenLesson(lesson.id) },
                        )
                    }
                }
            }

            state.summary?.let { summary ->
                if (summary.hasActivity) {
                    item { ActivityStrip(state, contentLocale) }
                }
            }

            state.reviewSuggestion?.let { suggestion ->
                item {
                    EduCard(
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onOpenSubject(suggestion.subjectId) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                AppIcons.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(Space.sm))
                            Text(
                                stringResource(R.string.home_review_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(Modifier.height(Space.xs))
                        Text(
                            suggestion.title.resolve(contentLocale),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            stringResource(
                                R.string.home_review_why,
                                suggestion.basis.correct,
                                suggestion.basis.attempts,
                                suggestion.basis.windowDays,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        state.reviewPracticeLessonId?.let { lessonId ->
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                EduTextButton(
                                    text = stringResource(R.string.lesson_start_practice),
                                    onClick = { onStartPractice(lessonId) },
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.home_subjects),
                    actionLabel = stringResource(R.string.home_all_subjects),
                    onAction = onSeeAllSubjects,
                )
            }
            items(state.subjects, key = { it.subject.id }) { card ->
                SubjectRow(
                    card = card,
                    contentLocale = contentLocale,
                    onClick = { onOpenSubject(card.subject.id) },
                )
            }
        }
    }
}

@Composable
private fun ContinueCard(
    lesson: Lesson,
    subject: Subject?,
    contentLocale: String,
    onResume: () -> Unit,
    onPractice: () -> Unit,
) {
    val tint = SubjectTints.forSubject(lesson.subjectId)
    EduCard(accent = tint.accent) {
        Text(
            stringResource(R.string.home_continue_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.sm))
        Text(
            lesson.title.resolve(contentLocale),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Space.xs))
        Text(
            stringResource(
                R.string.home_continue_body,
                subject?.title?.resolve(contentLocale).orEmpty(),
                stringResource(R.string.quiz_title),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.lg))
        // Side by side while the labels fit on one line each; stacked once the text is scaled up,
        // because a button that wraps its own label is worse than a button that takes a row.
        if (LocalDensity.current.fontScale >= 1.3f) {
            Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                EduPrimaryButton(
                    text = stringResource(R.string.home_continue_cta),
                    onClick = onResume,
                    icon = AppIcons.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                )
                com.eyadmkv.eduquest.core.designsystem.component.EduSecondaryButton(
                    text = stringResource(R.string.quiz_title),
                    onClick = onPractice,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                EduPrimaryButton(
                    text = stringResource(R.string.home_continue_cta),
                    onClick = onResume,
                    icon = AppIcons.ArrowForward,
                )
                com.eyadmkv.eduquest.core.designsystem.component.EduSecondaryButton(
                    text = stringResource(R.string.quiz_title),
                    onClick = onPractice,
                )
            }
        }
    }
}

@Composable
private fun StartCard(
    lesson: Lesson,
    subject: Subject?,
    contentLocale: String,
    onOpen: () -> Unit,
) {
    val tint = SubjectTints.forSubject(lesson.subjectId)
    EduCard(accent = tint.accent) {
        Text(
            stringResource(R.string.home_start_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.sm))
        Text(
            lesson.title.resolve(contentLocale),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Space.xs))
        Text(
            stringResource(R.string.home_start_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.lg))
        EduPrimaryButton(
            text = stringResource(R.string.home_start_cta),
            onClick = onOpen,
            icon = AppIcons.ArrowForward,
        )
    }
}

@Composable
private fun ActivityStrip(state: HomeState, contentLocale: String) {
    val summary = state.summary ?: return
    EduCard {
        Text(
            stringResource(R.string.home_activity_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.md))
        StatRow(
            items = listOf(
                StatItem(
                    value = EduQuestTheme.number(summary.questionsAnswered),
                    label = quantityText(R.plurals.noun_questions_answered, summary.questionsAnswered, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(summary.questionsAnswered)),
                ),
                StatItem(
                    value = "${EduQuestTheme.number(summary.accuracyPercent)}%",
                    label = stringResource(R.string.progress_accuracy),
                    tint = EduQuestTheme.colors.success,
                ),
                StatItem(
                    value = EduQuestTheme.number(summary.activeDays),
                    label = quantityText(R.plurals.noun_days_active, summary.activeDays, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(summary.activeDays)),
                    tint = MaterialTheme.colorScheme.secondary,
                ),
            ),
        )
    }
}

@Composable
private fun SubjectRow(
    card: HomeSubjectCard,
    contentLocale: String,
    onClick: () -> Unit,
) {
    val tint = SubjectTints.forSubject(card.subject.id)
    EduCard(onClick = onClick, accent = tint.accent, contentPadding = Space.md) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(Radius.button))
                    .background(tint.container),
                contentAlignment = Alignment.Center,
            ) {
                SubjectGlyph(
                    subjectId = card.subject.id,
                    tint = tint.onContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(Space.md))
            Column(Modifier.weight(1f)) {
                Text(
                    card.subject.title.resolve(contentLocale),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                ProgressRail(
                    fraction = if (card.lessonCount == 0) 0f else card.completedLessons.toFloat() / card.lessonCount,
                    height = 5.dp,
                    color = tint.accent,
                )
            }
            Spacer(Modifier.width(Space.md))
            Text(
                "${EduQuestTheme.number(card.completedLessons)}/${EduQuestTheme.number(card.lessonCount)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
