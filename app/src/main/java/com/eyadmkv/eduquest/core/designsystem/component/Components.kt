package com.eyadmkv.eduquest.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.res.stringResource
import com.eyadmkv.eduquest.R
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Elevation
import com.eyadmkv.eduquest.core.designsystem.theme.Motion
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.designsystem.theme.SubjectTint
import com.eyadmkv.eduquest.core.designsystem.theme.numericStyle

/**
 * The index-card surface used for almost every block of content.
 *
 * A hairline border instead of a shadow: on a warm paper background, shadows look like a
 * generic dashboard, while a drawn edge reads as a card in a notebook. [accent] paints the
 * narrow tab on the start edge, which is how subject identity is carried through the app
 * without flooding whole cards with colour.
 */
@Composable
fun EduCard(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = Space.lg,
    container: Color = MaterialTheme.colorScheme.surface,
    elevated: Boolean = false,
    content: ColumnScopeContent,
) {
    val shape = RoundedCornerShape(Radius.card)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && EduQuestTheme.motionEnabled) 0.985f else 1f,
        animationSpec = tween(if (EduQuestTheme.motionEnabled) 90 else 0),
        label = "cardPress",
    )
    val base = modifier
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .then(if (elevated) Modifier.shadow(Elevation.raised, shape, clip = false) else Modifier)
        .clip(shape)
        .background(container)
        .border(1.dp, EduQuestTheme.hairlineFor(container), shape)
        .then(
            if (onClick != null) {
                Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
            } else {
                Modifier
            },
        )
    Box(base.fillMaxWidth()) {
        if (accent != null) {
            // Painted rather than laid out: a stripe that participates in measurement forces the
            // card to measure its content twice, and content whose intrinsic height is unknown
            // (a wrapping row, for example) then gets clipped. The parent clip keeps the stripe
            // inside the rounded corners.
            Box(
                Modifier
                    .matchParentSize()
                    .drawBehind {
                        drawRect(color = accent, size = Size(5.dp.toPx(), size.height))
                    },
            )
        }
        Column(
            Modifier.padding(
                start = if (accent != null) 5.dp + contentPadding else contentPadding,
                top = contentPadding,
                end = contentPadding,
                bottom = contentPadding,
            ),
        ) { content() }
    }
}

typealias ColumnScopeContent = @Composable () -> Unit

/** Subject tab: the colour chip that identifies a subject everywhere. */
@Composable
fun SubjectChip(
    tint: SubjectTint,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(tint.container)
            .padding(horizontal = Space.md, vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint.onContainer,
        )
    }
}

/** Primary action. One per screen; a second primary action means the screen is undecided. */
@Composable
fun EduPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightInMin(),
        enabled = enabled,
        shape = RoundedCornerShape(Radius.button),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Space.sm))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EduSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightInMin(),
        enabled = enabled,
        shape = RoundedCornerShape(Radius.button),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Space.sm))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EduTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.heightInMin()) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

private fun Modifier.heightInMin(): Modifier = this.heightIn(min = 48.dp)

/** Section heading with an optional trailing action, used instead of a bare bold line. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** One number with its label, set in the display face so figures read as designed. */
@Composable
fun StatBlock(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    Column(modifier) {
        Text(
            text = value,
            style = numericStyle(28, EduQuestTheme.isArabic),
            color = tint,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * A row of statistics laid out on an equal-column grid.
 *
 * Labels have wildly different lengths ("1 active day" next to "7 questions answered"), so
 * spacing them by their own width makes the row look broken. Each cell takes the same share of
 * the width and its label wraps inside it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatRow(
    items: List<StatItem>,
    modifier: Modifier = Modifier,
) {
    // Each stat takes the width its own text needs and the row wraps when they no longer fit.
    // Forcing equal thirds squeezed labels until they broke mid-word at large font scale, which is
    // a defect on a screen students read with the text turned up.
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Space.xl),
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        items.forEach { item ->
            StatBlock(
                value = item.value,
                label = item.label,
                modifier = Modifier.widthIn(min = 64.dp),
                tint = item.tint ?: MaterialTheme.colorScheme.primary,
            )
        }
    }
}

data class StatItem(
    val value: String,
    val label: String,
    val tint: Color? = null,
)

/**
 * Horizontal progress rail.
 *
 * Colour is never the only signal: the same value is always printed as a number beside it.
 */
@Composable
fun ProgressRail(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    track: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(if (EduQuestTheme.motionEnabled) Motion.Medium else 0, easing = Motion.Standard),
        label = "progressRail",
    )
    Box(
        modifier
            .fillMaxWidth()
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction.coerceIn(0f, 1f), 0f..1f) }
            .height(height)
            .clip(CircleShape)
            .background(track),
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(CircleShape)
                .background(color),
        )
    }
}

