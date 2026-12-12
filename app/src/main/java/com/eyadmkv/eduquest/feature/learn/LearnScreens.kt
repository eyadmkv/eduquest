package com.eyadmkv.eduquest.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.ErrorState
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.core.designsystem.component.ProgressRail
import com.eyadmkv.eduquest.core.designsystem.component.ScreenHeader
import com.eyadmkv.eduquest.core.designsystem.component.SectionHeader
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.designsystem.theme.SubjectTints
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.LessonProgress
import com.eyadmkv.eduquest.domain.model.LessonStatus
import com.eyadmkv.eduquest.ui.component.MascotSlot
import com.eyadmkv.eduquest.ui.component.SubjectGlyph

@Composable
fun LearnScreen(
    viewModel: LearnViewModel,
    contentPadding: PaddingValues,
    onOpenSubject: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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
        // Shape first: the page keeps the outline of the list it is about to show, so a tab
        // switch hands over to a page rather than to a spinner on an empty surface.
        ListSkeleton(
            rows = 3,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(top = Space.lg),
        )
        return
    }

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
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        item {
            ScreenHeader(
                title = stringResource(R.string.subjects_title),
                eyebrow = state.grade?.title?.resolve(state.contentLocale),
            )
            Spacer(Modifier.height(Space.sm))
        }

        if (state.subjects.isEmpty()) {
            item {
                EmptyState(
                    icon = AppIcons.Inventory,
                    title = stringResource(R.string.subjects_empty_title),
                    body = stringResource(R.string.subjects_empty_body),
                    actionLabel = stringResource(R.string.home_empty_action),
                    onAction = onOpenSettings,
                )
            }
        } else {
            items(state.subjects, key = { it.subject.id }) { item ->
                SubjectCard(item, state.contentLocale) { onOpenSubject(item.subject.id) }
            }
        }
    }
}

