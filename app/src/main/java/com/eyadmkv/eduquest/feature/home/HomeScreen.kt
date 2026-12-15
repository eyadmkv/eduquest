package com.eyadmkv.eduquest.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.ErrorState
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.feature.about.Avatar
import com.eyadmkv.eduquest.feature.about.hasAvatar
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.designsystem.theme.SubjectTints
import com.eyadmkv.eduquest.core.designsystem.theme.numericStyle
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.ui.component.AppIcons
import com.eyadmkv.eduquest.ui.component.SubjectGlyph

/**
 * The palette's own ink and marigold, named here because this screen uses them as a ground and an
 * accent rather than through a semantic role: the hero is the one place in the app that is navy to
 * the edges.
 */
private val InkGround = Color(0xFF0A1440)
private val MarigoldAccent = Color(0xFFF7C763)
private val MarigoldInk = Color(0xFF2A1B00)

/**
 * Home, direction B: one thing at a time.
 *
 * The screen answers "what do I do next" once. The next lesson is the whole top third of the page
 * and the only filled button on it; the subjects are a rail you can pass; and the Today list says
 * what the order is, with the finished step ticked. Every figure on it comes from the learner's own
 * record: the streak and the XP from the approved rules, the lessons from what is installed, the
 * mastery line from the unit's real gate.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    contentPadding: PaddingValues,
    onOpenLesson: (String) -> Unit,
    onOpenSubject: (String) -> Unit,
    onSeeAllSubjects: () -> Unit,
    onOpenSettings: () -> Unit,
    onStartPractice: (String) -> Unit,
    onStartMastery: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val contentLocale = com.eyadmkv.eduquest.core.localization.AppLanguage.current().contentLocale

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
            heights = listOf(44.dp, 236.dp, 150.dp, 40.dp, 56.dp, 56.dp),
            spacing = Space.lg,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(top = Space.lg),
        )
        return
    }

    val nextLesson: Lesson? = state.continueLesson ?: state.suggestedLesson
    val nextSubject = if (state.continueLesson != null) state.continueSubject else state.suggestedSubject

    Column(Modifier.fillMaxSize().padding(contentPadding)) {
        WordmarkBar(streak = state.summary?.currentStreak ?: 0)

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("home-list"),
            contentPadding = PaddingValues(bottom = Space.xxxl),
        ) {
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
                return@LazyColumn
            }

            nextLesson?.let { lesson ->
                item {
                    HeroStage(
                        lesson = lesson,
                        subjectTitle = nextSubject?.title?.resolve(contentLocale).orEmpty(),
                        lessonCount = state.subjects.firstOrNull { it.subject.id == nextSubject?.id }?.lessonCount ?: 0,
                        completed = state.subjects.firstOrNull { it.subject.id == nextSubject?.id }?.completedLessons ?: 0,
                        totalXp = state.totalXp,
                        continuing = state.continueLesson != null,
                        onOpen = { onOpenLesson(lesson.id) },
                    )
                }
            }

            item {
                SubjectRail(
                    subjects = state.subjects,
                    contentLocale = contentLocale,
                    onOpenSubject = onOpenSubject,
                    onSeeAll = onSeeAllSubjects,
                )
            }

            item {
                TodaySection(
                    state = state,
                    contentLocale = contentLocale,
                    nextLesson = nextLesson,
                    onOpenLesson = onOpenLesson,
                    onStartPractice = onStartPractice,
                    onStartMastery = onStartMastery,
                )
            }
        }
    }
}

/**
 * The wordmark bar: the app's name on one side, the streak on the other when there is one.
 *
 * There is no avatar here. A picture of a person in the corner of the home screen reads as an
 * account, and this app has no accounts; the portrait belongs in About, where it is a credit.
 */
@Composable
private fun WordmarkBar(streak: Int) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = Space.xl, end = Space.xl, top = Space.sm, bottom = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.app_name),
            style = numericStyle(19, EduQuestTheme.isArabic),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.weight(1f))
        if (streak > 0) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFFFE9B5))
                    .padding(horizontal = Space.sm, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF8A5A00)))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.home_streak_days, EduQuestTheme.number(streak)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8A5A00),
                )
            }
            Spacer(Modifier.width(Space.sm))
        }
    }
}

