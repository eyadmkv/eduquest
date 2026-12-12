package com.eyadmkv.eduquest.feature.quests

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.eyadmkv.eduquest.AppContainer
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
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
                            QuestsState(
                                isLoading = false,
                                summary = summary,
                                recordedPoints = xp,
                                rewardsApproved = ProgressionRules.xpRules.isApproved,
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
                    Icon(
                        AppIcons.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(Space.sm))
                    Text(
                        stringResource(R.string.quests_pending_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(Space.sm))
                Text(
                    stringResource(R.string.quests_pending_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.md))
                listOf(
                    R.string.quests_pending_item_xp,
                    R.string.quests_pending_item_levels,
                    R.string.quests_pending_item_badges,
                    R.string.quests_pending_item_streak,
                ).forEach { key ->
                    Row(Modifier.padding(bottom = 6.dp)) {
                        Text("·", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(Space.sm))
                        Text(
                            stringResource(key),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(Modifier.height(Space.sm))
                Hairline()
                Spacer(Modifier.height(Space.sm))
                Text(
                    stringResource(R.string.quests_pending_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                            label = pluralStringResource(R.plurals.noun_lessons_completed, summary?.lessonsCompleted ?: 0),
                        ),
                        StatItem(
                            value = EduQuestTheme.number(summary?.questionsAnswered ?: 0),
                            label = pluralStringResource(R.plurals.noun_questions_answered, summary?.questionsAnswered ?: 0),
                        ),
                        StatItem(
                            value = EduQuestTheme.number(summary?.activeDays ?: 0),
                            label = pluralStringResource(R.plurals.noun_days_active, summary?.activeDays ?: 0),
                            tint = MaterialTheme.colorScheme.secondary,
                        ),
                    ),
                )
                Spacer(Modifier.height(Space.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        AppIcons.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(Space.sm))
                    Text(
                        stringResource(R.string.quests_points_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
