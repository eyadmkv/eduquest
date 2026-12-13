package com.eyadmkv.eduquest.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import com.eyadmkv.eduquest.core.designsystem.component.quantityText
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduTextButton
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.ErrorState
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.core.designsystem.component.ProgressRail
import com.eyadmkv.eduquest.core.designsystem.component.ScreenHeader
import com.eyadmkv.eduquest.core.designsystem.component.SectionHeader
import com.eyadmkv.eduquest.core.designsystem.component.StatItem
import com.eyadmkv.eduquest.core.designsystem.component.StatRow
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.domain.model.PracticeDay
import com.eyadmkv.eduquest.domain.model.ProgressSummary
import com.eyadmkv.eduquest.domain.model.TopicProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ProgressScreenState(
    val isLoading: Boolean = true,
    val summary: ProgressSummary? = null,
    val contentLocale: String = "en",
    val hasError: Boolean = false,
    /** Unit to the lesson its practice card should open. */
    val practiceLessons: Map<String, String> = emptyMap(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(ProgressScreenState())
    val state: StateFlow<ProgressScreenState> = _state.asStateFlow()

    private var job: kotlinx.coroutines.Job? = null

    init { start() }

    fun retry() {
        _state.value = ProgressScreenState(isLoading = true)
        start()
    }

    private fun start() {
        job?.cancel()
        job = viewModelScope.launch {
            try {
            com.eyadmkv.eduquest.core.DebugHooks.beforeLoad()
            container.preferencesRepository.preferences
                .map { it.gradeId }
                .flatMapLatest { gradeId ->
                    if (gradeId == null) {
                        flowOf(ProgressScreenState(isLoading = false))
                    } else {
                        container.progressRepository.summary(gradeId).map { summary ->
                            val practice = summary.reviewSuggestions.mapNotNull { s ->
                                container.contentRepository.lessonsForUnit(s.unitId).first()
                                    .firstOrNull()?.let { s.unitId to it.id }
                            }.toMap()
                            ProgressScreenState(
                                isLoading = false,
                                summary = summary,
                                practiceLessons = practice,
                                contentLocale = com.eyadmkv.eduquest.core.localization.AppLanguage.current().contentLocale,
                            )
                        }
                    }
                }
                .collect { _state.value = it }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = ProgressScreenState(isLoading = false, hasError = true)
            }
        }
    }
}

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    contentPadding: PaddingValues,
    onPractise: (String) -> Unit,
    onOpenSubject: (String) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val summary = state.summary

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
            heights = listOf(120.dp, 160.dp, 96.dp),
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
                title = stringResource(R.string.progress_title),
                subtitle = stringResource(R.string.progress_subtitle),
            )
            Spacer(Modifier.height(Space.sm))
        }

        if (summary == null || !summary.hasActivity) {
            item {
                EmptyState(
                    icon = AppIcons.Inventory,
                    title = stringResource(R.string.progress_empty_title),
                    body = stringResource(R.string.progress_empty_body),
                )
            }
            return@LazyColumn
        }

        item {
            EduCard {
                // A 2x2 block on an equal grid: no hole where a fifth stat would sit and no
                // cell sized by its own label.
                StatRow(
                    items = listOf(
                        // Counted nouns, not fixed labels: one lesson completed is a different
                        // shape from three in Arabic, and eleven is a different shape again.
                        StatItem(
                            value = EduQuestTheme.number(summary.lessonsCompleted),
                            label = quantityText(R.plurals.noun_lessons_completed, summary.lessonsCompleted),
                        ),
                        StatItem(
                            value = EduQuestTheme.number(summary.questionsAnswered),
                            label = quantityText(R.plurals.noun_questions_answered, summary.questionsAnswered),
                        ),
                    ),
                )
                Spacer(Modifier.height(Space.lg))
                StatRow(
                    items = listOf(
                        StatItem(
                            value = EduQuestTheme.percent(summary.accuracyPercent),
                            label = stringResource(R.string.progress_accuracy),
                            tint = EduQuestTheme.colors.success,
                        ),
                        StatItem(
                            value = EduQuestTheme.number(summary.activeDays),
                            label = quantityText(R.plurals.noun_days_active, summary.activeDays),
                            tint = MaterialTheme.colorScheme.secondary,
                        ),
                    ),
                )
                Spacer(Modifier.height(Space.md))
                Text(
                    pluralStringResource(
                        R.plurals.plurals_sessions,
                        summary.sessionsCompleted,
                        summary.sessionsCompleted,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { ActivityBlock(summary) }

        if (summary.reviewSuggestions.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.progress_review_title)) }
            items(summary.reviewSuggestions, key = { it.unitId }) { suggestion ->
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
                        Column {
                            Text(
                                suggestion.title.resolve(state.contentLocale),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            MetaLabel(suggestion.subjectTitle.resolve(state.contentLocale))
                        }
                    }
                    Spacer(Modifier.height(Space.sm))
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
                    state.practiceLessons[suggestion.unitId]?.let { lessonId ->
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            EduTextButton(
                                text = stringResource(R.string.lesson_start_practice),
                                onClick = { onPractise(lessonId) },
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    stringResource(R.string.progress_review_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { SectionHeader(stringResource(R.string.progress_topics)) }
        items(summary.topics, key = { it.unitId }) { topic ->
            TopicRow(topic, state.contentLocale)
        }

        item {
            Spacer(Modifier.height(Space.sm))
            Text(
                stringResource(R.string.progress_honesty_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TopicRow(topic: TopicProgress, contentLocale: String) {
    EduCard(contentPadding = Space.md) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    topic.title.resolve(contentLocale),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    quantityText(
                        R.plurals.progress_topic_detail,
                        topic.questionsAnswered,
                        EduQuestTheme.number(topic.questionsAnswered),
                        EduQuestTheme.number(topic.accuracyPercent),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.sm))
                ProgressRail(fraction = topic.accuracyPercent / 100f, height = 6.dp)
                Spacer(Modifier.height(4.dp))
                Text(
                    quantityText(
                        R.plurals.progress_topic_practised,
                        topic.questionsAvailable,
                        EduQuestTheme.number(topic.distinctQuestionsPractised),
                        EduQuestTheme.number(topic.questionsAvailable),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Fourteen-day practice strip. Bar height is answers; the filled part is correct answers. */
/**
 * Activity block.
 *
 * With fewer than three active days a chart is not information, it is noise: one bar next to
 * thirteen empty slots reads as a broken graph. So thin data gets a sentence that says exactly
 * what has been recorded, and the strip only appears once there is a shape worth reading.
 */
@Composable
private fun ActivityBlock(summary: ProgressSummary) {
    val activeDays = summary.practiceDays.count { it.attempts > 0 }
    if (activeDays < 3) {
        EduCard {
            Text(
                stringResource(R.string.progress_chart_low_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Space.xs))
            Text(
                stringResource(
                    R.string.progress_chart_low_body,
                    EduQuestTheme.number(summary.questionsAnswered),
                    quantityText(R.plurals.plurals_days, activeDays, EduQuestTheme.number(activeDays)),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val today = LocalDate.now()
    val byDate = summary.practiceDays.associateBy { it.localDate }
    val window = (13 downTo 0).map { offset -> today.minusDays(offset.toLong()).toString() }
    val max = summary.practiceDays.maxOf { it.attempts }.coerceAtLeast(1)
    EduCard {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(R.string.progress_history),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Space.md)) {
                LegendSwatch(EduQuestTheme.colors.success, stringResource(R.string.progress_legend_correct))
                LegendSwatch(MaterialTheme.colorScheme.primaryContainer, stringResource(R.string.progress_legend_answers))
            }
        }
        Spacer(Modifier.height(Space.md))
        Row(
            Modifier
                .fillMaxWidth()
                .height(88.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            window.forEach { date ->
                val day = byDate[date]
                val answers = day?.attempts ?: 0
                val correct = day?.correct ?: 0
                val heightFraction = answers.toFloat() / max
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((72 * heightFraction).dp.coerceAtLeast(if (answers == 0) 3.dp else 6.dp))
                            .clip(RoundedCornerShape(Radius.tab))
                            .background(
                                if (answers == 0) MaterialTheme.colorScheme.surfaceContainerHighest
                                else MaterialTheme.colorScheme.primaryContainer,
                            ),
                    ) {
                        if (answers > 0 && correct > 0) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeightFraction(correct.toFloat() / answers)
                                    .align(Alignment.BottomCenter)
                                    .background(EduQuestTheme.colors.success),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendSwatch(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun Modifier.fillMaxHeightFraction(fraction: Float): Modifier =
    this.fillMaxHeight(fraction.coerceIn(0f, 1f))