/** The next lesson, edge to edge, with the only filled button on the screen. */
@Composable
private fun HeroStage(
    lesson: Lesson,
    subjectTitle: String,
    lessonCount: Int,
    completed: Int,
    totalXp: Int,
    continuing: Boolean,
    onOpen: () -> Unit,
) {
    val locale = com.eyadmkv.eduquest.core.localization.AppLanguage.current().contentLocale
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(InkGround),
    ) {
        // The subject's own glyph, drawn large and quiet, so the panel says which subject before
        // the kicker is read. Decorative, so it carries no content description.
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 26.dp, y = 34.dp)
                .size(150.dp)
                .semantics(mergeDescendants = true) {},
        ) {
            SubjectGlyph(
                subjectId = lesson.subjectId,
                tint = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(Modifier.padding(start = Space.xl, end = Space.xl, top = Space.lg, bottom = Space.xxl)) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    subjectTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFEAEEFB),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(Space.lg))
            Text(
                lesson.title.resolve(locale),
                style = numericStyle(30, EduQuestTheme.isArabic),
                color = Color.White,
            )
            Spacer(Modifier.height(Space.sm))
            Text(
                stringResource(R.string.home_start_body),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD8DCF0),
            )
            Spacer(Modifier.height(Space.xl))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MarigoldAccent)
                    .clickable(onClick = onOpen)
                    .semantics(mergeDescendants = true) {}
                    .testTag("home-hero-cta"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(
                        if (continuing) R.string.home_hero_cta_continue else R.string.home_start_cta,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MarigoldInk,
                )
            }
            Spacer(Modifier.height(Space.md))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(
                        R.string.home_lessons_of,
                        EduQuestTheme.number(completed),
                        EduQuestTheme.number(lessonCount),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFB9C3E6),
                )
                Dot()
                Text(
                    stringResource(R.string.home_xp, EduQuestTheme.number(totalXp)),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFB9C3E6),
                )
            }
        }
    }
}

@Composable
private fun Dot() {
    Text(
        "·",
        style = MaterialTheme.typography.labelMedium,
        color = Color(0xFFB9C3E6),
        modifier = Modifier.padding(horizontal = Space.sm),
    )
}