@Composable
private fun SubjectCard(item: LearnSubject, contentLocale: String, onClick: () -> Unit) {
    val tint = SubjectTints.forSubject(item.subject.id)
    EduCard(
        onClick = onClick,
        accent = tint.accent,
        modifier = Modifier.testTag("subject-row"),
    ) {
        // One row rhythm for the whole list. A subject whose name runs long gets two lines and
        // every row reserves that space, so no single row is taller than its neighbours.
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 96.dp)) {
            // The mascot slot draws the real mascot when its art is bundled, and the subject
            // glyph in a tinted disc when it is not. No screen ever shows a broken image.
            MascotSlot(
                subjectId = item.subject.id,
                label = item.subject.title.resolve(contentLocale),
                tint = tint.onContainer,
                container = tint.container,
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.width(Space.md))
            Column(Modifier.weight(1f)) {
                Text(
                    item.subject.title.resolve(contentLocale),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    // Reserved two-line space, so "English (first foreign language)" and
                    // "Mathematics" occupy the same height and the list keeps its rhythm.
                    minLines = 2,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    pluralStringResource(
                        R.plurals.subjects_progress,
                        item.lessonCount,
                        com.eyadmkv.eduquest.core.localization.Digits.of(item.completed, contentLocale),
                        com.eyadmkv.eduquest.core.localization.Digits.of(item.lessonCount, contentLocale),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.sm))
                ProgressRail(
                    fraction = if (item.lessonCount == 0) 0f else item.completed.toFloat() / item.lessonCount,
                    color = tint.accent,
                    height = 6.dp,
                )
            }
            Spacer(Modifier.width(Space.sm))
            Icon(
                AppIcons.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun SubjectDetailScreen(
    subjectId: String,
    viewModel: SubjectDetailViewModel,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onStartPractice: (String) -> Unit,
    onOpenChallenge: (String, String) -> Unit = { _, _ -> },
) {
    LaunchedEffect(subjectId) { viewModel.load(subjectId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tint = SubjectTints.forSubject(subjectId)

    if (state.hasError) {
        // The tag proves this is the subject route's own error branch, and the label tells the
        // learner where they are even though the content failed.
        Column(Modifier.fillMaxSize().testTag("error-subject")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.padding(Space.sm).size(48.dp)) {
                    Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Text(
                    stringResource(R.string.screen_subject),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            ErrorState(
                title = stringResource(R.string.error_load_title),
                body = stringResource(R.string.error_load_body),
                retryLabel = stringResource(R.string.common_retry),
                onRetry = viewModel::retry,
            )
        }
        return
    }
    if (state.isLoading) {
        ListSkeleton(
            heights = listOf(140.dp, 80.dp, 80.dp, 80.dp, 80.dp),
            modifier = Modifier.fillMaxSize().padding(top = Space.xxl),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Space.screenInset,
            end = Space.screenInset,
            top = Space.md,
            bottom = Space.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Spacer(Modifier.width(Space.xs))
                MetaLabel(stringResource(R.string.subjects_title))
            }
            Spacer(Modifier.height(Space.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(Radius.card))
                        .background(tint.container),
                    contentAlignment = Alignment.Center,
                ) {
                    SubjectGlyph(subjectId, tint.onContainer, Modifier.size(28.dp))
                }
                Spacer(Modifier.width(Space.md))
                Column {
                    Text(
                        state.subject?.title?.resolve(state.contentLocale).orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        pluralStringResource(
                            R.plurals.subjects_progress,
                            state.total,
                            com.eyadmkv.eduquest.core.localization.Digits.of(state.completed, state.contentLocale),
                            com.eyadmkv.eduquest.core.localization.Digits.of(state.total, state.contentLocale),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(Space.md))
            ProgressRail(
                fraction = if (state.total == 0) 0f else state.completed.toFloat() / state.total,
                color = tint.accent,
            )
            // Once, under the rail: the rail belongs to the count above it, so the sentence sits
            // below both rather than wedged between them. Not on unit or lesson rows.
            Spacer(Modifier.height(Space.sm))
            com.eyadmkv.eduquest.core.designsystem.component.PackMarkingNote(state.marking)
        }

        if (state.units.isEmpty()) {
            item {
                EmptyState(
                    icon = AppIcons.Inventory,
                    title = stringResource(R.string.subjects_empty_title),
                    body = stringResource(R.string.subject_empty_lessons),
                )
            }
        }

        state.units.forEach { unit ->
            item(key = unit.unit.id) {
                Spacer(Modifier.height(Space.md))
                SectionHeader(title = unit.unit.title.resolve(state.contentLocale))
                // The two challenges sit with the topic they belong to, not in a menu: they are
                // about this topic's questions, and a learner looks for them where the lessons are.
                ChallengeRow(
                    onTimed = { onOpenChallenge(unit.unit.id, "TIMED") },
                    onMastery = { onOpenChallenge(unit.unit.id, "MASTERY") },
                )
            }
            items(unit.lessons, key = { it.id }) { lesson ->
                LessonRow(
                    lesson = lesson,
                    progress = state.progress[lesson.id],
                    contentLocale = state.contentLocale,
                    accent = tint.accent,
                    onClick = { onOpenLesson(lesson.id) },
                    onPractice = { onStartPractice(lesson.id) },
                )
            }
        }

    }
}

@Composable
private fun LessonRow(
    lesson: Lesson,
    progress: LessonProgress?,
    contentLocale: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    onPractice: () -> Unit,
) {
    val status = progress?.status ?: LessonStatus.NOT_STARTED
    EduCard(onClick = onClick, contentPadding = Space.md) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(Radius.tab))
                    .background(if (status == LessonStatus.COMPLETED) EduQuestTheme.colors.successContainer else MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                if (status == LessonStatus.COMPLETED) {
                    Icon(
                        AppIcons.CheckCircle,
                        contentDescription = null,
                        tint = EduQuestTheme.colors.onSuccessContainer,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        EduQuestTheme.number(lesson.sortOrder),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(Space.md))
            Column(Modifier.weight(1f)) {
                Text(
                    lesson.title.resolve(contentLocale),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when (status) {
                        LessonStatus.COMPLETED -> stringResource(R.string.subject_lesson_status_done)
                        LessonStatus.IN_PROGRESS -> stringResource(R.string.subject_lesson_status_in_progress)
                        LessonStatus.NOT_STARTED -> stringResource(R.string.subject_lesson_status_new)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (status == LessonStatus.COMPLETED) EduQuestTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (status == LessonStatus.IN_PROGRESS) {
                com.eyadmkv.eduquest.core.designsystem.component.EduTextButton(
                    text = stringResource(R.string.quiz_title),
                    onClick = onPractice,
                )
            } else {
                Icon(
                    AppIcons.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * The two ways into a topic's challenges. Both are always shown: a locked challenge that explains
 * what would open it is more useful than a row that silently is not there.
 */
@Composable
private fun ChallengeRow(onTimed: () -> Unit, onMastery: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = Space.sm),
        horizontalArrangement = Arrangement.spacedBy(Space.sm),
    ) {
        ChallengeChip(
            icon = AppIcons.Trophy,
            label = stringResource(R.string.challenge_timed_title),
            onClick = onTimed,
            modifier = Modifier.weight(1f),
        )
        ChallengeChip(
            icon = AppIcons.CheckCircle,
            label = stringResource(R.string.challenge_mastery_title),
            onClick = onMastery,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ChallengeChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .heightIn(min = Space.touchTarget)
            .clip(RoundedCornerShape(Radius.button))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(horizontal = Space.md, vertical = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(Space.sm))
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
