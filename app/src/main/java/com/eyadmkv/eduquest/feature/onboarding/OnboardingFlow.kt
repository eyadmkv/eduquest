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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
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

    // Coming back from a language change, the screen arrives instead of appearing mirrored: one
    // fade over 220ms with a 12dp slide from the new leading edge. It runs once, on the first
    // frame after the recreation, and only when the direction actually changed.
    val motionOn = LocalMotionEnabled.current
    val rtl = LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val arriving = remember {
        androidx.compose.animation.core.Animatable(
            if (!motionOn || !com.eyadmkv.eduquest.core.localization.DirectionFlip.consume()) 1f else 0f,
        )
    }
    LaunchedEffect(Unit) {
        if (arriving.value < 1f) {
            arriving.animateTo(1f, tween(ARRIVAL_MILLIS, easing = Motion.Emphasis))
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = arriving.value
                translationX = (1f - arriving.value) * ARRIVAL_SLIDE_DP.dp.toPx() * if (rtl) 1f else -1f
            }
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Space.screenInset),
    ) {
        Spacer(Modifier.height(Space.xl))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.ob_step_of, state.step + 1, OnboardingViewModel.TOTAL_STEPS),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(Space.sm))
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
            if (step == 1) {
                // The welcome step composes to the full height instead of scrolling: it has one
                // idea to land, and a scrollable column cannot distribute that space.
                Box(Modifier.fillMaxSize()) { WelcomeStep() }
            } else {
                // A step starts at the top. Centring is only right when the block nearly fills
                // the space, which is the welcome and not these: a short question with three
                // tiles floating in the middle of the page reads as a layout accident, not as
                // air. A tall step simply fills the column and scrolls.
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    Spacer(Modifier.height(Space.xxl))
                    when (step) {
                        0 -> LanguageStep(state, viewModel)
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

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun WelcomeStep() {
    // The whole block is centred between the rail and the footer, and scrolls if a short screen
    // cannot hold it, so there is neither a dead band under the copy nor clipped content.
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        // The focal point: the launcher mark in a marigold halo on a paper disc. It is sized to
        // carry the height of the page, so the page has one object to look at rather than a
        // heading with a hole beneath it.
        Box(Modifier.fillMaxWidth().height(248.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(224.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
            )
            Box(
                Modifier
                    .size(168.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            )
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_splash_icon),
                contentDescription = null,
                modifier = Modifier.size(128.dp),
            )
        }
        Spacer(Modifier.height(Space.xl))
        Text(
            text = stringResource(R.string.ob_welcome_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Space.md))
        Text(
            text = stringResource(R.string.ob_welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        // One fact stated once: the three promises as words, not as a list of explained rows.
        // The full explanations live on the About screen, where someone reads them on purpose.
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
            verticalArrangement = Arrangement.spacedBy(Space.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            ClaimPill(AppIcons.Lock, stringResource(R.string.ob_claim_account))
            ClaimPill(AppIcons.Block, stringResource(R.string.ob_claim_ads))
            ClaimPill(AppIcons.CloudOff, stringResource(R.string.ob_claim_offline))
        }
        Spacer(Modifier.height(Space.md))
    }
}

@Composable
private fun ClaimPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(Radius.pill))
            .padding(horizontal = Space.md, vertical = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(Space.xs))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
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
    // The question is asked in both languages before anything is chosen: an Arab learner should
    // not have to read an English instruction to find Arabic.
    val isArabic = com.eyadmkv.eduquest.core.designsystem.theme.LocalIsArabic.current
    val english = stringResource(R.string.ob_lang_heading_en)
    val arabic = stringResource(R.string.ob_lang_heading_ar)
    val arabicStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = com.eyadmkv.eduquest.core.designsystem.theme.EduQuestFonts.ArabicText,
    )
    val latinStyle = MaterialTheme.typography.displaySmall.copy(
        fontFamily = com.eyadmkv.eduquest.core.designsystem.theme.EduQuestFonts.LatinDisplay,
    )
    Column(Modifier.fillMaxWidth()) {
        Text(if (isArabic) arabic else english, style = if (isArabic) arabicStyle else latinStyle, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(Space.xs))
        Text(
            if (isArabic) english else arabic,
            style = if (isArabic) latinStyle else arabicStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.md))
        Text(
            stringResource(R.string.ob_lang_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xxl))
        com.eyadmkv.eduquest.core.localization.AppLanguage.ALL.forEach { language ->
            LanguageCard(
                language = language,
                selected = state.language == language,
                onClick = { viewModel.selectLanguage(language) },
            )
            Spacer(Modifier.height(Space.md))
        }
    }
}