/** The subjects the learner actually has, as a rail you can pass rather than a list you scroll. */
@Composable
private fun SubjectRail(
    subjects: List<HomeSubjectCard>,
    contentLocale: String,
    onOpenSubject: (String) -> Unit,
    onSeeAll: () -> Unit,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = Space.xl, end = Space.xl, top = Space.lg, bottom = Space.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.home_subjects),
                style = numericStyle(18, EduQuestTheme.isArabic),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.home_all_subjects),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = Space.xs, vertical = Space.xxs),
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = Space.xl),
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
            modifier = Modifier.testTag("home-subject-rail"),
        ) {
            items(subjects, key = { it.subject.id }) { card ->
                val tint = SubjectTints.forSubject(card.subject.id)
                Column(
                    Modifier
                        .width(148.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            RoundedCornerShape(20.dp),
                        )
                        .clickable { onOpenSubject(card.subject.id) }
                        .semantics(mergeDescendants = true) {}
                        .padding(Space.md),
                ) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(tint.container),
                        contentAlignment = Alignment.Center,
                    ) {
                        SubjectGlyph(
                            subjectId = card.subject.id,
                            tint = tint.onContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.height(Space.sm))
                    Text(
                        card.subject.title.resolve(contentLocale),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        stringResource(
                            R.string.home_lessons_of,
                            EduQuestTheme.number(card.completedLessons),
                            EduQuestTheme.number(card.lessonCount),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Space.sm))
                    RailProgress(
                        fraction = if (card.lessonCount == 0) 0f else {
                            card.completedLessons.toFloat() / card.lessonCount
                        },
                        color = tint.accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun RailProgress(fraction: Float, color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(color),
        )
    }
}

/**
 * The order of the next steps, one row each.
 *
 * Nothing here is a suggestion: the ticked row is the lesson the learner actually finished, the
 * open row is the next one, the practice row runs that lesson's own quiz, and the mastery row
 * quotes the unit's real gate out of the challenge rules rather than a number chosen to look good.
 */
@Composable
internal fun TodaySection(
    state: HomeState,
    contentLocale: String,
    nextLesson: Lesson?,
    onOpenLesson: (String) -> Unit,
    onStartPractice: (String) -> Unit,
    onStartMastery: (String) -> Unit,
) {
    val rows = buildList {
        state.lastFinishedLesson?.let { lesson ->
            add(
                TodayRow(
                    title = lesson.title.resolve(contentLocale),
                    supporting = stringResource(R.string.home_today_finished),
                    action = null,
                    done = true,
                ),
            )
        }
        nextLesson?.let { lesson ->
            add(
                TodayRow(
                    title = lesson.title.resolve(contentLocale),
                    supporting = stringResource(R.string.home_today_lesson),
                    action = stringResource(R.string.home_today_open),
                    onClick = { onOpenLesson(lesson.id) },
                ),
            )
            add(
                TodayRow(
                    title = stringResource(R.string.home_today_practice_title),
                    supporting = stringResource(
                        R.string.home_today_questions,
                        EduQuestTheme.number(state.nextLessonQuestionCount),
                    ),
                    action = stringResource(R.string.home_today_start),
                    onClick = { onStartPractice(lesson.id) },
                ),
            )
            val needed = com.eyadmkv.eduquest.domain.rules.ChallengeRules.UNLOCK_REVIEWED_QUESTIONS
            val ready = state.reviewedInUnit >= needed
            val unitId = state.nextUnitId
            add(
                TodayRow(
                    title = stringResource(R.string.home_today_mastery),
                    supporting = if (ready) {
                        stringResource(R.string.home_today_mastery_ready)
                    } else {
                        stringResource(
                            R.string.home_today_mastery_locked,
                            EduQuestTheme.number(needed - state.reviewedInUnit),
                        )
                    },
                    // The row is a way in once the gate is open, and a status line until then: it
                    // never says "ready when you are" and then does nothing when tapped.
                    action = if (ready && unitId != null) stringResource(R.string.home_today_start) else null,
                    onClick = if (ready && unitId != null) ({ onStartMastery(unitId) }) else null,
                ),
            )
        }
    }
    if (rows.isEmpty()) return

    Column(Modifier.padding(start = Space.xl, end = Space.xl, top = Space.lg)) {
        Text(
            stringResource(R.string.home_today),
            style = numericStyle(18, EduQuestTheme.isArabic),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = Space.sm),
        )
        rows.forEachIndexed { index, row ->
            TodayRowView(index + 1, row)
        }
    }
}

private data class TodayRow(
    val title: String,
    val supporting: String,
    val action: String?,
    val onClick: (() -> Unit)? = null,
    val done: Boolean = false,
)

@Composable
private fun TodayRowView(number: Int, row: TodayRow) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (row.onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = row.onClick)
                        .semantics(mergeDescendants = true) {}
                } else {
                    Modifier.semantics(mergeDescendants = true) {}
                },
            )
            .heightIn(min = 56.dp)
            .padding(vertical = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .then(
                    when {
                        row.done -> Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                        row.action != null -> Modifier.background(InkGround)
                        else -> Modifier.border(
                            1.5.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            CircleShape,
                        )
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                row.done -> Icon(
                    AppIcons.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(14.dp),
                )
                row.action != null -> Text(
                    EduQuestTheme.number(number),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
                else -> Text(
                    EduQuestTheme.number(number),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(Space.md))
        Column(Modifier.weight(1f)) {
            Text(
                row.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                row.supporting,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        row.action?.let { action ->
            Spacer(Modifier.width(Space.sm))
            Text(
                action,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
