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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.core.designsystem.component.ProgressRail
import com.eyadmkv.eduquest.core.designsystem.component.ScreenHeader
import com.eyadmkv.eduquest.core.designsystem.component.SectionHeader
import com.eyadmkv.eduquest.core.designsystem.component.StatBlock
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ProgressScreenState(
    val isLoading: Boolean = true,
    val summary: ProgressSummary? = null,
    val contentLocale: String = "en",
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(ProgressScreenState())
    val state: StateFlow<ProgressScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.preferencesRepository.preferences
                .map { it.gradeId }
                .flatMapLatest { gradeId ->
                    if (gradeId == null) {
                        flowOf(ProgressScreenState(isLoading = false))
                    } else {
                        container.progressRepository.summary(gradeId).map { summary ->
                            ProgressScreenState(
                                isLoading = false,
                                summary = summary,
                                contentLocale = com.eyadmkv.eduquest.core.localization.AppLanguage.current().contentLocale,
                            )
                        }
                    }
                }
                .collect { _state.value = it }
        }
    }
}

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    contentPadding: PaddingValues,
    onPractise: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val summary = state.summary

    if (state.isLoading) {
        LoadingState(Modifier.padding(contentPadding))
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
                    icon = Icons.Outlined.Inventory2,
                    title = stringResource(R.string.progress_empty_title),
                    body = stringResource(R.string.progress_empty_body),
                )
            }
            return@LazyColumn
        }

        item {
            EduCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatBlock(EduQuestTheme.number(summary.lessonsCompleted), stringResource(R.string.progress_lessons))
                    StatBlock(EduQuestTheme.number(summary.questionsAnswered), stringResource(R.string.progress_questions))
                    StatBlock(
                        "${EduQuestTheme.number(summary.accuracyPercent)}%",
                        stringResource(R.string.progress_accuracy),
                        tint = EduQuestTheme.colors.success,
                    )
                }
                Spacer(Modifier.height(Space.md))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatBlock(
                        EduQuestTheme.number(summary.sessionsCompleted),
                        stringResource(R.string.progress_sessions),
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                    StatBlock(
                        EduQuestTheme.number(summary.activeDays),
                        stringResource(R.string.progress_active_days),
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        item { ActivityChart(summary.practiceDays) }

        if (summary.reviewSuggestions.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.progress_review_title)) }
            items(summary.reviewSuggestions, key = { it.unitId }) { suggestion ->
                EduCard(accent = MaterialTheme.colorScheme.secondary) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Refresh,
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
                    stringResource(R.string.progress_topic_detail, topic.questionsAnswered, topic.accuracyPercent),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.sm))
                ProgressRail(fraction = topic.accuracyPercent / 100f, height = 6.dp)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(
                        R.string.progress_topic_practised,
                        topic.distinctQuestionsPractised,
                        topic.questionsAvailable,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Fourteen-day practice strip. Bar height is answers; the filled part is correct answers. */
@Composable
private fun ActivityChart(days: List<PracticeDay>) {
    val today = LocalDate.now()
    val byDate = days.associateBy { it.localDate }
    val window = (13 downTo 0).map { offset -> today.minusDays(offset.toLong()).toString() }
    val max = (days.maxOfOrNull { it.attempts } ?: 0).coerceAtLeast(1)
    EduCard {
        Text(
            stringResource(R.string.progress_history),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.md))
        Row(
            Modifier.fillMaxWidth().height(96.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                            .height((72 * heightFraction).dp.coerceAtLeast(if (answers == 0) 2.dp else 4.dp))
                            .clip(RoundedCornerShape(Radius.tab))
                            .background(
                                if (answers == 0) MaterialTheme.colorScheme.surfaceContainerHighest
                                else MaterialTheme.colorScheme.primaryContainer,
                            ),
                    ) {
                        if (answers > 0) {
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
        Spacer(Modifier.height(Space.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.lg)) {
            MetaLabel(stringResource(R.string.progress_legend_answers))
            MetaLabel(stringResource(R.string.progress_legend_correct))
        }
    }
}

private fun Modifier.fillMaxHeightFraction(fraction: Float): Modifier =
    this.fillMaxHeight(fraction.coerceIn(0f, 1f))
