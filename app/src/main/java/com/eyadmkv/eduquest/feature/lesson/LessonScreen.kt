package com.eyadmkv.eduquest.feature.lesson

import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.Hairline
import com.eyadmkv.eduquest.core.designsystem.component.LessonCallout
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.ui.component.MascotSlot
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.domain.model.BlockType
import com.eyadmkv.eduquest.domain.model.CalloutTone
import com.eyadmkv.eduquest.domain.model.LessonBlock

@Composable
fun LessonScreen(
    lessonId: String,
    viewModel: LessonViewModel,
    onBack: () -> Unit,
    onStartPractice: (String) -> Unit,
) {
    LaunchedEffect(lessonId) { viewModel.load(lessonId) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    when {
        state.hasError -> Column(Modifier.fillMaxSize().testTag("error-lesson")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.padding(Space.sm).size(48.dp)) {
                    Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Text(
                    stringResource(R.string.screen_lesson),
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
        state.isLoading -> ListSkeleton(
            heights = listOf(56.dp, 24.dp, 24.dp, 24.dp, 24.dp, 24.dp, 120.dp),
            modifier = Modifier.fillMaxSize().padding(top = Space.xxl),
        )
        state.notFound || state.lesson == null -> Column(Modifier.fillMaxSize()) {
            IconButton(onClick = onBack, modifier = Modifier.padding(Space.sm).size(48.dp)) {
                Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            EmptyState(
                icon = AppIcons.Info,
                title = stringResource(R.string.lesson_not_found_title),
                body = stringResource(R.string.lesson_not_found_body),
            )
        }
        else -> {
            val lesson = state.lesson!!
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Space.screenInset,
                    end = Space.screenInset,
                    top = Space.md,
                    bottom = Space.xxxl,
                ),
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                        }
                        Spacer(Modifier.width(Space.xs))
                        MetaLabel(state.subjectTitle)
                    }
                    Spacer(Modifier.height(Space.md))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val lessonTint = com.eyadmkv.eduquest.core.designsystem.theme.SubjectTints
                            .forSubject(lesson.subjectId)
                        MascotSlot(
                            subjectId = lesson.subjectId,
                            label = state.subjectTitle,
                            tint = lessonTint.onContainer,
                            container = lessonTint.container,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(Modifier.width(Space.md))
                        Text(
                            lesson.title.resolve(state.contentLocale),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(Space.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.md)) {
                        // The number is pluralised in the learner's language and then printed in
                        // that language's digits: five minutes is 5 min, ٥ دقائق, or ٥ دقائق.
                        val minutes = (lesson.estimatedDurationSeconds / 60).coerceAtLeast(1)
                        MetaLabel(
                            stringResource(
                                R.string.lesson_read_time,
                                com.eyadmkv.eduquest.core.localization.MinuteText.of(
                                    minutes,
                                    state.contentLocale,
                                    androidx.compose.ui.platform.LocalContext.current.resources,
                                ),
                            ),
                            icon = AppIcons.Info,
                        )
                        if (state.completed) {
                            MetaLabel(stringResource(R.string.lesson_completed), icon = AppIcons.CheckCircle)
                        }
                    }
                    com.eyadmkv.eduquest.core.designsystem.component.PackMarkingNote(state.marking)
                    Spacer(Modifier.height(Space.lg))
                }

                if (lesson.objectives.isNotEmpty()) {
                    item {
                        EduCard(container = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                stringResource(R.string.lesson_objectives),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(Modifier.height(Space.sm))
                            lesson.objectives.forEach { objective ->
                                Row(Modifier.padding(bottom = 6.dp)) {
                                    Text(
                                        "·",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Spacer(Modifier.width(Space.sm))
                                    Text(
                                        objective.resolve(state.contentLocale),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(Space.lg))
                    }
                }

                itemsIndexed(lesson.blocks) { _, block ->
                    LessonBlockView(block, state.contentLocale, state.lesson?.id?.substringBefore(':').orEmpty())
                    Spacer(Modifier.height(Space.lg))
                }

                item {
                    Hairline()
                    Spacer(Modifier.height(Space.lg))
                    if (!state.completed) {
                        com.eyadmkv.eduquest.core.designsystem.component.EduSecondaryButton(
                            text = stringResource(R.string.lesson_mark_complete),
                            onClick = viewModel::markRead,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(Space.sm))
                    }
                    if (state.quiz != null) {
                        EduPrimaryButton(
                            text = stringResource(R.string.lesson_start_practice),
                            onClick = { onStartPractice(lesson.id) },
                            modifier = Modifier.fillMaxWidth(),
                            icon = AppIcons.ArrowForward,
                        )
                    } else {
                        Text(
                            stringResource(R.string.lesson_practice_unavailable),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonBlockView(block: LessonBlock, contentLocale: String, packId: String) {
    when (block.type) {
        BlockType.TEXT -> Text(
            block.body.resolve(contentLocale),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        BlockType.CALLOUT -> {
            val (label, icon, container, onContainer) = when (block.tone) {
                CalloutTone.WARNING -> CalloutVisuals(
                    stringResource(R.string.lesson_block_warning),
                    AppIcons.Warning,
                    EduQuestTheme.colors.warningContainer,
                    EduQuestTheme.colors.onWarningContainer,
                )
                CalloutTone.NOTE -> CalloutVisuals(
                    stringResource(R.string.lesson_block_note),
                    AppIcons.Info,
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                )
                else -> CalloutVisuals(
                    stringResource(R.string.lesson_block_tip),
                    AppIcons.Lightbulb,
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            LessonCallout(
                toneLabel = label,
                body = block.body.resolve(contentLocale),
                icon = icon,
                container = container,
                onContainer = onContainer,
            )
        }
        BlockType.IMAGE -> {
            val assetName = block.assetPath?.substringAfterLast('/')?.substringBeforeLast('.')
            val resId = assetName?.let { name ->
                runCatching {
                    R.drawable::class.java.getField(name.replace('-', '_')).getInt(null) as Int
                }.getOrNull()
            }
            val alt = block.alt?.resolve(contentLocale).orEmpty()
            // An imported pack has no drawables: its images were written under the app's files
            // directory at install time, so they are read from there. A bundled pack's images are
            // still drawables, and the file check simply finds nothing for them.
            val context = androidx.compose.ui.platform.LocalContext.current
            val assetFile = block.assetPath?.let { path ->
                runCatching { com.eyadmkv.eduquest.data.content.PackAssets.file(context.filesDir, packId, path) }
                    .getOrNull()
            }
            val imported = assetFile?.takeIf { it.isFile }?.let { file ->
                android.graphics.BitmapFactory.decodeFile(file.path)?.asImageBitmap()
            }
            Column {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.card))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(Space.md),
                ) {
                    if (imported != null) {
                        Image(
                            bitmap = imported,
                            contentDescription = alt,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                        )
                    } else if (resId != null) {
                        Image(
                            painter = painterResource(resId),
                            contentDescription = alt,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                        )
                    } else {
                        Text(
                            stringResource(R.string.lesson_image_missing),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (alt.isNotBlank()) {
                    Spacer(Modifier.height(Space.xs))
                    Text(
                        alt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private data class CalloutVisuals(
    val label: String,
    val icon: ImageVector,
    val container: Color,
    val onContainer: Color,
)