/** A dot-per-question progress indicator for practice. Answered dots are filled, not coloured alone. */
@Composable
fun DotProgress(
    total: Int,
    current: Int,
    modifier: Modifier = Modifier,
    correct: Set<Int> = emptySet(),
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            val isCurrent = index == current
            val done = index < current
            val fill = when {
                done && index in correct -> EduQuestTheme.colors.success
                done -> MaterialTheme.colorScheme.primary
                isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.surfaceContainerHighest
            }
            Box(
                Modifier
                    .size(if (isCurrent) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(fill),
            )
        }
    }
}

/** Empty state: says what is missing, why, and what the learner can do next. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(Space.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(Radius.card))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(Space.lg))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Space.sm))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Space.lg))
            EduSecondaryButton(actionLabel, onAction)
        }
    }
}

/**
 * Something failed. Deliberately unlike [EmptyState]: empty means "nothing here yet" and is a
 * calm centred tile; this is a left-aligned, bordered banner in the error colours with the
 * failure named and a Retry beside it. The two never share a layout.
 */
@Composable
fun ErrorState(
    title: String,
    body: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = Space.screenInset, vertical = Space.xxl),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.card))
                .background(MaterialTheme.colorScheme.errorContainer)
                .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(Radius.card))
                .padding(Space.lg)
                .semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
        ) {
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    AppIcons.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(Space.sm))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Spacer(Modifier.height(Space.sm))
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.height(Space.lg))
            EduPrimaryButton(retryLabel, onRetry)
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier, label: String? = null) {
    Column(
        modifier
            .fillMaxSize()
            .padding(Space.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
        if (label != null) {
            Spacer(Modifier.height(Space.md))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Answer row used by practice. State is carried by border, icon and label, never colour alone. */
@Composable
fun AnswerOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: AnswerVisualState = AnswerVisualState.Idle,
    enabled: Boolean = true,
) {
    val correctState = stringResource(R.string.quiz_correct)
    val incorrectState = stringResource(R.string.quiz_incorrect)
    val border by animateColorAsState(
        targetValue = when (state) {
            AnswerVisualState.Correct -> EduQuestTheme.colors.success
            AnswerVisualState.Incorrect -> MaterialTheme.colorScheme.error
            else -> if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(if (EduQuestTheme.motionEnabled) Motion.Short else 0),
        label = "answerBorder",
    )
    val background by animateColorAsState(
        targetValue = when (state) {
            AnswerVisualState.Correct -> EduQuestTheme.colors.successContainer
            AnswerVisualState.Incorrect -> MaterialTheme.colorScheme.errorContainer
            else -> if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(if (EduQuestTheme.motionEnabled) Motion.Short else 0),
        label = "answerBackground",
    )
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(background)
            .border(if (selected || state != AnswerVisualState.Idle) 2.dp else 1.dp, border, RoundedCornerShape(Radius.card))
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics {
                // The tick and the cross are decorative; the state is what a screen reader needs.
                when (state) {
                    AnswerVisualState.Correct -> stateDescription = correctState
                    AnswerVisualState.Incorrect -> stateDescription = incorrectState
                    AnswerVisualState.Idle -> Unit
                }
            }
            .heightIn(min = 48.dp)
            .padding(horizontal = Space.lg, vertical = Space.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .border(1.5.dp, border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected || state != AnswerVisualState.Idle) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(border))
            }
        }
        Spacer(Modifier.width(Space.md))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        when (state) {
            AnswerVisualState.Correct -> Icon(
                AppIcons.CheckCircle,
                contentDescription = null,
                tint = EduQuestTheme.colors.success,
                modifier = Modifier.size(22.dp),
            )
            AnswerVisualState.Incorrect -> Icon(
                AppIcons.Cancel,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(22.dp),
            )
            else -> Unit
        }
    }
}

enum class AnswerVisualState { Idle, Correct, Incorrect }

/** Small labelled value used in lesson headers and pack metadata. */
@Composable
fun MetaLabel(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(Space.xs))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Callout used inside lessons. Tones map to an icon and a word so the meaning survives
 * without colour.
 */
@Composable
fun LessonCallout(
    toneLabel: String,
    body: String,
    icon: ImageVector,
    container: Color,
    onContainer: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(container)
            .padding(Space.lg),
    ) {
        Icon(icon, contentDescription = null, tint = onContainer, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(Space.md))
        Column {
            Text(toneLabel, style = MaterialTheme.typography.labelMedium, color = onContainer)
            Spacer(Modifier.height(Space.xxs))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = onContainer)
        }
    }
}