/** Each language is named and described in its own script, so no option depends on English. */
@Composable
private fun LanguageCard(
    language: com.eyadmkv.eduquest.core.localization.AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val isArabicScript = language != com.eyadmkv.eduquest.core.localization.AppLanguage.ENGLISH
    val nameStyle = MaterialTheme.typography.titleLarge.let {
        if (isArabicScript) it.copy(fontFamily = com.eyadmkv.eduquest.core.designsystem.theme.EduQuestFonts.ArabicText) else it
    }
    val sampleStyle = MaterialTheme.typography.bodySmall.let {
        if (isArabicScript) it.copy(fontFamily = com.eyadmkv.eduquest.core.designsystem.theme.EduQuestFonts.ArabicText) else it
    }
    val badge = when (language) {
        com.eyadmkv.eduquest.core.localization.AppLanguage.ENGLISH -> "EN"
        com.eyadmkv.eduquest.core.localization.AppLanguage.ARABIC -> "ع"
        else -> "م"
    }
    val sampleRes = when (language) {
        com.eyadmkv.eduquest.core.localization.AppLanguage.ENGLISH -> R.string.ob_lang_en_sample
        com.eyadmkv.eduquest.core.localization.AppLanguage.ARABIC -> R.string.ob_lang_ar_sample
        else -> R.string.ob_lang_arz_sample
    }
    val onContainer = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(Radius.card)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 78.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = Space.lg, vertical = Space.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                badge,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = com.eyadmkv.eduquest.core.designsystem.theme.EduQuestFonts.ArabicText,
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.width(Space.md))
        Column(Modifier.weight(1f)) {
            Text(stringResource(language.labelResId), style = nameStyle, color = onContainer)
            Spacer(Modifier.height(2.dp))
            Text(
                stringResource(sampleRes),
                style = sampleStyle,
                color = if (selected) onContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(Space.sm))
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            }
        }
    }
}

@Composable
private fun StageStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ob_stage_title), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(Space.sm))
        Text(
            stringResource(R.string.ob_stage_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        state.stages.forEach { stage ->
            val first = stage.gradeIds.firstOrNull()?.substringAfterLast('-')?.toIntOrNull() ?: 1
            val last = stage.gradeIds.lastOrNull()?.substringAfterLast('-')?.toIntOrNull() ?: first
            StageCard(
                title = stage.title.resolve(state.contentLocale),
                range = stringResource(R.string.ob_stage_range, first, last),
                count = stage.gradeIds.size,
                selected = state.stageId == stage.id,
                onClick = { viewModel.selectStage(stage.id) },
            )
            Spacer(Modifier.height(Space.md))
        }
    }
}

@Composable
private fun StageCard(title: String, range: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Radius.card)
    val onContainer = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = Space.lg, vertical = Space.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The number of years in the stage, set in the display face: the tile says how long the
        // stage is before it says its name.
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                EduQuestTheme.number(count),
                style = com.eyadmkv.eduquest.core.designsystem.theme.numericStyle(22, EduQuestTheme.isArabic),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.width(Space.lg))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = onContainer)
            Spacer(Modifier.height(2.dp))
            Text(
                range,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) onContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (selected) {
            Icon(AppIcons.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun GradeStep(state: OnboardingState, viewModel: OnboardingViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ob_grade_title), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(Space.sm))
        Text(
            stringResource(R.string.ob_grade_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.xl))
        // Three tiles across: a year is a small choice, so it gets a small target that still
        // clears the 48dp touch minimum.
        state.grades.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.sm), modifier = Modifier.fillMaxWidth()) {
                row.forEach { grade ->
                    val number = grade.id.substringAfterLast('-').toIntOrNull() ?: 0
                    GradeTile(
                        number = number,
                        label = grade.shortTitle.resolve(state.contentLocale),
                        selected = state.gradeId == grade.id,
                        onClick = { viewModel.selectGrade(grade.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(Space.sm))
        }
    }
}

@Composable
private fun GradeTile(
    number: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(Radius.card)
    Column(
        modifier
            .heightIn(min = 96.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(vertical = Space.md, horizontal = Space.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            EduQuestTheme.number(number),
            style = com.eyadmkv.eduquest.core.designsystem.theme.numericStyle(30, EduQuestTheme.isArabic),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Space.xxs))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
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
            EduTextButton(stringResource(R.string.ob_subjects_skip), viewModel::skipSubjects)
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
        ReviewRow(stringResource(R.string.ob_review_language), stringResource(state.language.labelResId), onEdit = { viewModel.goTo(0) })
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
        if (state.finishError) {
            Spacer(Modifier.height(Space.md))
            Text(
                stringResource(R.string.ob_finish_needs_stage_grade),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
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

/** How long the screen takes to arrive after a direction change, and how far it travels. */
private const val ARRIVAL_MILLIS = 220
private const val ARRIVAL_SLIDE_DP = 12f
