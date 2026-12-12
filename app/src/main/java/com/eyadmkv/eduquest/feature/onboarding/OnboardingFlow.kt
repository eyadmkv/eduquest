package com.eyadmkv.eduquest.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import com.eyadmkv.eduquest.core.designsystem.theme.LocalMotionEnabled
import com.eyadmkv.eduquest.core.designsystem.theme.Motion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EduTextButton
import com.eyadmkv.eduquest.core.designsystem.component.Hairline
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.designsystem.theme.SubjectTints

/**
 * Onboarding: welcome, language, stage, grade, optional subjects, review.
 *
 * The step is persisted after every advance, so a killed process resumes on the same step
 * instead of sending the learner back to the beginning.
 */
@Composable
fun OnboardingFlow(
    viewModel: OnboardingViewModel,
    onFinished: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Space.screenInset),
    ) {
        Spacer(Modifier.height(Space.xl))
        StepRail(current = state.step, total = OnboardingViewModel.TOTAL_STEPS)
        Spacer(Modifier.height(Space.xl))
        val motionOn = LocalMotionEnabled.current
        // Steps move in the direction you are travelling: forward pushes in from the end edge,
        // back comes from the start edge, so the rail and the motion agree.
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                val forward = targetState > initialState
                val d = if (motionOn) Motion.Medium else 0
                val fade = if (motionOn) Motion.Short else 0
                (fadeIn(tween(d)) + slideInHorizontally(tween(d, easing = Motion.Emphasis)) {
                    if (forward) it / 10 else -it / 10
                }) togetherWith
                    (fadeOut(tween(fade)) + slideOutHorizontally(tween(fade)) {
                        if (forward) -it / 20 else it / 20
                    })
            },
            modifier = Modifier.weight(1f),
            label = "onboardingStep",
        ) { step ->
            if (step == 0) {
                // The welcome step composes to the full height instead of scrolling: it has one
                // idea to land, and a scrollable column cannot distribute that space.
                Box(Modifier.fillMaxSize()) { WelcomeStep() }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    when (step) {
                        1 -> LanguageStep(state, viewModel)
                        2 -> StageStep(state, viewModel)
                        3 -> GradeStep(state, viewModel)
                        4 -> SubjectStep(state, viewModel)
                        else -> ReviewStep(state, viewModel)
                    }
                    Spacer(Modifier.height(Space.xxl))
                }
            }
        }
        Hairline()
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = Space.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (state.step > 0) {
                EduTextButton(stringResource(R.string.common_back), viewModel::back)
            } else {
                Spacer(Modifier.width(1.dp))
            }
            val isLast = state.step == OnboardingViewModel.TOTAL_STEPS - 1
            EduPrimaryButton(
                text = if (isLast) stringResource(R.string.ob_finish) else stringResource(R.string.ob_continue),
                onClick = {
                    if (isLast) {
                        viewModel.finish(onFinished)
                    } else {
                        viewModel.next()
                    }
                },
                enabled = state.canContinue && !state.isSaving,
                icon = if (isLast) null else AppIcons.ArrowForward,
            )
        }
    }
}

@Composable
private fun StepRail(current: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        repeat(total) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(
                        if (index <= current) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHighest,
                    ),
            )
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(Space.xxxl))
        Text(
            text = stringResource(R.string.ob_welcome_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Space.lg))
        Text(
            text = stringResource(R.string.ob_welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xxl))
        // One card that carries the product promise. No stacked layers behind it: a half-stack
        // reads as a rendering fault, so the space is earned by content instead.
        EduCard(
            accent = MaterialTheme.colorScheme.primary,
            contentPadding = Space.xl,
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Space.lg))
            ClaimRow(
                icon = AppIcons.Lock,
                title = stringResource(R.string.ob_claim_account),
                body = stringResource(R.string.ob_claim_account_body),
            )
            ClaimRow(
                icon = AppIcons.Block,
                title = stringResource(R.string.ob_claim_ads),
                body = stringResource(R.string.ob_claim_ads_body),
            )
            ClaimRow(
                icon = AppIcons.CloudOff,
                title = stringResource(R.string.ob_claim_offline),
                body = stringResource(R.string.ob_claim_offline_body),
                last = true,
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun ClaimRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    last: Boolean = false,
) {
    Row(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(Radius.button))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(17.dp),
            )
        }
        Spacer(Modifier.width(Space.md))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (!last) {
        Spacer(Modifier.height(Space.lg))
    }
}

