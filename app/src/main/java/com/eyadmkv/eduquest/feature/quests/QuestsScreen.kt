package com.eyadmkv.eduquest.feature.quests

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.core.designsystem.component.Hairline
import com.eyadmkv.eduquest.core.designsystem.component.ErrorState
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.ScreenHeader
import com.eyadmkv.eduquest.core.designsystem.component.StatItem
import com.eyadmkv.eduquest.core.designsystem.component.StatRow
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.domain.model.ProgressSummary
import com.eyadmkv.eduquest.domain.rules.ProgressionRules
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class QuestsState(
    val isLoading: Boolean = true,
    val summary: ProgressSummary? = null,
    val recordedPoints: Int = 0,
    val rewardsApproved: Boolean = false,
    val xpRulesVersion: String = ProgressionRules.xpRules.version,
    val hasError: Boolean = false,
    val level: Int? = null,
    val xpIntoLevel: Int = 0,
    val xpForNextLevel: Int? = null,
    /** Every badge the owner defined, earned or not, so a locked one stays visible. */
    val badges: List<com.eyadmkv.eduquest.domain.rules.BadgeDefinition> = emptyList(),
    val earnedBadgeIds: Set<String> = emptySet(),
    val currentStreak: Int = 0,
    val contentLocale: String = "en",
)

/**
 * The Quests surface, told honestly.
 *
 * Reward values, level curves, badge criteria and streak rules are all owner decisions that
 * have not been made, so this screen shows what the learner has actually done and states
 * plainly that nothing is awarded yet. It never renders a fake balance, a locked badge that
 * implies a hidden rule, or a streak counter that invents a policy.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class QuestsViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(QuestsState())
    val state: StateFlow<QuestsState> = _state.asStateFlow()

    private var job: kotlinx.coroutines.Job? = null

    init { start() }

    fun retry() {
        _state.value = QuestsState(isLoading = true)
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
                        flowOf(QuestsState(isLoading = false))
                    } else {
                        kotlinx.coroutines.flow.combine(
                            container.progressRepository.summary(gradeId),
                            container.progressRepository.totalXp(),
                        ) { summary, xp ->
                            val evidence = com.eyadmkv.eduquest.domain.rules.BadgeEvidence(
                                lessonsCompleted = summary.lessonsCompleted,
                                questionsAnswered = summary.questionsAnswered,
                                correctAnswers = summary.correctAnswers,
                                distinctQuestionsPractised = summary.topics.sumOf { it.distinctQuestionsPractised },
                                activeDays = summary.activeDays,
                                perfectQuizzes = summary.perfectQuizzes,
                                currentStreak = summary.currentStreak,
                            )
                            val earned = com.eyadmkv.eduquest.domain.rules.BadgeEvaluator().evaluate(evidence)
                            QuestsState(
                                isLoading = false,
                                summary = summary,
                                recordedPoints = xp,
                                rewardsApproved = ProgressionRules.xpRules.isApproved,
                                level = ProgressionRules.levelCurve.levelFor(xp),
                                xpIntoLevel = ProgressionRules.levelCurve.xpIntoLevel(xp) ?: 0,
                                xpForNextLevel = ProgressionRules.levelCurve.xpForNextLevel(xp),
                                badges = ProgressionRules.badgeCatalogue.badges,
                                earnedBadgeIds = earned.map { it.id }.toSet(),
                                contentLocale = com.eyadmkv.eduquest.core.localization.AppLanguage.current().contentLocale,
                                currentStreak = summary.currentStreak,
                            )
                        }
                    }
                }
                .collect { _state.value = it }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = QuestsState(isLoading = false, hasError = true)
            }
        }
    }
}

@Composable
fun QuestsScreen(
    viewModel: QuestsViewModel,
    contentPadding: PaddingValues,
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
        ListSkeleton(
            heights = listOf(120.dp, 96.dp, 96.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(top = Space.lg),
        )
        return
    }
    val summary = state.summary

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
                title = stringResource(R.string.quests_title),
                subtitle = stringResource(R.string.quests_fair_note),
            )
            Spacer(Modifier.height(Space.sm))
        }

        item {
            EduCard(accent = MaterialTheme.colorScheme.secondary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.result_level, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(state.level ?: 1)),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.weight(1f))
                    MetaLabel(stringResource(R.string.result_xp_total, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(state.recordedPoints)))
                }
                Spacer(Modifier.height(Space.sm))
                val progress by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = (state.xpIntoLevel / 100f).coerceIn(0f, 1f),
                    label = "quests-xp",
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    drawStopIndicator = {},
                    gapSize = 0.dp,
                )
                state.xpForNextLevel?.let { remaining ->
                    Spacer(Modifier.height(Space.xs))
                    Text(
                        stringResource(
                            R.string.result_xp_to_next_level,
                            com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(remaining),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(Space.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        AppIcons.Calendar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(Space.sm))
                    Text(
                        // A streak of one is a day, not "1 days": the noun has to follow the count,
                        // which a plain string cannot do.
                        pluralStringResource(
                            R.plurals.quests_streak_days,
                            state.currentStreak,
                            com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(state.currentStreak),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        item {
            Text(
                stringResource(R.string.quests_badges_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            EduCard {
                // Every badge is visible, earned or not: one nobody can see before earning it
                // motivates nothing. A locked badge is dimmed and states its own criterion.
                state.badges.forEachIndexed { index, badge ->
                    if (index > 0) {
                        Spacer(Modifier.height(Space.md))
                        Hairline()
                        Spacer(Modifier.height(Space.md))
                    }
                    val earned = badge.id in state.earnedBadgeIds
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            if (earned) AppIcons.CheckCircle else AppIcons.Lock,
                            contentDescription = null,
                            tint = if (earned) EduQuestTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(Space.sm))
                        Column {
                            Text(
                                stringResource(badge.titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (earned) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                },
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                stringResource(badge.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (earned) 1f else 0.7f),
                            )
                        }
                    }
                }
            }
        }

        item {
            EduCard {
                Text(
                    stringResource(R.string.quests_activity_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.md))
                StatRow(
                    items = listOf(
                        StatItem(
                            value = EduQuestTheme.number(summary?.lessonsCompleted ?: 0),
                            label = quantityText(R.plurals.noun_lessons_completed, summary?.lessonsCompleted ?: 0, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(summary?.lessonsCompleted ?: 0)),
                        ),
                        StatItem(
                            value = EduQuestTheme.number(summary?.questionsAnswered ?: 0),
                            label = quantityText(R.plurals.noun_questions_answered, summary?.questionsAnswered ?: 0, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(summary?.questionsAnswered ?: 0)),
                        ),
                        StatItem(
                            value = EduQuestTheme.number(summary?.activeDays ?: 0),
                            label = quantityText(R.plurals.noun_days_active, summary?.activeDays ?: 0, com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme.number(summary?.activeDays ?: 0)),
                            tint = MaterialTheme.colorScheme.secondary,
                        ),
                    ),
                )
                // The XP total lives on the level bar above. Repeating it here made one number
                // look like two different facts.
            }
        }
    }
}