/** Screen title block: eyebrow, headline in the display face, optional supporting line. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
) {
    Column(modifier.fillMaxWidth()) {
        if (eyebrow != null) {
            Text(
                eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Space.xs))
        }
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        if (subtitle != null) {
            Spacer(Modifier.height(Space.xs))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A hairline divider that reads as a ruled line on paper. */
@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(EduQuestTheme.colors.hairline),
    )
}

/** Decorative wrapper so decorative images can be skipped by TalkBack without losing layout. */
@Composable
fun DecorativeBox(content: @Composable () -> Unit) {
    Box(Modifier.clearAndSetSemantics { contentDescription = "" }) { content() }
}

/** Announceable value for tests and TalkBack, kept in one place. */
@Composable
fun semanticsValue(value: String, content: @Composable () -> Unit) {
    Box(Modifier.semantics { contentDescription = value }) { content() }
}

/**
 * A page that has not finished loading yet, shaped like the page it will become.
 *
 * A tab switch that lands on a spinner makes the app look like it lost its place: the outgoing
 * screen leaves, the incoming one has nothing to show, and for a frame or two the surface is
 * empty. Three placeholder rows keep the destination's shape on screen while its data resolves,
 * so the motion always hands over to a page rather than to a hole.
 */
@Composable
fun ListSkeleton(
    rows: Int = 3,
    modifier: Modifier = Modifier,
    heights: List<androidx.compose.ui.unit.Dp> = List(rows) { 96.dp },
    spacing: androidx.compose.ui.unit.Dp = Space.md,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = Space.screenInset)
            .testTag("skeleton"),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        heights.forEach { rowHeight ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .clip(RoundedCornerShape(Radius.card))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            )
        }
    }
}

/**
 * One calm line of provenance, used once per screen.
 *
 * A demonstration pack and an unreviewed one are different facts, so they say different things,
 * and a reviewed pack says nothing at all: that silence is what gives the other two meaning.
 * Deliberately a sentence rather than a badge, because a warning repeated down a list stops
 * being read.
 */
@Composable
fun PackMarkingNote(
    marking: com.eyadmkv.eduquest.domain.model.PackMarking?,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
) {
    if (marking == null || !marking.saysSomething) return
    Text(
        text = androidx.compose.ui.res.stringResource(
            when (marking) {
                com.eyadmkv.eduquest.domain.model.PackMarking.DEMO -> com.eyadmkv.eduquest.R.string.marking_demo
                else -> com.eyadmkv.eduquest.R.string.marking_unreviewed
            },
        ),
        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/**
 * The app's one chooser: a titled sheet of rows, the current choice marked with the same tick the
 * pages use. No stock dropdowns and no radio circles: one selection language for the whole app.
 */
@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun EduPickerSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { androidx.compose.material3.BottomSheetDefaults.DragHandle() },
    ) {
        androidx.compose.foundation.layout.Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            androidx.compose.foundation.layout.Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                content = content,
            )
        }
    }
}

/** One row inside [EduPickerSheet]; selected is a tick and a quiet tint. */
@Composable
fun EduPickerRow(label: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Row(
        Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else androidx.compose.ui.graphics.Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                com.eyadmkv.eduquest.ui.component.AppIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