@Composable
private fun LanguageStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ob_language_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Space.sm))
        Text(
            stringResource(R.string.ob_language_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        com.eyadmkv.eduquest.core.localization.AppLanguage.ALL.forEach { language ->
            SelectableRow(
                title = stringResource(language.labelResId),
                subtitle = stringResource(language.descriptionResId),
                selected = state.language == language,
                onClick = { viewModel.selectLanguage(language) },
            )
            Spacer(Modifier.height(Space.sm))
        }
    }
}

@Composable
private fun StageStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ob_stage_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Space.sm))
        Text(
            stringResource(R.string.ob_stage_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        state.stages.forEach { stage ->
            SelectableRow(
                title = stage.title.resolve(state.contentLocale),
                subtitle = null,
                selected = state.stageId == stage.id,
                onClick = { viewModel.selectStage(stage.id) },
            )
            Spacer(Modifier.height(Space.sm))
        }
    }
}

@Composable
private fun GradeStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ob_grade_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Space.sm))
        Text(
            stringResource(R.string.ob_grade_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        state.grades.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.sm), modifier = Modifier.fillMaxWidth()) {
                row.forEach { grade ->
                    Box(Modifier.weight(1f)) {
                        SelectableRow(
                            title = grade.shortTitle.resolve(state.contentLocale),
                            subtitle = null,
                            selected = state.gradeId == grade.id,
                            onClick = { viewModel.selectGrade(grade.id) },
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(Space.sm))
        }
    }
}

@Composable
private fun SubjectStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ob_subjects_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Space.sm))
        Text(
            stringResource(R.string.ob_subjects_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        if (state.availableSubjects.isEmpty()) {
            Text(
                stringResource(R.string.ob_subjects_none_available),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            state.availableSubjects.forEach { subject ->
                val selected = subject.id in state.selectedSubjects
                SelectableRow(
                    title = subject.title.resolve(state.contentLocale),
                    subtitle = null,
                    selected = selected,
                    onClick = { viewModel.toggleSubject(subject.id) },
                )
                Spacer(Modifier.height(Space.sm))
            }
            Spacer(Modifier.height(Space.sm))
            EduTextButton(stringResource(R.string.ob_subjects_skip), viewModel::clearSubjects)
        }
    }
}

@Composable
private fun ReviewStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ob_review_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Space.sm))
        Text(
            stringResource(R.string.ob_review_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        ReviewRow(stringResource(R.string.ob_review_language), stringResource(state.language.labelResId), onEdit = { viewModel.goTo(1) })
        ReviewRow(
            stringResource(R.string.ob_review_stage),
            state.stages.firstOrNull { it.id == state.stageId }?.title?.resolve(state.contentLocale).orEmpty(),
            onEdit = { viewModel.goTo(2) },
        )
        ReviewRow(
            stringResource(R.string.ob_review_grade),
            state.grades.firstOrNull { it.id == state.gradeId }?.title?.resolve(state.contentLocale).orEmpty(),
            onEdit = { viewModel.goTo(3) },
        )
        ReviewRow(
            stringResource(R.string.ob_review_subjects),
            if (state.selectedSubjects.isEmpty()) {
                stringResource(R.string.ob_review_subjects_none)
            } else {
                state.availableSubjects
                    .filter { it.id in state.selectedSubjects }
                    .joinToString(", ") { it.title.resolve(state.contentLocale) }
            },
            onEdit = { viewModel.goTo(4) },
        )
    }
}

@Composable
private fun ReviewRow(label: String, value: String, onEdit: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = Space.md)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            EduTextButton(stringResource(R.string.ob_change), onEdit)
        }
        Text(
            value.ifBlank { "—" },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Space.sm))
        Hairline()
    }
}

@Composable
private fun SelectableRow(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Radius.card))
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(Radius.card))
            .clickable(onClick = onClick)
            .padding(horizontal = Space.lg, vertical = Space.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                )
            }
        }
        if (selected) {
            Icon(
                AppIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
